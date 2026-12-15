# Évaluation 2 — Analyse avant / après

## Point de départ
Le projet UniShop de l'évaluation 1 (archive UniShop_Servlets_JSP_MySQL) est une application WAR Java 17, JSP, Servlets, JDBC et MySQL. L'exercice ShopSmart (TP3) illustre la séparation du calcul, de la persistance et de la coordination. Ses paiements, remises, factures et notifications ne sont pas repris : ils ne font pas partie du métier UniShop d'origine.

| Limite initiale | Refactoring réalisé | Fichiers concernés |
|---|---|---|
| Servlets dépendantes des DAO | Couche service commune aux deux interfaces | web/*, service/ProduitService, service/CommandeService |
| Validation du client dans la servlet | Validation centralisée de la demande | DemandeCommande, CommandeService.valider |
| Calcul, écritures et transaction regroupés dans CommandeDAO.enregistrer | Extraction du calcul, de la persistance client, de la gestion de transaction et de la coordination | CalculateurPrix, ClientDAO, CommandeDAO, ProduitDAO, TransactionManager |
| Erreurs métier exprimées par des SQLException | Exception métier typée et traduction HTTP | ErreurMetier, WebSupport, ApiServlet |
| Seules des pages HTML exposées | Adaptateur REST JSON utilisant les mêmes services | api/* |

## Architecture
```mermaid
flowchart TD
    B[Navigateur JSP] --> W[Servlets Web]
    C[Client REST / Postman] --> A[Servlets REST JSON]
    W --> S[ProduitService / CommandeService]
    A --> S
    S --> P[CalculateurPrix]
    S --> T[TransactionManager]
    S --> D[ProduitDAO / ClientDAO / CommandeDAO]
    T --> DB[(MySQL unishop_refactoring_db)]
    D --> DB
```
Architecture en couches, déployée comme un seul WAR. Ce n'est pas encore une architecture microservices ni une orchestration BPMN (évaluations suivantes).

## Transaction de commande
1. Validation du nom, email, identifiant et quantité avant l'ouverture de transaction.
2. Verrouillage de la ligne produit par SELECT ... FOR UPDATE.
3. Vérification du stock et calcul exact BigDecimal (prix x quantité).
4. Insertion du client, de la commande EN_ATTENTE et de sa ligne.
5. Décrémentation conditionnelle du stock, sur la même connexion.
6. Commit si tout réussit, rollback en cas d'erreur métier ou SQL.

Principes : responsabilité unique, extraction de classe/méthode, réutilisation des règles, injection par constructeur pour les services. Conservation du modèle mono-produit et du comportement d'origine (une nouvelle ligne Client par commande).

## Contrat HTTP
Voir README et collection Postman. 400 = validation, 404 = ressource absente, 409 = stock insuffisant, 415 = type de contenu non accepté, 500 = erreur JDBC journalisée sans divulgation du détail. Le projet est destiné à une démonstration locale : pas d'authentification ni de paiement réel.

## Validation et limites
`resultats-tests-locaux.txt` contient les résultats réellement obtenus via javac --release 17 et le lanceur VerificationMetier avec des DAO et une connexion simulés. La compilation complète Maven, les appels HTTP sur Tomcat et les écritures MySQL restent à exécuter sur le poste Windows. `tests/test_api.py` vérifie les réponses, le total, la relecture de la commande et l'évolution du stock. Les JSP doivent aussi être testées pour la non-régression. Aucun résultat de déploiement du projet 2 n'est affirmé à ce stade.
