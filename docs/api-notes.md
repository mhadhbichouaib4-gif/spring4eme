# Atelier 5 — Notes sur l'API REST, Postman et Swagger

## A. Endpoints exposés

> Préfixe global : `server.servlet.context-path=/api` (port configuré dans `application.properties` : `8085`).

| Contrôleur | Verbe et route | Service appelé | Code de succès | Codes d'erreur |
| :--- | :--- | :--- | :--- | :--- |
| `AgenceController` | `GET /api/agences` | `IAgenceService.findAll()` | `200` | — |
| `AgenceController` | `GET /api/agences/{id}` | `IAgenceService.findById(id)` | `200` | `404` |
| `AgenceController` | `POST /api/agences` | `IAgenceService.create(agence)` | `201` | `400` |
| `AgenceController` | `PUT /api/agences/{id}` | `IAgenceService.update(id, agence)` | `200` | `400`, `404` |
| `AgenceController` | `DELETE /api/agences/{id}` | `IAgenceService.deleteById(id)` | `204` | `404` |
| `EmployeController` | `GET /api/employes` | `IEmployeService.findAll()` | `200` | — |
| `EmployeController` | `GET /api/employes/{id}` | `IEmployeService.findById(id)` | `200` | `404` |
| `EmployeController` | `POST /api/employes` | `IEmployeService.create(employe)` | `201` | `400` |
| `EmployeController` | `PUT /api/employes/{id}` | `IEmployeService.update(id, employe)` | `200` | `400`, `404` |
| `EmployeController` | `DELETE /api/employes/{id}` | `IEmployeService.deleteById(id)` | `204` | `404` |
| `VehiculeController` | `GET /api/vehicules` | `IVehiculeService.findAll()` | `200` | — |
| `VehiculeController` | `GET /api/vehicules/{id}` | `IVehiculeService.findById(id)` | `200` | `404` |
| `VehiculeController` | `POST /api/vehicules` | `IVehiculeService.create(vehicule)` | `201` | `400` |
| `VehiculeController` | `PUT /api/vehicules/{id}` | `IVehiculeService.update(id, vehicule)` | `200` | `400`, `404` |
| `VehiculeController` | `DELETE /api/vehicules/{id}` | `IVehiculeService.deleteById(id)` | `204` | `404` |
| `EquipementController` | `GET /api/equipements` | `IEquipementService.findAll()` | `200` | — |
| `EquipementController` | `GET /api/equipements/{id}` | `IEquipementService.findById(id)` | `200` | `404` |
| `EquipementController` | `POST /api/equipements` | `IEquipementService.create(equipement)` | `201` | `400` |
| `EquipementController` | `PUT /api/equipements/{id}` | `IEquipementService.update(id, equipement)` | `200` | `400`, `404` |
| `EquipementController` | `DELETE /api/equipements/{id}` | `IEquipementService.deleteById(id)` | `204` | `404` |
| `ClientController` | `GET /api/clients` | `IClientService.findAll()` | `200` | — |
| `ClientController` | `GET /api/clients/{id}` | `IClientService.findById(id)` | `200` | `404` |
| `ClientController` | `POST /api/clients` | `IClientService.create(client)` | `201` | `400` |
| `ClientController` | `PUT /api/clients/{id}` | `IClientService.update(id, client)` | `200` | `400`, `404` |
| `ClientController` | `DELETE /api/clients/{id}` | `IClientService.deleteById(id)` | `204` | `404` |
| `ReservationController` | `GET /api/reservations` | `IReservationService.findAll()` | `200` | — |
| `ReservationController` | `GET /api/reservations/{id}` | `IReservationService.findById(id)` | `200` | `404` |
| `ReservationController` | `POST /api/reservations` | `IReservationService.create(reservation)` | `201` | `400` |
| `ReservationController` | `PUT /api/reservations/{id}` | `IReservationService.update(id, reservation)` | `200` | `400`, `404` |
| `ReservationController` | `DELETE /api/reservations/{id}` | `IReservationService.deleteById(id)` | `204` | `404` |
| `ContratController` | `GET /api/contrats` | `IContratService.findAll()` | `200` | — |
| `ContratController` | `GET /api/contrats/{id}` | `IContratService.findById(id)` | `200` | `404` |
| `ContratController` | `POST /api/contrats` | `IContratService.create(contrat)` | `201` | `400` |
| `ContratController` | `PUT /api/contrats/{id}` | `IContratService.update(id, contrat)` | `200` | `400`, `404` |
| `ContratController` | `DELETE /api/contrats/{id}` | `IContratService.deleteById(id)` | `204` | `404` |
| `PaiementController` | `GET /api/paiements` | `IPaiementService.findAll()` | `200` | — |
| `PaiementController` | `GET /api/paiements/{id}` | `IPaiementService.findById(id)` | `200` | `404` (`405` si `POST`) |
| `MaintenanceController` | `GET /api/maintenances` | `IMaintenanceService.findAll()` | `200` | — |
| `MaintenanceController` | `GET /api/maintenances/{id}` | `IMaintenanceService.findById(id)` | `200` | `404` |
| `MaintenanceController` | `POST /api/maintenances` | `IMaintenanceService.create(maintenance)` | `201` | `400` |
| `MaintenanceController` | `PUT /api/maintenances/{id}` | `IMaintenanceService.update(id, maintenance)` | `200` | `400`, `404` |
| `MaintenanceController` | `DELETE /api/maintenances/{id}` | `IMaintenanceService.deleteById(id)` | `204` | `404` |

