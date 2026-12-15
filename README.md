# UniShop — Évaluation 2 : Refactoring et API REST

Évolution du projet 1 (Servlets / JSP / JDBC / MySQL) conformément au descriptif du DS d'architecture logicielle. Une seule application WAR, deux interfaces (HTML et JSON) et une couche métier commune. Aucun Spring Boot ni microservice ajouté à cette étape.

## 1. Prérequis et installation Windows

- Java 17+ et Maven 3.9+, Tomcat 11 (Jakarta Servlet 6.1).
- MySQL 8 via Laragon, port 3300 dans l'environnement du projet 1.
- Python 3 facultatif pour les tests HTTP automatisés, ou Postman.
- Extraire le ZIP vers `C:\UniShop-02-Refactoring-REST` (le dossier doit contenir `pom.xml`).

Dans le terminal Laragon :

```cmd
mysql -h 127.0.0.1 -P 3300 -u root -p --default-character-set=utf8mb4
```

Dans la console MySQL (adapter le chemin si nécessaire) :

```sql
SOURCE C:/UniShop-02-Refactoring-REST/database/unishop_refactoring_db.sql;
USE unishop_refactoring_db;
SHOW TABLES;
SELECT id, nom, description, prix, stock FROM Produit;
```

Le script crée un nouveau schéma, sans modifier `unishop_db`. Il ne réinitialise pas les stocks si réexécuté. Les descriptions accentuées sont insérées via des valeurs UTF-8 hexadécimales pour éviter le problème d'import observé dans le projet 1.

`src/main/resources/db.properties` est préconfiguré pour `127.0.0.1:3300/unishop_refactoring_db`, `root` et mot de passe vide (configuration de démonstration locale déjà utilisée). Si besoin, utiliser un compte dédié disposant de SELECT/INSERT/UPDATE sur le schéma et modifier les paramètres localement. Ne pas committer de mot de passe. Les variables d'environnement `UNISHOP_DB_URL`, `UNISHOP_DB_USER`, `UNISHOP_DB_PASSWORD` sur le processus Tomcat permettent de surcharger les valeurs du WAR ; elles doivent être configurées dans le contexte de lancement réel du serveur. Le compte root vide est uniquement un réglage de développement, non adapté à un serveur exposé.

## 2. Compilation et déploiement

Dans PowerShell :

```powershell
cd C:\UniShop-02-Refactoring-REST
java -version
mvn -version
mvn clean package
Get-Item .\target\UniShop-REST.war
```

Maven exécutera les 9 tests JUnit avant la génération du WAR. Résultat attendu : BUILD SUCCESS (non exécuté intégralement dans l'environnement de préparation du ZIP).

Tomcat Manager : http://localhost:8085/manager/html

Déployer `target/UniShop-REST.war` avec le gestionnaire. Ne pas retirer `/UniShop` (évaluation 1). Si `/UniShop-REST` existe déjà, sauvegarder puis remplacer uniquement ce contexte.

- Interface web : http://localhost:8085/UniShop-REST/
- Catalogue JSON : http://localhost:8085/UniShop-REST/api/produits
- Produit 4 : http://localhost:8085/UniShop-REST/api/produits/4

## 3. API REST

URL de base : `http://localhost:8085/UniShop-REST`

| Méthode | Route | Résultat normal |
|---|---|---|
| GET | /api/produits | 200, tableau des produits |
| GET | /api/produits?q=Casque | 200, tableau filtré par nom ou catégorie |
| GET | /api/produits/4 | 200, objet produit |
| POST | /api/commandes | 201, commande et en-tête Location |
| GET | /api/commandes/{id} | 200, commande enregistrée |

Exemple de création (Postman : Body > raw > JSON, Content-Type application/json) :

```json
{"nom":"Client Test","email":"test@example.org","produitId":4,"quantite":2}
```

Exemple de réponse (identifiants variables) :

```json
{"id":1,"clientId":1,"produitId":4,"quantite":2,"prixUnitaire":119.50,"montantTotal":239.00,"statut":"EN_ATTENTE"}
```

Le prix vient de MySQL, jamais du client HTTP. Une commande porte sur un produit, comme le projet 1. La réponse ne contient pas le nom ni l'adresse e-mail du client. 400 = validation/JSON invalide ; 404 = ressource absente ; 409 = stock insuffisant ; 405 = méthode non autorisée ; 415 = mauvais Content-Type ; 413 = corps trop grand ; 500 = erreur interne/JDBC. Les erreurs sont renvoyées sous la forme `{"status":409,"message":"Stock insuffisant."}` (exemple). Les détails SQL restent dans les logs. Aucun mécanisme d'authentification n'est ajouté : garder ce projet pédagogique en local.

## 4. Tests et preuves

1. `mvn test` : tests de logique métier avec DAO et connexion simulés.
2. Importer `tests/UniShop-REST.postman_collection.json` dans Postman. Exécuter dans l'ordre; la création consomme 2 unités du stock du casque.
3. Facultatif : `python tests/test_api.py` depuis la racine. Le script effectue des tests positifs et négatifs, puis crée une commande de 2 casques. Il compare le stock avant/après et relit la commande. Il faut au moins 2 casques disponibles, et aucun autre test concurrent. Ne pas exécuter sur une base de production. Utiliser le script OU la collection si une seule commande est souhaitée.
4. Exécuter les requêtes de `database/verification.sql` avant/après. Conserver les captures SQL.
5. Tester les JSP : catalogue, recherche Casque et Accessoires, recherche vide, détail, formulaire et commande. Vérifier que les commandes créées en HTML sont consultables via REST. Vérifier qu'une demande invalide ne change pas le stock.
6. Capturer les résultats effectifs Maven, Tomcat, JSON, SQL, JSP et logs. Ne pas confondre les exemples de réponse avec des résultats mesurés.

Les 9 tests autonomes réellement exécutés à la préparation sont consignés dans `docs/resultats-tests-locaux.txt`. La compilation complète Maven et le déploiement réel restent à effectuer sur votre PC.

## 5. Organisation

- `web/` : adaptateurs JSP (Servlets HTML)
- `api/` : adaptateurs REST JSON (Jackson)
- `service/` : règles métier et orchestration
- `dao/` : SQL uniquement
- `model/` : données et contrats de commande
- `util/` : JDBC et transaction
- `exception/` : erreurs métier typées
- `docs/ANALYSE_REFACTORING.md` : comparaison avant/après et justification
- `docs/COMPTE_RENDU_TRAME.md` : trame de compte rendu à compléter avec les preuves

Publier dans un nouveau dépôt `UniShop-02-Refactoring-REST` après validation locale et contrôle des secrets. Les services REST seront réutilisés en évaluation 3 (SOA/BPMN).
