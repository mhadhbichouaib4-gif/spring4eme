package com.esprit.reclamation.entity;

import com.esprit.reclamation.enums.StatutReclamation;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueReclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private StatutReclamation ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReclamation nouveauStatut;

    @Column(length = 500)
    private String commentaire;

    @Column(nullable = false)
    private LocalDateTime dateModification;
}