---

## B. Annotations Jackson

| Association | Annotation retenue | Justification |
| :--- | :--- | :--- |
| `Contrat.paiements` ↔ `Paiement.contrat` | `@JsonManagedReference("contrat-paiements")` côté `Contrat.paiements` et `@JsonBackReference("contrat-paiements")` côté `Paiement.contrat` | Relation de composition (`cascade = ALL`) : les paiements sont sérialisés et désérialisés dans le JSON du `Contrat`, tandis que Jackson rétablit le lien inverse sans provoquer de boucle infinie. |
| `Agence.vehicules` / `Agence.employes` | `@JsonIgnore` sur les listes côté `Agence` | L'enfant (`Vehicule` / `Employe`) est créé séparément en passant `{"agence": {"idAgence": 1}}`. Ignorer la liste évite la récursion tout en permettant de lire/écrire `agence` sur l'enfant. |
| `Vehicule.reservations` / `Vehicule.maintenances` / `Equipement.vehicules` / `Client.reservations` / `Reservation.contrat` | `@JsonIgnore` côté inverse | Évite les boucles infinies de sérialisation JSON sans bloquer la désérialisation de `client`, `vehicule` ou `reservation` côté propriétaire. |
| Entités cibles de `@ManyToOne(LAZY)` (`Agence`, `Client`, `Vehicule`, `Reservation`, `Contrat`) | `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})` | Empêche l'erreur `No serializer found for ByteBuddyInterceptor` lorsque Jackson sérialise un proxy Hibernate LAZY. |

**Différence entre `@JsonBackReference` et `@JsonIgnore` :**
- `@JsonBackReference` fonctionne en binôme avec `@JsonManagedReference` : la propriété est omise en sérialisation (pour casser la boucle) mais **reconstruite automatiquement** en désérialisation à partir du parent. Elle ne doit pas être utilisée si l'enfant est envoyé indépendamment avec une référence vers le parent (ex. `Reservation.client`), car la propriété serait ignorée à la lecture du JSON.
- `@JsonIgnore` ignore complètement l'attribut dans les deux sens (sérialisation et désérialisation), et convient donc aux côtés inverses (`@OneToMany` / `@OneToOne(mappedBy=...)`) lorsque les enfants sont créés via leur propre endpoint.

---

## C. Postman et Swagger

- **Postman** permet de construire des scénarios de tests rejouables avec variables d'environnement (`{{baseUrl}}`, `{{contratId}}`) et assertions automatiques (`pm.test(...)`), par exemple pour vérifier le scénario complet de cascade `Contrat → Paiement` (`POST /api/contrats` avec paiements imbriqués, vérification via `GET /api/paiements`, puis `DELETE /api/contrats/{id}` entraînant un `404` sur les paiements supprimés en cascade) ainsi que les cas d'erreur `400`, `404` et `405`.
- **Swagger UI (`/api/swagger-ui.html`) + OpenAPI (`/api/v3/api-docs`)** génère et expose automatiquement le contrat d'API synchronisé avec le code Java (`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`) et permet une exploration interactive immédiate depuis le navigateur.

