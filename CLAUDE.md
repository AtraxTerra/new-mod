# Conversion de mods : méthode de travail

1. Toute conversion se fait **d'abord dans ce dépôt** (`AtraxTerra/new-mod`) : code, compilation, tests, essais en jeu.
2. Une fois le portage compilé et testé, l'envoyer dans `AtraxTerra/DoHy-mod-`, sur deux branches par mod :
   - `<mod>` : les sources, avec leur historique ;
   - `<mod>-jar-out` : les jars compilés, la licence et un court README (commit source, version de NeoForge requise).
3. Ne pas toucher à `main` de `DoHy-mod-` (le mod Berskar/`dohy`) et ne pas y fusionner ces branches, sauf demande explicite.

Exemple : MineColonies, branches `minecolonies` et `minecolonies-jar-out`.
