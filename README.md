# Lexendria

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white) ![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat&logo=sqlite&logoColor=white) ![Markdown](https://img.shields.io/badge/Markdown-000000?style=flat&logo=markdown&logoColor=white)    

## Auteurs

- Groupe D112
- g62727 Jashan Singh
- g62227 Oussama L'garah

## Description du Projet



Lexandria est une application Java permettant aux utilisateurs de gérer leur bibliothèque personnelle de manière intuitive et efficace. Grâce à un système de scan, ils peuvent ajouter rapidement des livres à leur collection ou les enregistrer manuellement. Chaque ouvrage peut être classé selon son statut de lecture, qu'il soit en cours, terminé, abandonné ou à lire plus tard, offrant ainsi un suivi précis de la progression de lecture. L’application permet également aux utilisateurs de laisser des commentaires et d’attribuer des notes aux livres selon plusieurs critères, tels que l'originalité ou des aspects spécifiques au genre : romance, fantasy,fun, originalité, pédagogie,...

Pour enrichir l’expérience, Lexandria propose un système de recommandation. Un outil de filtrage avancé permet également d’explorer sa bibliothèque selon divers critères, comme l’auteur, le statut ou encore si le livre a été ajouté aux favoris. 

De plus, l’application offre un accès à des statistiques de lecture détaillées, permettant aux lecteurs de suivre leur évolution, notamment le nombre de livres en cours, terminés,abandonnés,...

 Enfin, Lexandria intègre une fonctionnalité permettant de vérifier la disponibilité d’un livre dans des enseignes majeures comme Fnac, Amazon et Club, facilitant ainsi l’achat ou l’emprunt de nouveaux ouvrages.

## Diagramme de Classe

Le diagramme de classe ci-dessous illustre la structure du modèle de l'application. 

![Diagramme de classe](./images/LexandriaUML.png)

## Choix de l'Architecture

L'architecture retenue pour ce projet est _model-view-presenter_.


A. MVC

- Le Controller est fortement dépendant de la View et du Model et est responsable de leur liaison via addObserver.

- La View dépend faiblement du Model grâce au pattern Observer.

B. MVP

- La View ne dépend pas du Model.

- Le Presenter dépend de la View et du Model.

- Suppression de la liaison directe entre le Model et la View, car le Presenter gère leurs interactions.

- La View est passive : elle ne donne plus aucun ordre et ne contient plus de logique. Elle ne nécessite donc plus de tests unitaires (le Model reste à tester comme en MVC, et le Presenter se teste comme le Controller via Mockito p.e).

C. MVVM
- MVVM a été délaissé, car il est bien plus adapté aux applications mobiles.

## Plan de Tests Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :


- T1 
   - Scénario : importation d'une photo.
   - Étape(s)
      1. Cliquer sur le bouton "Importer un livre".
      2. Sélectionner le fichier image.
   - Données d'entrée : 
      - Une photo (png,jpeg,jpg)
   - Résultat attendu : 
      - Titre et auteur correctement extraits
      - Confirmation de l'importation du livre
      - Affichage du livre dans la bibliothèque personnelle.
      - Les données correspondant au livre scanner  sont ajoutées à la base de données.


- T2 
   - Scénario : Scanner un isbn valide
   - Étape(s) :
      1. Importation de l'image
      2. Lancer le scanning avec tesseract
   - Données d'entrée : 
      -  une photo (png,jpg,jpeg)
   - Résultat attendu :
        - L'ISBN est correctement détecté


- T3 
   - Scénario : Scanner une couverture d'un livre avec titre et auteur
   - Étape(s) :
      1. Importation de l'image
      2. Lancer le scanning avec tesseract
   - Données d'entrée : 
      -  une photo (png,jpg,jpeg)
   - Résultat attendu :
        - Le titre et l'auteur sont correctement détectés

- T4
   - Scénario : importation d'une photo  illisible.
   - Étape(s) :
      1. Cliquer sur le bouton "Importer un livre".
      2. Sélectionner le fichier image.
   - Données d'entrée : 
            - Une image (png,jpeg,jpg)

   - Résultat attendu : 
      - Message d'erreur et prompt invitant l'utilisateur à réessayer

- T5
   - Scénario :  Rechercher un livre par titre
   - Étape(s) :
      1. Entrer le titre du/des livre(s) recherchés.
      2. Valider celui-ci en cliquant sur le bouton "Rechercher".
   - Données d'entrée : 
      - Harry Potter
   - Résultat attendu :
      - Le(s) livre(s) correspondant(s) au filtre sont/est affiché(s).

- T6
   - Scénario :  Rechercher un livre par auteur
   - Étape(s) :
      1. Entrer l'auteur du/des livre(s) recherché(s).
      2. Valider celui-ci en cliquant sur le bouton "Rechercher".
   - Données d'entrée : 
      - Victor Hugo
   - Résultat attendu :
      - Le(s) livre(s) correspondant(s) au filtre sont/est affiché(s).
      

- T7
   - Scénario : Demarrage initial de l'application
   - Étape(s) : 
      - Lancer l'application
   - Données d'entrée :
      - Aucune
   - Résultat attendu :
      - L’interface s’affiche correctement, aucun livre n'est affiché, tout est vierge et aucune erreur ne se produit.

- T8 

   - Scénario : Démarrage de l'application après des ajouts de commentaires ou livres
   - Étape(s) : 
      - Lancer l'application 
   - Données d'entrée :
      -  Aucune
   - Résultats attendu :
      - Les livres en base de données sont affichés au démarrage.

- T9

   - Scénario :  Supprimer un livre personnel
   - Étape(s):
      1. Cliquer sur le bouton delete du livre à supprimer
      2. Confirmer la suppression
   - Données d'entrée :
      - Aucun
   - Résultat attendu :
      - Livre disaru de la liste des livres personnels
      - suppression du livre de la base de données

- T10 
   - Scénario : Changer l'état d'un livre
   - Étape(s):
         1. Passer un livre d'un état à un autre par exemple (toRead à finsihed) en selectionnant le bon paramètre.
   - Données d'entrée : 
      - Aucun
   - Résultat attendu : 
      - Livre n'apparait plus dans la liste des livres toRead (à lire)
      - Livre apparait dans la liste des livres finished. 

- T11  
   - Scénario :  Ajouter un commentaire pour un livre
   - Étape(s) :
      1. Sélectionner un livre.
      2. Saisir le commentaire
      3. Valider
   - Données d'entrée :
       - "Bonne surprise je recommande".
   - Résultat attendu : 
      - Le commentaire est ajouté à l’espace dédié du livre. 
      
- T12
   - Scénario : 
   Un message informe qu'aucun livre n’a été trouvée dans la base de données car aucune correspondance avec le livre scanné/importé (Contexte : le titre et l’auteur ont bien été extraits, mais aucun livre correspondant n'a été trouvé) 
   - Étape(s) : 
      1. Cliquer sur le bouton "ajouter manuellement"
      2. Saisir le livre manuellement
         * Titre du livre
         * Nom de l'auteur
         * ISBN
      3. Valider en cliquant sur le bouton "Ajouter livre"

   - Données d'entrée :
      1. Auteur
      2. Titre
      3. ISBN
   - Résultat attendu : 
      - Le livre est ajouté à la bibliothèque personnelle de l'utilisateur
      - Le livre est ajouté à la base de données

