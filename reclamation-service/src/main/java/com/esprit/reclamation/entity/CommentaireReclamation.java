package com.esprit.reclamation.entity;

import com.esprit.reclamation.enums.RoleAuteur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentaireReclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long auteurId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleAuteur roleAuteur;

    @Column(nullable = false, length = 1500)
    private String message;

    @Column(nullable = false)
    private LocalDateTime dateCreation;
}
