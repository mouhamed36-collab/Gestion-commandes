# API REST de gestion de commandes

API REST pédagogique développée en Java natif pour gérer les clients, les produits, les commandes et leurs détails. Le serveur repose sur `com.sun.net.httpserver.HttpServer`, les accès aux données sur JDBC et les échanges JSON sur Jackson.

## Technologies

- Java 21 minimum.
- Maven.
- SQLite avec le pilote JDBC Xerial (`sqlite-jdbc`).
- JDBC.
- Jackson Databind et Jackson Java Time.
- Serveur HTTP natif `HttpServer`.
- Postman pour l’essai des routes.

## Architecture

Le code est organisé en couches :

- `model` : objets métier sérialisés en JSON.
- `dao` : requêtes SQL paramétrées, mapping des résultats et accès JDBC.
- `service` : validation, règles métier et transactions.
- `controller` : traitement des requêtes HTTP et construction des réponses.
- `router` : correspondance entre chemin/méthode HTTP et contrôleur.
- `config` : connexion DB et utilitaire transactionnel.
- `util` : réponses JSON, erreurs API et sérialisation.

Structure principale :

```text
gestion_commandes/
├── database/schema.sql
├── postman/gestion-commandes.postman_collection.json
├── src/main/java/com/gestion/
│   ├── Main.java
│   ├── config/
│   ├── controller/
│   ├── dao/
│   ├── model/
│   ├── router/
│   ├── service/
│   └── util/
└── src/test/java/com/gestion/service/ValidationTest.java
```

## Modèle de données

- `Client` : identifiant, prénom, nom, email unique.
- `Product` : identifiant, nom et prix `REAL`.
- `Order` (table `orders`) : date, quantité totale, prix total et client.
- `OrderDetails` (table `order_details`) : prix historique, quantité, commande et produit.

Un client possède plusieurs commandes. Une commande appartient à un client et possède plusieurs détails. Un produit peut apparaître dans plusieurs détails. Les clés étrangères empêchent la suppression d’un client ayant des commandes ou d’un produit encore utilisé ; supprimer une commande supprime ses détails associés.

À la création d’une commande, le service vérifie le client et chaque produit, copie le prix courant du produit dans le détail, et crée commande/détails dans une transaction JDBC unique. En cas d’erreur, la transaction est annulée. La quantité totale et le prix total sont recalculés depuis les détails à chaque ajout, modification ou suppression de détail. Les prix acceptés sont non négatifs et comportent au plus deux décimales ; les quantités de détails sont strictement positives.

## Configuration et lancement

Java 21 ou supérieur et Maven sont nécessaires. Aucun serveur MySQL ni autre serveur de base de données n’est nécessaire : SQLite est une base locale intégrée à l’application par JDBC.

Au lancement, l’application crée automatiquement `gestion_commandes.db` dans son répertoire de travail, puis applique `database/schema.sql` pour créer les quatre tables et leurs index. Le schéma est aussi inclus dans le JAR Maven. Les clés étrangères sont activées et vérifiées sur chaque connexion JDBC.

La configuration par défaut fonctionne sans fichier de propriétés supplémentaire. Pour définir explicitement l’URL SQLite ou modifier le port, vous pouvez définir ces variables dans PowerShell :

```powershell
$env:DB_URL = 'jdbc:sqlite:gestion_commandes.db'
$env:PORT = '8080'
```

`DB_URL` est facultative et prioritaire sur `db.url` dans `application.properties`. Le fichier `application.properties.example` documente l’URL SQLite par défaut ; vous pouvez le copier vers `src/main/resources/application.properties` pour la personnaliser. SQLite n’utilise ni nom d’utilisateur ni mot de passe.

1. Ouvrez le dossier comme projet Maven dans IntelliJ IDEA et sélectionnez un JDK 21 ou supérieur.
2. Depuis la racine du projet, compilez, testez et construisez l’archive exécutable :

```powershell
mvn clean test package
```

3. Lancez le serveur et son JAR incluant les dépendances :

```powershell
java -jar target\gestion-commandes-1.0.0.jar
```

Le serveur écoute par défaut sur `http://localhost:8080`. La variable `PORT` permet de changer le port. La base et le schéma sont prêts avant que le serveur HTTP accepte les requêtes. Le fichier SQLite est ignoré par Git.

