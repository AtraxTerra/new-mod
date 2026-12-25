# Onde de Choc

Addon **non officiel** pour [NTM NEXT](https://modrinth.com/mod/ntm-next) (Minecraft 26.2, NeoForge 26.2.0.93 ou plus récent).
Il remplace l'image de ses explosions, des grenades aux bombes nucléaires, par des explosions réalistes.

Le feu, la suie et la poussière viennent d'une vraie simulation de gaz, calculée d'avance puis filmée. En jeu, chaque film est
éclairé par le soleil du moment, posé sur le relief et mêlé à la couleur du sol.

L'addon se met chez le joueur seulement. Les dégâts, les cratères, la radiation et les sons restent ceux de NTM. S'il a un
défaut, ne le signalez pas à l'équipe de NTM : elle n'y est pour rien.

## Réglages

Menu Mods → Onde de Choc → Configuration, ou `config/ondedechoc-client.toml`.

- `explosions`, `nucleaire`, `energie`, `jeu` : les explosions à refaire. `jeu`, ce sont la TNT et les creepers.
- `lumiere` : la lueur du feu sur le sol.
- `leger` : des films deux fois moins nets, qui prennent @LEGER@ Mo de mémoire vidéo au lieu de @PLEIN@.
- `eclair` : la force de l'éclair blanc, en %. Mettre 0 en cas de sensibilité aux lumières vives.
- `secousse`, `fumee` : la force des secousses et la durée de la fumée, en %.

## Voir un effet sans rien casser

`/ondedechoc <effet> [taille]`, là où l'on regarde : `grenade`, `charge`, `obus`, `missile`, `ogive`, `nucleaire`, `balefire`,
`digamma`, `froid`, `antimatiere`, `eclat`, `schrabidium`, `solinium`, `arcenciel`, `iem`. `/ondedechoc arret` efface tout.

## Compatibilité

Essayé avec NTM NEXT 1.0.5, Leafia 1.0.1, NTM Space 1.0.2, Distant Horizons 3.3.3, Sodium 0.9.2 et ImmediatelyFast 1.16.5, sur
les moteurs OpenGL et Vulkan du jeu. Pas essayé avec les packs de shaders d'Iris, ni sur une vraie carte graphique : le banc
d'essai n'en a pas.

Si la carte graphique refuse les shaders de l'addon, NTM reprend ses propres effets et le journal le dit.

## Compiler

Avec le JDK 25 : `./gradlew build`. Le jar est dans `build/libs/`.

Les films sont déjà dans le dépôt. Pour les refaire ou en changer les réglages : `tools/simulation/`.