- T13

   - Scénario :  Afficher les détails d'un livre
   - Étape(s) :
       -  Cliquer sur le livre souhaité dans la bibliothèque 
   - Données d'entrée : 
      - Aucune
   - Résultat attendu :
      - Les informations détaillées du livre s’affichent correctement.


- T14

   - Scénario : Marquer un livre comme "Lecture en cours"
   - Étape(s) :
      1. Cliquer sur lecture en cours pour le livre souhaité
      2. Valider le choix en cliquant sur le bouton "Confirmer"
   - Données d'entrée :
      - Aucune
   - Résultat attendu :
      - Le livre apparaît dans la bonne section

- T15

   - Scénario : Marquer un livre comme "Lecture terminée"
   - Étape(s) :
      1. Cliquer sur "lecture terminée" pour le livre souhaité
      2. Valider le choix en cliquant sur le bouton "Confirmer"
   - Données d'entrée :
      - Aucune
   - Résultat attendu :
      - Le livre apparait dans la bonne section/historique avec la date de début et de fin

- T16
    - Scénario : Ajouter un livre aux favoris
   - Étape(s) :
      1. Cliquer sur "favori" sur le livre souhaité

   - Données d'entrée :
      - Aucune
   - Résultat attendu :
      - Le livre apparait dans la bonne section

- T17
   - Scénario : Afficher l'historique des lectures
   - Étape(s) : 
      1. Cliquez sur "historique des lectures".
   - Données d'entrée
      - Aucune
   - Résultat attendu : 
      - Les livres "lecture terminée" s'affichent avec leur bonne date de début et fin de lecture.
   
