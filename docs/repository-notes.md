# Atelier 3 — Notes sur la couche Repository

## 1. Choix des interfaces Spring Data JPA

| Interface | Étend | Justification |
| :--- | :--- | :--- |
| `IAgenceRepository` | `JpaRepository<Agence, Long>` | CRUD complet, `findAll()` renvoie une `List`, support du tri/pagination et des méthodes JPA (`flush`, `saveAndFlush`, `getReferenceById`). |
| `IEmployeRepository` | `JpaRepository<Employe, Long>` | CRUD complet avec retour en `List`, pagination et tri pour lister les employés par agence ou rôle. |
| `IVehiculeRepository` | `JpaRepository<Vehicule, Long>` | CRUD complet, pagination/tri sur le catalogue de véhicules, `getReferenceById` utile pour lier une réservation/maintenance sans charger tout le véhicule. |
| `IEquipementRepository` | `JpaRepository<Equipement, Long>` | CRUD complet et retour en `List` pour gérer le catalogue d'équipements des véhicules. |
| `IClientRepository` | `JpaRepository<Client, Long>` | CRUD complet avec `List`, tri et pagination pour le suivi de la clientèle. |
| `IReservationRepository` | `JpaRepository<Reservation, Long>` | CRUD complet, tri chronologique, pagination et suppression passant par le contexte de persistance. |
| `IContratRepository` | `JpaRepository<Contrat, Long>` | CRUD complet, `findAll()` renvoie une `List`, `saveAndFlush` disponible. La suppression via `deleteById` respecte `CascadeType.ALL` et `orphanRemoval = true` vers `Paiement` (contrairement à `deleteAllInBatch`). |
| `IPaiementRepository` | `JpaRepository<Paiement, Long>` | Permet la consultation (`findAll`, `findById`) avec retour en `List` et pagination. En écriture, la logique métier passe par l'agrégat parent `Contrat`. |
| `IMaintenanceRepository` | `JpaRepository<Maintenance, Long>` | CRUD complet avec `List`, tri et pagination pour le suivi des maintenances par véhicule. |

---

## 2. Anomalies SonarQube for IDE relevées et corrigées

| Anomalie SonarQube for IDE | Règle / explication | Correction apportée |
| :--- | :--- | :--- |
| Utilisation potentielle de `@Data` sur des entités JPA (`@Entity`) | **S7027 / bonnes pratiques JPA-Lombok** : `@Data` génère `equals`, `hashCode` et `toString` sur tous les champs, provoquant des boucles infinies (`StackOverflowError`) et des chargements LAZY involontaires sur les associations bidirectionnelles. | Utilisation ciblée de `@Getter`, `@Setter`, `@NoArgsConstructor` et `@AllArgsConstructor` uniquement sur toutes les entités du package `domain`. |
| Annotation `@Repository` redondante sur une interface Spring Data | Convention Spring Data : Spring génère automatiquement un proxy et traduit déjà les exceptions sur les interfaces étendant `JpaRepository`. Ajouter `@Repository` constitue du code redondant. | Suppression de `@Repository` sur les 9 interfaces `I...Repository` du package `repository`. |
| Imports inutilisés ou wildcard lors de l'édition des entités/repositories | **S1128** : les imports inutilisés alourdissent la lecture et signalent du code mort résiduel. | Nettoyage de tous les imports inutilisés dans `domain` et `repository` (ex. suppression de `CrudRepository` après passage de `IContratRepository` à `JpaRepository`). |
| Propriété dépréciée `spring.jpa.database-platform` dans `application.properties` | Avertissement Hibernate (`HHH90000025`) : spécifier `MySQLDialect` manuellement est inutile et déprécié avec Hibernate 7 / Spring Boot 4 car le dialecte est auto-détecté depuis les métadonnées JDBC. | Suppression de `spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect` de `application.properties`. |
