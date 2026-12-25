# Onde de Choc

Addon **non officiel** pour [NTM NEXT](https://modrinth.com/mod/ntm-next) (Minecraft 26.2, NeoForge 26.2.0.93 ou plus récent).
Il redessine ses explosions en pixels, des grenades aux bombes nucléaires.

Il se met chez le joueur seulement. Les dégâts, les cratères, la radiation et les sons restent ceux de NTM. Si l'addon a un
défaut, ne le signalez pas à l'équipe de NTM : elle n'y est pour rien.

## Réglages

Menu Mods → Onde de Choc → Configuration, ou `config/ondedechoc-client.toml`.

- `explosions`, `nucleaire`, `energie`, `jeu` : les explosions à redessiner. `jeu`, ce sont la TNT et les creepers.
- `lumiere` : la lueur du feu sur le sol.
- `eclair` : la force de l'éclair blanc, en %. Mettre 0 en cas de sensibilité aux lumières vives.
- `secousse`, `fumee` : la force des secousses et la durée de la fumée, en %.

## Voir un effet sans rien casser

`/ondedechoc <effet> [taille]`, là où l'on regarde : `grenade`, `charge`, `obus`, `missile`, `ogive`, `nucleaire`, `balefire`,
`digamma`, `froid`, `antimatiere`, `eclat`, `schrabidium`, `solinium`, `arcenciel`, `iem`. `/ondedechoc arret` efface tout.

## Changer les dessins

Tout tient dans deux images, `assets/ondedechoc/textures/effect/puffs.png` (les bouffées) et `palette.png` (les couleurs : une
ligne par feu, huit tons du plus sombre au plus clair). Un pack de ressources peut les remplacer ; F3+T les recharge en jeu.
`tools/dessins.py` refait les deux d'origine.

## Compatibilité

Essayé avec NTM NEXT 1.0.5, Leafia 1.0.1, NTM Space 1.0.2, Distant Horizons 3.3.3, Sodium 0.9.2 et ImmediatelyFast 1.16.5, sur
les moteurs OpenGL et Vulkan du jeu. Pas essayé avec les packs de shaders d'Iris, ni sur une vraie carte graphique : le banc
d'essai n'en a pas.

Si la carte graphique refuse les shaders de l'addon, NTM reprend ses propres effets et le journal le dit.

## Compiler

Avec le JDK 25 : `./gradlew build`. Le jar est dans `build/libs/`.
