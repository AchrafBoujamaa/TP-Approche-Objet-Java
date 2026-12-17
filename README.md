# L'approche objet : travaux pratiques Java (Pong et Space Invaders)

**Auteur :** Achraf Boujamaa
**Formation :** Master 2 Ingénierie des Systèmes Embarqués, Université de Bordeaux
**Module :** L'approche objet

Ce dépôt contient le code source commenté des trois TP et le compte rendu.
On y construit progressivement deux jeux en Java/Swing, en appliquant les principes de la
conception objet : MVC, patterns Observer et Factory, héritage, polymorphisme et threads.

## Contenu

```
├── TP1_Pong/            Pong : architecture MVC et pattern Observer
├── TP2_SpaceInvaders/   Space Invaders : héritage, threads, collisions
├── TP3_Jeux/            Les deux jeux dans une application : Factory et états du jeu
└── rapport/
    ├── Compte_rendu_TP_Approche_Objet.pdf   compte rendu complet (diagrammes UML, captures)
    └── latex/                               sources LaTeX du compte rendu
```

Chaque TP est autonome : son dossier `src/` contient toutes ses classes et ses images.

## Lancer un TP

Prérequis : un JDK (version 17 ou plus récente).

```bash
cd TP3_Jeux/src          # ou TP1_Pong/src, TP2_SpaceInvaders/src
javac -encoding UTF-8 *.java
java Main
```

Les images (`.png`) doivent rester dans le même dossier que les classes compilées.

## Résumé des TP

| TP | Notions | Commandes |
|----|---------|-----------|
| [TP1 Pong](TP1_Pong/) | MVC, pattern Observer, vue indépendante du modèle | ← → : raquette |
| [TP2 Space Invaders](TP2_SpaceInvaders/) | héritage (`Sprite`, `Bullet`), `Runnable`/threads, collisions, `CopyOnWriteArrayList` | ← → : vaisseau, Espace : tir |
| [TP3 Jeux](TP3_Jeux/) | pattern Factory, polymorphisme (`Game`), états Play/Pause/Win/Lost, Swing et threads (`invokeLater`) | liste + bouton Play/Pause, ← →, Espace |

## Architecture finale (TP3)

```
Controller ──► Game ◄── Pong            (héritage)
     │           ▲
     │           └──── SpaceInvaders ──◆ Sprite, Enemies, Bullet
     └──► GameFactory  (seule classe qui crée les jeux concrets)

Entity ── extends ──► Observable ──notifie──► View (Observer)
```

- Le **modèle** (`Entity`, `Pong`, `SpaceInvaders`...) ne connaît pas la vue : ses entités
  sont observables et préviennent la vue à chaque changement.
- La **vue** (`View`) affiche n'importe quelle `Entity` sans connaître le jeu.
- Le **contrôleur** (`Controller`) reçoit le clavier, le bouton et le Timer. Il ne manipule que
  `Game` et `GameFactory`.

## Corrections apportées au sujet

Le compte rendu détaille les corrections apportées au code fourni : `GameFactory` qui ne
compilait pas, comparaison de chaînes avec `==`, itérateur des collisions épuisé après le
premier missile, accès concurrents aux listes et à Swing, etc. Elles sont aussi signalées
en commentaire dans le code.
