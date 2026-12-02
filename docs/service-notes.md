# Atelier 4 — Notes sur la couche Service, IoC et injection de dépendances

## A. Modes d'injection comparés

| Critère | Injection par constructeur (`@RequiredArgsConstructor` + `final`) | Injection par attribut (`@Autowired` sur le champ) |
| :--- | :--- | :--- |
| Champ `final` possible ? | **Oui** : garantit l'immutabilité de la dépendance après construction. | **Non** : le champ doit être modifiable car Spring l'injecte après le constructeur. |
| Dépendance visible dans la signature de la classe ? | **Oui** : le constructeur expose explicitement toutes les dépendances obligatoires. | **Non** : les dépendances sont cachées dans l'implémentation privée. |
| Utilisable avec `new` hors conteneur sans dépendance `null` ? | **Oui** : impossible d'instancier la classe sans lui fournir ses collaborateurs (ex. en test unitaire). | **Non** : `new ContratServiceImpl()` laisse le repository à `null` (`NullPointerException`). |
| Signalement SonarQube for IDE | Aucun signalement (bonne pratique recommandée). | **Oui (règle S6813)** : recommande de remplacer l'injection par champ par l'injection par constructeur. |

---

## B. Services de la couche métier

| Service | Dépendances injectées | Mode d'injection | Justification |
| :--- | :--- | :--- | :--- |
| `AgenceServiceImpl` | `IAgenceRepository` | Constructeur (`@RequiredArgsConstructor`) | Dépendance unique obligatoire, champ `final`, valide que `nom` et `ville` ne sont pas vides. |
| `EmployeServiceImpl` | `IEmployeRepository` | Constructeur (`@RequiredArgsConstructor`) | Dépendance `final` injectée par Spring via le constructeur unique ; valide `nom`, `prenom` et `role`. |
| `VehiculeServiceImpl` | `IVehiculeRepository` | Constructeur (`@RequiredArgsConstructor`) | Garantit un service sans état et refuse un `tarifJournalier` négatif ou des champs obligatoires manquants. |
| `EquipementServiceImpl` | `IEquipementRepository` | Constructeur (`@RequiredArgsConstructor`) | Dépendance typée par interface ; vérifie la présence d'un `libelle` non vide. |
| `ClientServiceImpl` | `IClientRepository` | Constructeur (`@RequiredArgsConstructor`) | Vérifie les champs d'identification (`nom`, `prenom`, `email`, `numPermis`) avant persistance. |
| `ReservationServiceImpl` | `IReservationRepository` | Constructeur (`@RequiredArgsConstructor`) | Injection par constructeur ; refuse `dateFin` antérieure à `dateDebut`. |
| `ContratServiceImpl` | `IContratRepository` | Constructeur (`@RequiredArgsConstructor`) | Refuse un `montantTotal` négatif, relie les `Paiement` au `Contrat` à la création et protège la collection à la mise à jour. |
| `PaiementServiceImpl` | `IPaiementRepository` | Constructeur (`@RequiredArgsConstructor`) | Service en lecture seule (`findById`, `findAll`) ; la création/suppression passe par `Contrat` (composition). |
| `MaintenanceServiceImpl` | `IMaintenanceRepository` | Constructeur (`@RequiredArgsConstructor`) | Injection par constructeur ; vérifie `dateDebut` obligatoire et cohérence `dateFin >= dateDebut`. |

---

## C. Diagnostic des messages d'erreur du conteneur

1. **Message 1 (`NoSuchBeanDefinitionException` sur `IContratService`) :**
   - **Exception :** `NoSuchBeanDefinitionException` (enveloppée dans `UnsatisfiedDependencyException`).
   - **Bean concerné :** `ContratServiceImpl` attendu dans `ContratController`.
   - **Deux causes probables :**
     1. Oubli de l'annotation `@Service` (ou `@Component`) sur `ContratServiceImpl`.
     2. `ContratServiceImpl` a été placée dans un package en dehors du périmètre du component scan (`tn.esprit.autoloc`).
   - **Correction :** Annoter `ContratServiceImpl` avec `@Service` et s'assurer qu'elle se trouve sous `tn.esprit.autoloc.service`.

2. **Message 2 (`NoUniqueBeanDefinitionException` entre `emailNotificateur` et `smsNotificateur`) :**
   - **Exception :** `NoUniqueBeanDefinitionException`.
   - **Deux corrections possibles :**
     1. Ajouter `@Primary` **sur la classe** de l'implémentation par défaut (ex. sur `EmailNotificateur`).
     2. Ajouter `@Qualifier("emailNotificateur")` (ou `"smsNotificateur"`) **sur le paramètre du constructeur** du contrôleur `NotificationController`.

