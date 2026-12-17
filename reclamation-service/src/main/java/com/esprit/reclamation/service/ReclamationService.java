package com.esprit.reclamation.service;

import com.esprit.reclamation.client.CommandeClient;
import com.esprit.reclamation.client.LivraisonClient;
import com.esprit.reclamation.dto.*;
import com.esprit.reclamation.entity.CommentaireReclamation;
import com.esprit.reclamation.entity.HistoriqueReclamation;
import com.esprit.reclamation.entity.Reclamation;
import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.RoleAuteur;
import com.esprit.reclamation.enums.StatutReclamation;
import com.esprit.reclamation.event.ReclamationCreatedEvent;
import com.esprit.reclamation.event.ReclamationStatusChangedEvent;
import com.esprit.reclamation.messaging.ReclamationEventPublisher;
import com.esprit.reclamation.repository.ReclamationRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReclamationService {

    private static final Map<StatutReclamation, Set<StatutReclamation>> ALLOWED_TRANSITIONS = Map.of(
            StatutReclamation.OUVERTE, EnumSet.of(StatutReclamation.EN_COURS, StatutReclamation.REJETEE, StatutReclamation.FERMEE),
            StatutReclamation.EN_COURS, EnumSet.of(StatutReclamation.EN_ATTENTE_CLIENT, StatutReclamation.RESOLUE, StatutReclamation.REJETEE, StatutReclamation.FERMEE),
            StatutReclamation.EN_ATTENTE_CLIENT, EnumSet.of(StatutReclamation.EN_COURS, StatutReclamation.RESOLUE, StatutReclamation.REJETEE, StatutReclamation.FERMEE),
            StatutReclamation.RESOLUE, EnumSet.of(StatutReclamation.FERMEE),
            StatutReclamation.REJETEE, EnumSet.noneOf(StatutReclamation.class),
            StatutReclamation.FERMEE, EnumSet.noneOf(StatutReclamation.class)
    );

    private final ReclamationRepository reclamationRepo;
    private final CommandeClient commandeClient;
    private final LivraisonClient livraisonClient;
    private final ReclamationEventPublisher publisher;

    @Transactional
    public Reclamation creer(CreateReclamationRequest req) {
        validerCommande(req.orderId(), req.userId());
        Long livraisonId = resolveLivraisonId(req.orderId(), req.livraisonId());

        LocalDateTime now = LocalDateTime.now();
        PrioriteReclamation priorite = req.priorite() != null
                ? req.priorite()
                : defaultPriorite(req.categorie());

        Reclamation reclamation = Reclamation.builder()
                .reference(genererReference())
                .userId(req.userId())
                .orderId(req.orderId())
                .livraisonId(livraisonId)
                .produitId(req.produitId())
                .titre(req.titre().trim())
                .description(req.description().trim())
                .categorie(req.categorie())
                .priorite(priorite)
                .statut(StatutReclamation.OUVERTE)
                .pieceJointeUrl(req.pieceJointeUrl())
                .dateCreation(now)
                .dateMiseAJour(now)
                .build();

        reclamation.getHistorique().add(HistoriqueReclamation.builder()
                .ancienStatut(null)
                .nouveauStatut(StatutReclamation.OUVERTE)
                .commentaire("Réclamation créée")
                .dateModification(now)
                .build());

        Reclamation saved = reclamationRepo.save(reclamation);

        publisher.reclamationCreated(new ReclamationCreatedEvent(
                saved.getId(),
                saved.getReference(),
                saved.getUserId(),
                saved.getOrderId(),
                saved.getCategorie(),
                saved.getPriorite()
        ));

        return saved;
    }

    public Reclamation trouver(Long id) {
        return reclamationRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Réclamation introuvable : " + id));
    }

    public Reclamation trouverParReference(String reference) {
        return reclamationRepo.findByReference(reference)
                .orElseThrow(() -> new IllegalArgumentException("Réclamation introuvable : " + reference));
    }

    public List<Reclamation> lister(
            StatutReclamation statut,
            CategorieReclamation categorie,
            PrioriteReclamation priorite,
            Long userId
    ) {
        return reclamationRepo.search(statut, categorie, priorite, userId);
    }

    public List<Reclamation> listerParUtilisateur(Long userId) {
        return reclamationRepo.findByUserIdOrderByDateCreationDesc(userId);
    }

    public List<Reclamation> listerParCommande(Long orderId) {
        return reclamationRepo.findByOrderIdOrderByDateCreationDesc(orderId);
    }

    @Transactional
    public Reclamation changerStatut(Long id, UpdateStatutRequest req) {
        Reclamation reclamation = trouver(id);
        StatutReclamation ancienStatut = reclamation.getStatut();
        StatutReclamation nouveauStatut = req.statut();

        Set<StatutReclamation> allowed = ALLOWED_TRANSITIONS.getOrDefault(ancienStatut, EnumSet.noneOf(StatutReclamation.class));
        if (!allowed.contains(nouveauStatut)) {
            throw new IllegalStateException(
                    "Transition de statut invalide : " + ancienStatut + " -> " + nouveauStatut
            );
        }

        LocalDateTime now = LocalDateTime.now();
        reclamation.setStatut(nouveauStatut);
        reclamation.setDateMiseAJour(now);
        if (req.reponseAdmin() != null && !req.reponseAdmin().isBlank()) {
            reclamation.setReponseAdmin(req.reponseAdmin().trim());
        }
        if (nouveauStatut == StatutReclamation.RESOLUE || nouveauStatut == StatutReclamation.REJETEE) {
            reclamation.setDateResolution(now);
        }

        reclamation.getHistorique().add(HistoriqueReclamation.builder()
                .ancienStatut(ancienStatut)
                .nouveauStatut(nouveauStatut)
                .commentaire(req.commentaire())
                .dateModification(now)
                .build());

        Reclamation saved = reclamationRepo.save(reclamation);

        publisher.reclamationStatusChanged(new ReclamationStatusChangedEvent(
                saved.getId(),
                saved.getReference(),
                saved.getUserId(),
                saved.getOrderId(),
                ancienStatut,
                nouveauStatut
        ));

        return saved;
    }

    @Transactional
    public Reclamation ajouterCommentaire(Long id, AjouterCommentaireRequest req) {
        Reclamation reclamation = trouver(id);
        if (reclamation.getStatut() == StatutReclamation.FERMEE || reclamation.getStatut() == StatutReclamation.REJETEE) {
            throw new IllegalStateException("Impossible d'ajouter un commentaire sur une réclamation " + reclamation.getStatut());
        }

        LocalDateTime now = LocalDateTime.now();
        reclamation.getCommentaires().add(CommentaireReclamation.builder()
                .auteurId(req.auteurId())
                .roleAuteur(req.roleAuteur())
                .message(req.message().trim())
                .dateCreation(now)
                .build());
        reclamation.setDateMiseAJour(now);

        if (req.roleAuteur() == RoleAuteur.CLIENT && reclamation.getStatut() == StatutReclamation.EN_ATTENTE_CLIENT) {
            reclamation.setStatut(StatutReclamation.EN_COURS);
            reclamation.getHistorique().add(HistoriqueReclamation.builder()
                    .ancienStatut(StatutReclamation.EN_ATTENTE_CLIENT)
                    .nouveauStatut(StatutReclamation.EN_COURS)
                    .commentaire("Réponse du client reçue")
                    .dateModification(now)
                    .build());
        }

        return reclamationRepo.save(reclamation);
    }

    @Transactional
    public void supprimer(Long id) {
        Reclamation reclamation = trouver(id);
        if (reclamation.getStatut() != StatutReclamation.OUVERTE) {
            throw new IllegalStateException("Seule une réclamation OUVERTE peut être supprimée (statut actuel : " + reclamation.getStatut() + ")");
        }
        reclamationRepo.delete(reclamation);
    }

    public ReclamationStatsDTO getStats() {
        List<Reclamation> all = reclamationRepo.findAll();

        Map<StatutReclamation, Long> parStatut = new EnumMap<>(StatutReclamation.class);
        for (StatutReclamation s : StatutReclamation.values()) {
            parStatut.put(s, 0L);
        }

        Map<CategorieReclamation, Long> parCategorie = new EnumMap<>(CategorieReclamation.class);
        for (CategorieReclamation c : CategorieReclamation.values()) {
            parCategorie.put(c, 0L);
        }

        for (Reclamation r : all) {
            parStatut.merge(r.getStatut(), 1L, Long::sum);
            parCategorie.merge(r.getCategorie(), 1L, Long::sum);
        }

        return new ReclamationStatsDTO(all.size(), parStatut, parCategorie);
    }

    @Transactional
    public void onOrderCancelled(Long orderId) {
        List<Reclamation> liees = reclamationRepo.findByOrderIdOrderByDateCreationDesc(orderId);
        LocalDateTime now = LocalDateTime.now();
        for (Reclamation r : liees) {
            if (r.getStatut() == StatutReclamation.FERMEE || r.getStatut() == StatutReclamation.REJETEE) {
                continue;
            }
            r.getCommentaires().add(CommentaireReclamation.builder()
                    .auteurId(0L)
                    .roleAuteur(RoleAuteur.SYSTEME)
                    .message("Notification système : la commande #" + orderId + " a été annulée.")
                    .dateCreation(now)
                    .build());
            r.setDateMiseAJour(now);
            reclamationRepo.save(r);
        }
    }

    @Transactional
    public void onDeliveryStatusChanged(Long orderId, String deliveryStatus) {
        if (!"ECHEC".equalsIgnoreCase(deliveryStatus) && !"ANNULEE".equalsIgnoreCase(deliveryStatus)) {
            return;
        }
        List<Reclamation> liees = reclamationRepo.findByOrderIdOrderByDateCreationDesc(orderId);
        LocalDateTime now = LocalDateTime.now();
        for (Reclamation r : liees) {
            if (r.getStatut() == StatutReclamation.FERMEE || r.getStatut() == StatutReclamation.REJETEE) {
                continue;
            }
            if (r.getPriorite() == PrioriteReclamation.BASSE || r.getPriorite() == PrioriteReclamation.MOYENNE) {
                r.setPriorite(PrioriteReclamation.HAUTE);
            }
            r.getCommentaires().add(CommentaireReclamation.builder()
                    .auteurId(0L)
                    .roleAuteur(RoleAuteur.SYSTEME)
                    .message("Notification livraison : statut passé à " + deliveryStatus + ".")
                    .dateCreation(now)
                    .build());
            r.setDateMiseAJour(now);
            reclamationRepo.save(r);
        }
    }

    private void validerCommande(Long orderId, Long userId) {
        if (orderId == null) {
            return;
        }
        try {
            CommandeDTO commande = commandeClient.getCommande(orderId);
            if (commande != null && commande.userId() != null && !commande.userId().equals(userId)) {
                throw new IllegalStateException("La commande " + orderId + " n'appartient pas à l'utilisateur " + userId);
            }
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Commande introuvable : " + orderId);
        } catch (FeignException ex) {
            log.warn("panier-commande-service indisponible lors de la validation de la commande {} : {}", orderId, ex.getMessage());
        }
    }

    private Long resolveLivraisonId(Long orderId, Long providedLivraisonId) {
        if (providedLivraisonId != null || orderId == null) {
            return providedLivraisonId;
        }
        try {
            LivraisonDTO livraison = livraisonClient.getLivraisonParCommande(orderId);
            return livraison != null ? livraison.id() : null;
        } catch (FeignException ex) {
            log.debug("Livraison non récupérée pour commande {} : {}", orderId, ex.getMessage());
            return null;
        }
    }

    private PrioriteReclamation defaultPriorite(CategorieReclamation categorie) {
        return switch (categorie) {
            case COLIS_ENDOMMAGE, ARTICLE_MANQUANT -> PrioriteReclamation.HAUTE;
            case PRODUIT_DEFECTUEUX, RETARD_LIVRAISON, ERREUR_FACTURATION -> PrioriteReclamation.MOYENNE;
            case AUTRE -> PrioriteReclamation.BASSE;
        };
    }

    private String genererReference() {
        return "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
