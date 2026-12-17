package com.esprit.reclamation.repository;

import com.esprit.reclamation.entity.Reclamation;
import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.StatutReclamation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    Optional<Reclamation> findByReference(String reference);

    List<Reclamation> findByUserIdOrderByDateCreationDesc(Long userId);

    List<Reclamation> findByOrderIdOrderByDateCreationDesc(Long orderId);

    @Query("""
            SELECT r FROM Reclamation r
            WHERE (:statut IS NULL OR r.statut = :statut)
              AND (:categorie IS NULL OR r.categorie = :categorie)
              AND (:priorite IS NULL OR r.priorite = :priorite)
              AND (:userId IS NULL OR r.userId = :userId)
            ORDER BY r.dateCreation DESC
            """)
    List<Reclamation> search(
            @Param("statut") StatutReclamation statut,
            @Param("categorie") CategorieReclamation categorie,
            @Param("priorite") PrioriteReclamation priorite,
            @Param("userId") Long userId
    );
}
