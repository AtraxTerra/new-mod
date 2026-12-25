# Refaire les films

Les explosions du mod sont calculées ici, hors du jeu. Il faut Linux, `g++`, Python 3 avec NumPy et Pillow, 8 Go de mémoire et
une dizaine de Go de disque. Compter une heure sur quatre cœurs.

```
./produire.sh            # tous les films
./produire.sh feu        # un seul
```

Les films sont rangés dans `src/main/resources/assets/ondedechoc/films/`.

- `explosion.cpp` calcule le gaz : combustible qui brûle en vol, chaleur qui monte et rayonne, suie, poussière arrachée au sol,
  tourbillons. L'unité de longueur est le rayon de la boule de feu ; le temps vaut pour un rayon de 5 m, et le jeu le ralentit
  pour les plus grosses.
- `camera.cpp` filme le résultat de face. Pour chaque pixel : ce que la fumée cache, la chaleur qu'on voit, la part de terre, le
  mouvement, et la fumée éclairée tour à tour de six côtés. Le jeu dose ces six lumières selon le soleil.
- `planches.py` range ces images en planches JPEG, avec leurs instants et leur cadrage dans `film.json`.
- `produire.sh` contient les réglages de chaque film.
