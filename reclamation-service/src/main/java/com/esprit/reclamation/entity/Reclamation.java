package com.esprit.reclamation.entity;

import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import com.esprit.reclamation.enums.StatutReclamation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @Column(nullable = false)
    private Long userId;

    private Long orderId;

    private Long livraisonId;

    private String produitId;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategorieReclamation categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioriteReclamation priorite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReclamation statut;

    @Column(length = 1500)
    private String reponseAdmin;

    private String pieceJointeUrl;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    private LocalDateTime dateMiseAJour;

    private LocalDateTime dateResolution;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "reclamation_id")
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("dateModification ASC")
    @Builder.Default
    private List<HistoriqueReclamation> historique = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "reclamation_id")
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("dateCreation ASC")
    @Builder.Default
    private List<CommentaireReclamation> commentaires = new ArrayList<>();
}
