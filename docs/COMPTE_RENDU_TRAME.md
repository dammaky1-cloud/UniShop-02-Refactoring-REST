# UniShop — Évaluation 2 : refactoring et API REST

## 1. Objectif
Faire évoluer le code de l'évaluation 1 sans changer son périmètre métier. Améliorer la modularité et exposer les services via HTTP/JSON.

## 2. Analyse et choix architecturaux
Reprendre les constats, le tableau avant/après et le diagramme de ANALYSE_REFACTORING.md. Expliquer la conservation de Java 17, Servlets/JSP, JDBC, MySQL et Tomcat 11 ainsi que le choix de Jackson pour JSON.

## 3. Réalisation
Présenter ProduitService, CommandeService, CalculateurPrix, TransactionManager et les DAO. Illustrer le partage des services entre JSP et REST. Expliquer la transaction de commande et la gestion des erreurs.

## 4. Déploiement
Documenter le port Tomcat 8085, le contexte /UniShop-REST et le schéma séparé unishop_refactoring_db sur le port MySQL 3300. Insérer les captures réelles de la création de base, du BUILD SUCCESS et du gestionnaire Tomcat.

## 5. Tests
Joindre resultats-tests-locaux.txt (9 tests avec doubles de test). Après exécution sur le poste, joindre le résultat Maven/JUnit, les requêtes REST GET/POST avec les codes HTTP, un refus de stock, les requêtes SQL avant/après et les preuves de non-régression JSP. Ne déclarer réussis que les tests réellement exécutés.

## 6. Difficultés et solutions
Distinguer les problèmes réellement rencontrés lors de cette évaluation des difficultés héritées de l'évaluation 1. Documenter toute erreur de compilation, déploiement ou connexion et son correctif.

## 7. Livrable et conclusion
Ajouter le véritable lien GitHub après publication, résumer les résultats observés, puis expliquer que les services REST seront consommés par le processus BPMN de l'évaluation 3.
