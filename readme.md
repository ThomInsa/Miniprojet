# Mini Projet

## Sujet

Pour ce mini projet vous ne devrez pas coder d’interface web. Plus précisément vous créerez une unique page web qui récapitule tous les tests et leurs résultats.
Par contre vous devrez coder tout le backend proprement, avec une façade documentée
Vous devez mettre en place un site de ressourcerie.

Différente associations locales souhaitent pouvoir échanger des matériels dont elles n'ont plus l'usage.

Une personne désignée pour chaque association (on l'appellera la personne contact) peut déposer des offres sur le site. Tous les membres des associations peuvent ensuite consulter les offres et indiquer leur intérêt (demande) pour un matériel.

Les offres sont classées en catégories. Une offre peut apparaître dans plusieurs catégories.

Les demandes sont triées par ordre de réception, et c'est du "premier arrivé premier servi". On conserve néanmoins toutes les demandes car il se peut que certaines soient annulées. Les demandeurs savent à quel rang leur demande se situe.

Les personnes contacts de chaque association consultent régulièrement le site pour voir si des demandes sont arrivées pour leurs offres. Ils valident alors le transfert. Les offres et demandes sont ensuite archivées pour établir des statistiques.

On peut à tout moment savoir combien d'offres on été faites par chaque associations, et combien d'offres chaque association a gagnée.

Le travail est à réaliser en binôme.

Le contrôleur ne comportera qu’une méthode, qui enchaîne tous les appels de tests à la façade, et envoie la description des tests et le résultat de chaque test à une unique page web récapitulant tout cela.

## Phase 1

    Faire le modèle objet de la base de données (diagramme uml)

    Donner la signature de chaque méthode de la façade sur papier ou en java. A ce stade ne pas coder les méthodes. Par contre expliquer ce qu'elles vont faire, ce qu'elles reçoivent entrée et ce qu'elles renvoient.

### Diagramme UML

### Signature de chaque méthode de la façade

#### 1. Gestion des associations et membres


```java
void createAssociation(String name, String contactName)
```
- **Description :** Enregistre une nouvelle association avec le nom de sa personne contact
- **Entrée :** Le nom de l'association et le nom de la personne contact
- **Sortie :** Aucune

<br><br>

```java
void addMember(String associationName, String memberName)
```
- **Description :** Ajoute un membre à une association existante
- **Entrée :** Le nom de l'association et le nom du membre
- **Sortie :** Aucune

<br><br>

#### 2. Gestion des Offres

```java
void createCategory(String categoryName)
```
- **Description :** Crée une nouvelle catégorie de matériel
- **Entrée :** Le nom de la catégorie
- **Sortie :** Aucune

<br><br>

```java
String postOffer(String associationName, String description, List<String> categories)
```
- **Description :** Permet à une association de déposer une offre de matériel
- **Entrée :** Le nom de l'association, la description du matériel, et la liste des catégories associées
- **Sortie :** L'id de l'offre créée

<br><br>

```java
List<OfferDTO> listAllOffers()
```
- **Description :** Récupère la liste de toutes les offres disponibles (non validées/archivées)
- **Entrée :** Aucune
- **Sortie :** Une liste de DTO représentant les offres


<br><br>

```java
List<OfferDTO> searchOffersByCategory(String category)
```
- **Description :** Récupère les offres disponibles filtrées par catégorie
- **Entrée :** Le nom de la catégorie
- **Sortie :** Une liste d'offres

<br><br>

#### 3. Gestion des Demandes

```java
int createRequest(String offerId, String associationName)
```
- **Description :** Enregistre l'intérêt d'une association pour une offre spécifique. La demande est ajoutée à la file d'attente
- **Entrée :** L'identifiant de l'offre et le nom de l'association qui fait la demande
- **Sortie :** Le rang de la demande dans la file d'attente

<br><br>

```java
int getRequestRank(String offerId, String associationName)
```
- **Description :** Consulte la position actuelle d'une demande dans la file d'attente
- **Entrée :** L'identifiant de l'offre et le nom de l'association
- **Sortie :** Le rang actuel

<br><br>

```java
void cancelRequest(String offerId, String associationName)
```
- **Description :** Annule une demande pour une offre et met à jour les rangs des demandes restantes
- **Entrée :** L'identifiant de l'offre et le nom de l'association
- **Sortie :** Aucune

<br><br>

#### 4. Validation et Transfert

```java
List<RequestDTO> listRequestsForOffer(String offerId)
```
- **Description :** Permet au contact de l'association ayant déposé une offre de voir toutes les demandes pour cette offre, ordonnées par rang
- **Entrée :** L'identifiant de l'offre
- **Sortie :** La liste des demandes associées

<br><br>

```java
void validateTransfer(String offerId, String associationName)
```
- **Description :** Valide le transfert du matériel à une association. L'offre et la demande sont archivées
- **Entrée :** L'identifiant de l'offre et le nom de l'association bénéficiaire (qui doit avoir fait une demande)
- **Sortie :** Aucune

<br><br>

#### 5. Statistiques

```java
int getNbPostedOffers(String associationName)
```
- **Description :** Compte le nombre total d'offres déposées par une association (disponibles et archivées)
- **Entrée :** Le nom de l'association
- **Sortie :** Le nombre d'offres

<br><br>

```java
int getNbWonOffers(String associationName)
```
- **Description :** Compte le nombre total d'offres gagnées (transfert validé) par une association
- **Entrée :** Le nom de l'association
- **Sortie :** Le nombre d'offres remportées

## Phase 2

    Sur la base du travail réalisé en phase 1 :

    Implantez les entities
    Implantez une ou plusieurs facades (une globale ou une par grand rôle)
    Implantez un ou plusieurs contrôleurs (un par façade), et dans chaque contrôleur faites une unique méthode qui teste toutes les méthodes de la façade associée. Les résultats sont présentés sous forme textuelle dans une page web.
    A minima devra être testé le fonctionnement nominal (c'est à dire standard)  de chaque méthode de la façade.
    Vous pourrez également vérifier que les méthodes réagissent bien en cas d'erreur (sont bulletproof)

    Vous pourrez vous appuyer sur le projet maven fourni (comme il n'y a qu'une application, il ne contient pas de modules).

    Vous ferez la remise pour le 8 janvier 18h, sous forme d'un zip contenant votre projet. Vous aurez pris la peine d'en retirer le répertoire "target".

    Les méthodes de la façade devront être commentées.