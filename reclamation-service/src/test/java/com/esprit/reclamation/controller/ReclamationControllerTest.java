package com.esprit.reclamation.controller;

import com.esprit.reclamation.dto.CreateReclamationRequest;
import com.esprit.reclamation.dto.ReclamationStatsDTO;
import com.esprit.reclamation.dto.UpdateStatutRequest;
import com.esprit.reclamation.entity.Reclamation;
import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.StatutReclamation;
import com.esprit.reclamation.exception.GlobalExceptionHandler;
import com.esprit.reclamation.service.ReclamationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReclamationController.class)
@Import(GlobalExceptionHandler.class)
class ReclamationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReclamationService service;

    @Test
    void creer_retourne_201_quand_valide() throws Exception {
        CreateReclamationRequest req = new CreateReclamationRequest(
                1L, 10L, null, null,
                "Article cassé", "Écran fissuré",
                CategorieReclamation.PRODUIT_DEFECTUEUX, PrioriteReclamation.HAUTE, null
        );
        Reclamation created = Reclamation.builder()
                .id(1L).reference("REC-AABBCCDD").userId(1L).orderId(10L)
                .titre("Article cassé").description("Écran fissuré")
                .categorie(CategorieReclamation.PRODUIT_DEFECTUEUX)
                .priorite(PrioriteReclamation.HAUTE)
                .statut(StatutReclamation.OUVERTE)
                .dateCreation(LocalDateTime.now())
                .build();

        when(service.creer(any(CreateReclamationRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/reclamations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("REC-AABBCCDD"))
                .andExpect(jsonPath("$.statut").value("OUVERTE"));
    }

    @Test
    void creer_retourne_400_si_titre_manquant() throws Exception {
        CreateReclamationRequest req = new CreateReclamationRequest(
                1L, 10L, null, null,
                "", "Description présente",
                CategorieReclamation.AUTRE, null, null
        );

        mockMvc.perform(post("/api/reclamations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.titre").exists());
    }

    @Test
    void changerStatut_retourne_409_si_transition_invalide() throws Exception {
        when(service.changerStatut(eq(1L), any(UpdateStatutRequest.class)))
                .thenThrow(new IllegalStateException("Transition de statut invalide"));

        mockMvc.perform(patch("/api/reclamations/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateStatutRequest(StatutReclamation.EN_COURS, null, null))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erreur").value("Transition de statut invalide"));
    }

    @Test
    void stats_retourne_200() throws Exception {
        when(service.getStats()).thenReturn(new ReclamationStatsDTO(
                3L,
                Map.of(StatutReclamation.OUVERTE, 2L, StatutReclamation.RESOLUE, 1L),
                Map.of(CategorieReclamation.RETARD_LIVRAISON, 3L)
        ));

        mockMvc.perform(get("/api/reclamations/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }
}
