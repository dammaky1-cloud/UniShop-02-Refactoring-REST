-- Contrôles en lecture seule : ne modifie aucune donnée.
USE unishop_refactoring_db;
SHOW TABLES;
SELECT id, nom, description, prix, stock FROM Produit ORDER BY id;
SELECT id, client_id, date_commande, statut, montant_total FROM Commande ORDER BY id DESC;
SELECT commande_id, produit_id, quantite, prix_unitaire FROM LigneCommande ORDER BY commande_id DESC;
-- Exécuter avant et après une commande de test.
SELECT id, nom, stock FROM Produit WHERE nom = 'Casque audio';