## Endpoints

Les listes et lectures retournent `200`, les créations `201`, les mises à jour `200`, les suppressions réussies `204`. Les identifiants doivent être des entiers positifs.

| Ressource | Méthode | Route | Opération |
|---|---|---|---|
| Clients | GET | `/api/clients` | Lister |
| Clients | GET | `/api/clients/{id}` | Lire par ID |
| Clients | POST | `/api/clients` | Créer |
| Clients | PUT | `/api/clients/{id}` | Modifier |
| Clients | DELETE | `/api/clients/{id}` | Supprimer |
| Produits | GET | `/api/products` | Lister |
| Produits | GET | `/api/products/{id}` | Lire par ID |
| Produits | POST | `/api/products` | Créer |
| Produits | PUT | `/api/products/{id}` | Modifier |
| Produits | DELETE | `/api/products/{id}` | Supprimer |
| Commandes | GET | `/api/orders` | Lister |
| Commandes | GET | `/api/orders/{id}` | Lire avec ses détails |
| Commandes | POST | `/api/orders` | Créer commande et détails |
| Commandes | PUT | `/api/orders/{id}` | Modifier date et client |
| Commandes | DELETE | `/api/orders/{id}` | Supprimer avec ses détails |
| Détails | GET | `/api/order-details` | Lister |
| Détails | GET | `/api/order-details/{id}` | Lire par ID |
| Détails | POST | `/api/order-details` | Ajouter et recalculer |
| Détails | PUT | `/api/order-details/{id}` | Modifier et recalculer |
| Détails | DELETE | `/api/order-details/{id}` | Supprimer et recalculer |

Les réponses JSON hors suppression suivent la forme `success`, `message` et `data`. Les erreurs utilisent notamment `400` (requête invalide), `404` (ressource absente), `405` (méthode non autorisée), `409` (contrainte ou doublon) et `500` (erreur interne). Les erreurs internes ne renvoient pas de trace technique.

## Exemples JSON

Créer un client :

```json
{
  "firstname": "Mouhamed",
  "lastname": "Diop",
  "email": "mouhamed@example.com"
}
```

Créer un produit :

```json
{
  "name": "Clavier mécanique",
  "price": 45.90
}
```

Créer une commande avec deux produits (remplacez les identifiants par ceux de votre base) :

```json
{
  "orderDate": "2026-12-12",
  "clientId": 1,
  "details": [
    { "productId": 1, "quantity": 2 },
    { "productId": 2, "quantity": 3 }
  ]
}
```

Pour `POST /api/order-details` et `PUT /api/order-details/{id}`, envoyez `orderId`, `productId` et `quantity`. Le prix n’est pas accepté du client : il est lu depuis le produit lors de l’ajout ou de la modification afin de conserver un prix de référence. Ces exemples couvrent les corps des opérations de création et de mise à jour ; les lectures et suppressions utilisent les routes et identifiants du tableau précédent.

Exemple de corps pour ajouter ou modifier un détail :

```json
{
  "orderId": 1,
  "productId": 1,
  "quantity": 1
}
```

## Postman

Importez `postman/gestion-commandes.postman_collection.json` dans Postman. La collection contient un exemple d’appel pour chacun des 20 endpoints CRUD, les corps JSON nécessaires et le code HTTP attendu dans la description de chaque requête. Définissez `baseUrl` (par défaut `http://localhost:8080`) et remplacez les variables d’identifiants par les valeurs renvoyées par vos créations.

Ordre conseillé pour l’essai : créer un client, créer deux produits, créer une commande avec les détails, consulter la commande, ajouter/modifier/supprimer un détail, puis supprimer la commande avant les produits et le client.

## Dépannage

- Erreur d’ouverture SQLite : vérifiez que le répertoire de travail est accessible en écriture et que `DB_URL` commence par `jdbc:sqlite:`.
- Erreur de pilote : assurez-vous que Maven a téléchargé les dépendances en lançant `mvn clean package`.
- `409` à la suppression : un client ou un produit est encore référencé par une commande ou un détail.
- `400` lors d’une date : utilisez le format ISO `AAAA-MM-JJ`.
- `404` : vérifiez le chemin et l’ID ; les quatre tables sont créées automatiquement au démarrage.