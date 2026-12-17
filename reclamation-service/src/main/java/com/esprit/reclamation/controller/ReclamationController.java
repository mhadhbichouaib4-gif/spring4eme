package com.esprit.reclamation.controller;

import com.esprit.reclamation.dto.AjouterCommentaireRequest;
import com.esprit.reclamation.dto.CreateReclamationRequest;
import com.esprit.reclamation.dto.ReclamationStatsDTO;
import com.esprit.reclamation.dto.UpdateStatutRequest;
import com.esprit.reclamation.entity.Reclamation;
import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.StatutReclamation;
import com.esprit.reclamation.service.ReclamationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
@RequiredArgsConstructor
@Tag(name = "Réclamations", description = "Gestion des réclamations clients et suivi de résolution")
public class ReclamationController {

    private final ReclamationService service;

    @Operation(summary = "Créer une réclamation", description = "Enregistre une réclamation client, vérifie la commande si fournie et publie un événement RabbitMQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réclamation créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Commande associée introuvable"),
            @ApiResponse(responseCode = "409", description = "La commande n'appartient pas à cet utilisateur")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reclamation creer(@Valid @RequestBody CreateReclamationRequest req) {
        return service.creer(req);
    }

    @Operation(summary = "Lister / filtrer les réclamations")
    @GetMapping
    public List<Reclamation> lister(
            @Parameter(description = "Filtrer par statut") @RequestParam(required = false) StatutReclamation statut,
            @Parameter(description = "Filtrer par catégorie") @RequestParam(required = false) CategorieReclamation categorie,
            @Parameter(description = "Filtrer par priorité") @RequestParam(required = false) PrioriteReclamation priorite,
            @Parameter(description = "Filtrer par utilisateur") @RequestParam(required = false) Long userId
    ) {
        return service.lister(statut, categorie, priorite, userId);
    }

    @Operation(summary = "Statistiques des réclamations")
    @GetMapping("/stats")
    public ReclamationStatsDTO stats() {
        return service.getStats();
    }

    @Operation(summary = "Récupérer une réclamation par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réclamation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    })
    @GetMapping("/{id}")
    public Reclamation get(@Parameter(description = "ID de la réclamation") @PathVariable Long id) {
        return service.trouver(id);
    }

    @Operation(summary = "Récupérer une réclamation par référence")
    @GetMapping("/reference/{reference}")
    public Reclamation getParReference(@PathVariable String reference) {
        return service.trouverParReference(reference);
    }

    @Operation(summary = "Lister les réclamations d'un utilisateur")
    @GetMapping("/user/{userId}")
    public List<Reclamation> parUtilisateur(@PathVariable Long userId) {
        return service.listerParUtilisateur(userId);
    }

    @Operation(summary = "Lister les réclamations d'une commande")
    @GetMapping("/commande/{orderId}")
    public List<Reclamation> parCommande(@PathVariable Long orderId) {
        return service.listerParCommande(orderId);
    }

    @Operation(summary = "Changer le statut d'une réclamation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable"),
            @ApiResponse(responseCode = "409", description = "Transition de statut invalide")
    })
    @PatchMapping("/{id}/statut")
    public Reclamation changerStatut(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatutRequest req
    ) {
        return service.changerStatut(id, req);
    }

    @Operation(summary = "Ajouter un commentaire sur une réclamation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Commentaire ajouté"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable"),
            @ApiResponse(responseCode = "409", description = "Réclamation déjà clôturée")
    })
    @PostMapping("/{id}/commentaires")
    public Reclamation ajouterCommentaire(
            @PathVariable Long id,
            @Valid @RequestBody AjouterCommentaireRequest req
    ) {
        return service.ajouterCommentaire(id, req);
    }

    @Operation(summary = "Supprimer une réclamation ouverte")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réclamation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réclamation introuvable"),
            @ApiResponse(responseCode = "409", description = "Statut incompatible avec la suppression")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
