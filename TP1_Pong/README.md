# TP1 : le jeu Pong

Version finale du TP1 : architecture **Modèle-Vue-Contrôleur** et **pattern Observer**.

| Classe | Rôle |
|--------|------|
| `Pong` | modèle : balle, raquette, rebonds |
| `Entity` | élément affichable, **observable** : notifie la vue à chaque déplacement |
| `Observable` / `Observer` | pattern Observer |
| `View` | fenêtre Swing ; affiche les entités grâce à une `Hashtable<Entity, JLabel>` ; ne connaît pas `Pong` |
| `Controller` | clavier (flèches) et Timer (10 ms) ; agit sur le modèle |
| `Main` | crée le modèle, la vue et le contrôleur |

Étapes du TP :
1. séparation de la vue en vue + contrôleur (MVC) ;
2. pattern Observer : le modèle notifie la vue au lieu que le contrôleur appelle `update()` ;
3. entités observables : la vue ne dépend plus du modèle.

```bash
cd src && javac -encoding UTF-8 *.java && java Main
```
