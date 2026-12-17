# TP3 : application de jeux (Factory et états)

Pong et Space Invaders réunis dans une seule application : on choisit le jeu dans la liste,
puis on clique sur **Play**. Le même bouton met la partie en **Pause**.

| Classe | Rôle |
|--------|------|
| `Game` | classe mère des jeux : commandes communes (vides par défaut) et états Play/Pause/Win/Lost |
| `Pong`, `SpaceInvaders` extends `Game` | les deux jeux ; chacun redéfinit ce qui le concerne |
| `GameFactory` | **pattern Factory** : seule classe qui crée les jeux concrets |
| `TypeGame` | énumération des jeux |
| `Controller` | ne connaît que `Game` et `GameFactory` (couplage faible) |
| `View` | liste déroulante, bouton, message « PAUSE / GAGNÉ ! / PERDU ! », entités |

Conditions de fin de partie :
- **Pong** : gagné après 5 rebonds sur la raquette, perdu si la balle passe sous la raquette ;
- **Space Invaders** : gagné quand tous les ennemis sont détruits, perdu si les ennemis
  atteignent le joueur ou si le joueur est touché.

```bash
cd src && javac -encoding UTF-8 *.java && java Main
```