---

## D. Anomalies SonarQube for IDE relevées et corrigées

| Anomalie SonarQube for IDE | Règle / explication | Correction apportée |
| :--- | :--- | :--- |
| Injection par champ (`@Autowired`) dans un contrôleur | **java:S6813** : les contrôleurs doivent recevoir leurs dépendances par constructeur. | Utilisation systématique de `private final I...Service` avec `@RequiredArgsConstructor` dans les 9 contrôleurs. |
| Imports inutilisés ou génériques lors de la création des contrôleurs | **java:S1128** : imports inutiles ou non utilisés. | Nettoyage de tous les imports inutilisés (ex. suppression de `HttpStatus` / `ResponseStatus` dans `PaiementController` en lecture seule). |
| Sérialisation directe des entités JPA dans l'API | Couplage schéma/API et exposition potentielle de proxys LAZY Hibernate (note pédagogique : sera résolu par l'introduction des DTO au Chapitre 10). | Encapsulation des boucles via `@JsonManagedReference`/`@JsonBackReference`/`@JsonIgnore` et protection des proxys LAZY via `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})`. |

---

## E. Questions de compréhension

1. **Quel composant reçoit toutes les requêtes, et comment retrouve-t-il la méthode du contrôleur à appeler ?**
   Le `DispatcherServlet` de Spring MVC agit comme *Front Controller* : il reçoit toutes les requêtes HTTP, consulte le `HandlerMapping` (qui associe URL + verbe HTTP déclarés via `@RequestMapping`, `@GetMapping`, `@PostMapping`, etc.) et délègue à la méthode correspondante via un `HandlerAdapter`.

2. **Pourquoi `ContratController` dépend-il de `IContratService` et non de `ContratRepository` ni de `ContratServiceImpl` ?**
   Le contrôleur ne doit jamais accéder directement au repository pour respecter la séparation en couches (la logique métier et les validations appartiennent au service). Il dépend de l'interface `IContratService` (abstraction) et non de `ContratServiceImpl` pour réduire le couplage et respecter l'inversion de dépendance.

3. **Pourquoi un `POST` renvoie-t-il `201` et un `DELETE` `204` ? Pourquoi une ressource absente donne-t-elle `404` et non `500` ?**
   - `201 Created` indique qu'une nouvelle ressource a été créée avec succès ; `204 No Content` indique que la suppression a réussi et qu'il n'y a plus de ressource à retourner dans le corps.
   - Une ressource absente est une erreur client (identifiant inexistant) gérée par `ResourceNotFoundException` et traduite en `404 Not Found` par le `GlobalExceptionHandler`, et non une défaillance interne imprévue du serveur (`500`).

4. **Pourquoi `PaiementController` n'expose-t-il que des `GET` ? Quelle réponse reçoit un `POST /api/paiements` ?**
   `Paiement` dépend d'une relation de composition avec `Contrat` (`cascade = ALL`, `orphanRemoval = true`) : les paiements sont gérés uniquement à travers le `Contrat`. Un `POST /api/paiements` reçoit `405 Method Not Allowed` car seule la méthode `GET` est mappée sur `/paiements`.

5. **Quels risques présente l'exposition directe des entités JPA ? Pourquoi `Contrat.paiements` utilise-t-il `@JsonManagedReference` alors que `Agence.vehicules` utilise `@JsonIgnore` ?**
   - Exposer les entités JPA couple le contrat de l'API à la structure de la base de données, expose des champs internes, et peut provoquer des erreurs de sérialisation sur les proxys LAZY ou des injections indésirables de champs/associations (`over-posting`).
   - `Contrat.paiements` utilise `@JsonManagedReference` car les paiements sont créés dans le JSON du contrat (composition), alors que `Agence.vehicules` utilise `@JsonIgnore` car un véhicule est créé séparément en passant son `agence`.