3. **Message 3 (`BeanCurrentlyInCreationException` — dépendance circulaire) :**
   - **Cause :** `ClientServiceImpl` et `ReservationServiceImpl` s'injectent mutuellement.
   - **Pourquoi impossible à contourner avec le constructeur :** Pour instancier `ClientServiceImpl`, Spring doit d'abord avoir une instance complète de `ReservationServiceImpl`, qui elle-même exige une instance complète de `ClientServiceImpl` (blocage mutuel dès l'instanciation).
   - **Piste de conception :** Supprimer la dépendance circulaire en faisant dépendre le service métier du repository de l'autre entité (ex. `ClientServiceImpl` injecte `IReservationRepository` au lieu de `IReservationService`), ou extraire la logique partagée dans un troisième service dédié.

---

## D. Anomalies SonarQube for IDE relevées et corrigées

| Anomalie SonarQube for IDE | Règle / explication | Correction apportée |
| :--- | :--- | :--- |
| Injection par attribut avec `@Autowired` lors de l'étape comparative | **java:S6813** : *Field dependency injection should not be used* — rend les dépendances cachées et empêche l'utilisation de champs `final`. | Remplacement par un champ `private final` et `@RequiredArgsConstructor` (injection par constructeur). |
| Lever une exception générique (`throw new RuntimeException(...)`) | **java:S112** : *Generic exceptions should never be thrown* — empêche les couches supérieures de distinguer précisément le type d'erreur. | Utilisation de l'exception métier dédiée `ResourceNotFoundException` (pour les 404) et `IllegalArgumentException` (pour les validations métier 400). |
| Duplication des contrôles `null`/`blank`/négatifs dans chaque service | **Code Smell (duplication)** : répétition des mêmes blocs `if (...) throw new IllegalArgumentException(...)` dans 8 services. | Factorisation dans l'utilitaire package-private `ServiceValidation`. |

---

## E. Questions de compréhension

1. **Où est le `new` de `ContratServiceImpl` et qui l'exécute ?**
   Il n'y en a aucun dans notre code : c'est le conteneur Spring IoC (`ApplicationContext`) qui détecte `@Service` au démarrage et instancie `ContratServiceImpl` par réflexion en appelant son constructeur avec le proxy de `IContratRepository`.

2. **Pourquoi un contrôleur dépendra-t-il de `IContratService` et non de `ContratServiceImpl` ?**
   Pour respecter le principe d'inversion de dépendance (faible couplage) : le contrôleur dépend d'une abstraction (le contrat métier), ce qui permet de remplacer l'implémentation ou de la mocker en test sans modifier le contrôleur.

3. **Pourquoi un service singleton doit-il rester sans état ? Donner un exemple de bug.**
   Une seule instance du bean est partagée par tous les threads traitant les requêtes HTTP concurrentes. Si le service stockait un attribut modifiable (ex. `private Contrat contratCourant;`), la requête d'un utilisateur B écraserait la valeur en cours de traitement pour l'utilisateur A (condition de course / fuite de données).

4. **Pourquoi `update` charge-t-il l'entité existante avant d'appeler `save` au lieu de lui passer directement l'objet reçu ?**
   Passer directement l'objet reçu écraserait les champs non fournis par `null`, risquerait de créer une nouvelle ligne ou, sur `Contrat` muni de `orphanRemoval = true`, viderait la collection des `paiements` existants en base.

5. **Quelle différence entre `@Component` et `@Bean` ? Entre `@Primary` et `@Qualifier` ? Pourquoi `IPaiementService` n'expose-t-il ni création, ni modification, ni suppression ?**
   - `@Component` est une annotation de classe détectée par le component scan ; `@Bean` s'applique à une méthode dans une classe `@Configuration` pour instancier manuellement des classes (souvent issues de bibliothèques externes).
   - `@Primary` désigne l'implémentation par défaut au niveau de la classe productrice ; `@Qualifier` sélectionne explicitement un bean nommé au point d'injection.
   - `Paiement` est un enfant en relation de composition avec `Contrat` (`cascade = ALL`, `orphanRemoval = true`) : son cycle de vie dépend exclusivement du parent `Contrat`, donc `IPaiementService` est restreint à la lecture seule.