- T18 
   - Scénario : Récuperer un livre dont l'ISBN est incorrect
   - Étape(s) : 
      1. Cliquer sur le bouton "ajouter manuellement"
      2. Saisir le livre manuellement
         * Titre du livre
         * Nom de l'auteur
         * ISBN
      3. Valider en cliquant sur le bouton "Ajouter livre"

   - Données d'entrée :
      1. Auteur
      2. Titre
      3. ISBN
   - Résultat attendu : 
      - Le livre est ajouté à la bibliothèque personnelle de l'utilisateur
      - Le livre est ajouté à la base de données


- T19
   - Scénario : Modifier un commentaire existant
   - Étape(s) : 
      1. Cliquer sur "Modifier"
      2. Modifier le commentaire.
      3. Cliquer sur valider.
   - Données d'entrée :
      - "Bonne surprise je recommande 10/10 !".
   - Résultat attendu : 
      - Commentaire modifié
      - Commentaire dans la base de données modifié

- T20
   - Scénario : Supprimer un commentaire  existant
   - Étape(s) : 
      1. Cliquer sur "Supprimer".
      2. Supprimer le commentaire.
      3. Cliquer sur valider.
   - Données d'entrée :
      - Aucune
   - Résultat attendu : 
      - Commentaire supprimé et donc plus visible.
      - Commentaire dans base de données supprimé.
- T21
   - Scénario : Noter un livre
   - Étape(s) :
      1. Sélectionner un livre dans la bibliothèque
      2. Cliquer sur "Noter ce livre".
      3. Attribuer une note pour différents critères, tels que : 
         - Romance
         - Suspense
         - Originaltié
      4. Valider son choix en cliquant sur le bouton "Valider"
   - Données d'entrée : 
      - Notes pour les différents critères
   - Résultat attendu : 
      - Message De confirmation
      - Le livre obtient une note visible par tous
- T22 
   - Scénario : Vérifier la disponibilité du livre en magasin (livre disponible)
   - Étape(s) : 
      1. cliquez sur le livre
      2. Cliquer sur le logo du magasin où le livre est disponible
   - Données d'entrée :
      - Aucune
   - Résultat attendu : 
      - Redirection vers la page internet du livre en question 



## Calendrier Hebdomadaire des Tâches

### Semaine 1 - 6H

| Qui       | Description  
|--         | --
|Tous       | Analyse du projet.
|Oussama    | Initialisation de Git
|Jashan     | Installation et configuration de l'environnement de développement (JDK, IDE, dépendances).

### Semaine 2 - 6H

| Qui       | Description  
|--         | --
|Tous       | Reflexion sur la partie base de données du projet et Classes java
|Oussama    | Création du diagramme UML 
|Jashan     | Création des premiers croquis FXML de l’interface utilisateur.


### Semaine 3 - 12H
| Qui       | Description  
|--         | --
|Tous       | Démarrage du projet Java : codage du squelette de l'application (model).
|Oussama    | Mise en place de la connexion à la base de données.
|Jashan     | Création des scripts SQL pour la structure de la base de données (tables, relations, contraintes).
|Oussama    | Implémentation connexion API et des classes webSearcher
|Jashan     | Implémentation de la classe scanner

### Semaine 4 - 6H

| Qui       | Description  
|--         | --
|Tous       | implémentation des différentes view en FXML et presenter
|Oussama    | Amélioration du style de l'interface graphique
|Jashan     | Gestion de la génération des fichiers csv sur les statistiques utilisateurs


### Semaine 5 - 6H
| Qui       | Description  
|--         | --
|Tous       | Tests, débogage et finalisation de l'application
|Oussama    | finalisation et amélioration de la fluidité de l'interface utilisateur
|Jashan     | Optimisation du code 

## Maquettes 

Voici les deux interfaces principales de notre application :

![Main page](./images/main.png)

![detail page](./images/detailPage.png)

Un fichier book fxml représentant la première image a été déposée dans le dossier "images".

Remarque : Les données des livres sont affichées dynamiquement via du code java et sont donc absentes du fichier "book.fxml"

## Installation et utilisation

Pour utiliser l'application, suivez les étape suivantes : 

1. Clonez ce repository :
   ```bash
   git clone ...
   ```

2. Démarrez le projet en exécutant la commande 
   ```bash
   mvn ...
   ```


## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constatés les problèmes suivants : 

- ...

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginés au départ et l'implémentation réalisée : 

- ...


