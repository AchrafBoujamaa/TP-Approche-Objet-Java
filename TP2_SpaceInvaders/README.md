# TP2 : le jeu Space Invaders

Réutilise l'architecture du TP1 (MVC, Observer, vue indépendante) et ajoute
l'**héritage** et la **programmation concurrente**.

| Classe | Rôle |
|--------|------|
| `SpaceInvaders` | modèle du jeu : joueur, ennemis, missiles, collisions ; thread des tirs ennemis |
| `Sprite` extends `Entity` | vaisseau du joueur, limité à la zone de jeu |
| `Bullet` extends `Entity`, `Runnable` | missile, déplacé par son propre thread ; `speed < 0` joueur, `speed > 0` ennemi |
| `Enemies` implements `Runnable` | bloc d'ennemis synchronisé (descend, change de sens et accélère à chaque bord) |
| `View` | vue du TP1, mise à jour sur le thread Swing (`invokeLater`) |
| `Controller` | flèches, espace (tir), Timer des collisions |

Threads en jeu : le thread Swing, le thread du bloc d'ennemis, le thread des tirs ennemis et
un thread par missile. D'où `CopyOnWriteArrayList`, `volatile` et `SwingUtilities.invokeLater`.

```bash
cd src && javac -encoding UTF-8 *.java && java Main
```
