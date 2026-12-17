package com.esprit.reclamation.service;

import com.esprit.reclamation.client.CommandeClient;
import com.esprit.reclamation.client.LivraisonClient;
import com.esprit.reclamation.dto.*;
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
import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReclamationServiceTest {

    @Mock
    private ReclamationRepository reclamationRepo;
    @Mock
    private CommandeClient commandeClient;
    @Mock
    private LivraisonClient livraisonClient;
    @Mock
    private ReclamationEventPublisher publisher;

    @InjectMocks
    private ReclamationService service;

    @Test
    void creer_reclamation_avec_commande_et_livraison_valides() {
        CreateReclamationRequest req = new CreateReclamationRequest(
                10L, 55L, null, "PROD-1",
                "Colis endommagé", "Boîte écrasée à la réception",
                CategorieReclamation.COLIS_ENDOMMAGE, null, null
        );

        when(commandeClient.getCommande(55L)).thenReturn(
                new CommandeDTO(55L, 10L, 120.0, 0.0, "LIVREE", LocalDateTime.now(), null, List.of())
        );
        when(livraisonClient.getLivraisonParCommande(55L)).thenReturn(
                new LivraisonDTO(99L, 55L, 10L, "LIVREE", "SUI-1234", LocalDate.now(), LocalDate.now())
        );
        when(reclamationRepo.save(any(Reclamation.class))).thenAnswer(inv -> {
            Reclamation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        Reclamation result = service.creer(req);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getReference()).startsWith("REC-");
        assertThat(result.getLivraisonId()).isEqualTo(99L);
        assertThat(result.getStatut()).isEqualTo(StatutReclamation.OUVERTE);
        assertThat(result.getPriorite()).isEqualTo(PrioriteReclamation.HAUTE);
        assertThat(result.getHistorique()).hasSize(1);
        verify(publisher).reclamationCreated(any(ReclamationCreatedEvent.class));
    }

    @Test
    void creer_reclamation_rejette_si_commande_appartient_a_un_autre_utilisateur() {
        CreateReclamationRequest req = new CreateReclamationRequest(
                10L, 55L, null, null,
                "Produit manquant", "Il manque un article",
                CategorieReclamation.ARTICLE_MANQUANT, null, null
        );
        when(commandeClient.getCommande(55L)).thenReturn(
                new CommandeDTO(55L, 999L, 50.0, 0.0, "PAYEE", LocalDateTime.now(), null, List.of())
        );

        assertThatThrownBy(() -> service.creer(req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("n'appartient pas");
        verify(reclamationRepo, never()).save(any());
    }

    @Test
    void creer_reclamation_rejette_si_commande_introuvable() {
        CreateReclamationRequest req = new CreateReclamationRequest(
                10L, 404L, null, null,
                "Retard", "Toujours rien reçu",
                CategorieReclamation.RETARD_LIVRAISON, null, null
        );
        Request dummyRequest = Request.create(Request.HttpMethod.GET, "/api/commandes/404", Map.of(), null, StandardCharsets.UTF_8, null);
        when(commandeClient.getCommande(404L)).thenThrow(
                new FeignException.NotFound("Not Found", dummyRequest, null, Map.of())
        );

        assertThatThrownBy(() -> service.creer(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Commande introuvable");
    }

    @Test
    void changerStatut_valide_met_a_jour_historique_et_publie_evenement() {
        Reclamation existing = Reclamation.builder()
                .id(1L).reference("REC-12345678").userId(10L).orderId(55L)
                .titre("Test").description("Desc")
                .categorie(CategorieReclamation.PRODUIT_DEFECTUEUX)
                .priorite(PrioriteReclamation.MOYENNE)
                .statut(StatutReclamation.OUVERTE)
                .dateCreation(LocalDateTime.now())
                .build();

        when(reclamationRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(reclamationRepo.save(any(Reclamation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reclamation updated = service.changerStatut(1L, new UpdateStatutRequest(
                StatutReclamation.EN_COURS, "Prise en charge", "Nous vérifions votre dossier"
        ));

        assertThat(updated.getStatut()).isEqualTo(StatutReclamation.EN_COURS);
        assertThat(updated.getReponseAdmin()).isEqualTo("Nous vérifions votre dossier");
        assertThat(updated.getHistorique()).hasSize(1);
        verify(publisher).reclamationStatusChanged(any(ReclamationStatusChangedEvent.class));
    }

    @Test
    void changerStatut_invalide_lance_illegalStateException() {
        Reclamation existing = Reclamation.builder()
                .id(1L).reference("REC-12345678").userId(10L)
                .titre("Test").description("Desc")
                .categorie(CategorieReclamation.AUTRE)
                .priorite(PrioriteReclamation.BASSE)
                .statut(StatutReclamation.FERMEE)
                .dateCreation(LocalDateTime.now())
                .build();
        when(reclamationRepo.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.changerStatut(1L, new UpdateStatutRequest(
                StatutReclamation.EN_COURS, "Réouverture", null
        ))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ajouterCommentaire_client_repasse_en_cours_si_en_attente_client() {
        Reclamation existing = Reclamation.builder()
                .id(2L).reference("REC-87654321").userId(10L)
                .titre("Photo demandée").description("Desc")
                .categorie(CategorieReclamation.COLIS_ENDOMMAGE)
                .priorite(PrioriteReclamation.HAUTE)
                .statut(StatutReclamation.EN_ATTENTE_CLIENT)
                .dateCreation(LocalDateTime.now())
                .build();
        when(reclamationRepo.findById(2L)).thenReturn(Optional.of(existing));
        when(reclamationRepo.save(any(Reclamation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reclamation updated = service.ajouterCommentaire(2L, new AjouterCommentaireRequest(
                10L, RoleAuteur.CLIENT, "Voici les détails demandés."
        ));

        assertThat(updated.getStatut()).isEqualTo(StatutReclamation.EN_COURS);
        assertThat(updated.getCommentaires()).hasSize(1);
        assertThat(updated.getHistorique()).hasSize(1);
    }
}
