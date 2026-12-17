package com.esprit.reclamation.repository;

import com.esprit.reclamation.entity.CommentaireReclamation;
import com.esprit.reclamation.entity.HistoriqueReclamation;
import com.esprit.reclamation.entity.Reclamation;
import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.RoleAuteur;
import com.esprit.reclamation.enums.StatutReclamation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ReclamationRepositoryTest {

    @Autowired
    private ReclamationRepository repository;

    @Test
    void sauvegarde_et_recherche_avec_historique_et_commentaires() {
        LocalDateTime now = LocalDateTime.now();
        Reclamation rec = Reclamation.builder()
                .reference("REC-TEST0001")
                .userId(7L)
                .orderId(42L)
                .titre("Colis manquant")
                .description("Un produit manque dans le colis")
                .categorie(CategorieReclamation.ARTICLE_MANQUANT)
                .priorite(PrioriteReclamation.HAUTE)
                .statut(StatutReclamation.OUVERTE)
                .dateCreation(now)
                .dateMiseAJour(now)
                .build();

        rec.getHistorique().add(HistoriqueReclamation.builder()
                .nouveauStatut(StatutReclamation.OUVERTE)
                .commentaire("Création")
                .dateModification(now)
                .build());
        rec.getCommentaires().add(CommentaireReclamation.builder()
                .auteurId(7L)
                .roleAuteur(RoleAuteur.CLIENT)
                .message("Merci de vérifier")
                .dateCreation(now)
                .build());

        Reclamation saved = repository.saveAndFlush(rec);
        List<Reclamation> found = repository.search(StatutReclamation.OUVERTE, CategorieReclamation.ARTICLE_MANQUANT, null, 7L);

        assertThat(saved.getId()).isNotNull();
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getHistorique()).hasSize(1);
        assertThat(found.get(0).getCommentaires()).hasSize(1);
    }
}
