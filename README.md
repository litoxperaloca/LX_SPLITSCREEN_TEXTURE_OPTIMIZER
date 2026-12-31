# LX Split-Screen Texture Optimizer [B42]

`Project Zomboid B42.23+` · `v0.1.0` · `CC0`

![LX Split-Screen Texture Optimizer](42/poster.png)

[English](#english) · [Español](#español)

## English

Fewer stutters while textures load, and less video memory, made for two players on one PC. People, clothes, objects and vehicles use textures of at most 256 px.

- The game shrinks textures on its main thread, up to 16 in one frame, and both halves of the screen freeze. This does it on the threads that read the files. With 400 textures requested at once, the main thread went from about 3.3 s of CPU to almost none.
- The game darkens see-through parts when it shrinks a texture. This keeps their color.
- It follows the marks the game itself puts on each texture, so it works with any mod. If a game update changes something it needs, the game shrinks the textures as usual.
- One option, usable with a controller: **Options → Mods → LX Texture Optimizer → Limit textures to 256 px**. Restart to apply.

It does not raise FPS in a fight with many zombies. It needs [ZombieBuddy](https://steamcommunity.com/sharedfiles/filedetails/?id=3619862853), which asks for permission the first time. Based on the idea of [Texture Optimizer 256](https://steamcommunity.com/sharedfiles/filedetails/?id=3864246296) by FearZel; it uses none of its code, and only one of the two should be enabled. Tested outside the game only, so far.

## Español

Menos memoria de video y menos tirones al cargar texturas, pensado para dos jugadores en la misma PC. Personas, ropa, objetos y vehículos usan texturas de 256 px como máximo. Necesita [ZombieBuddy](https://steamcommunity.com/sharedfiles/filedetails/?id=3619862853), que pide permiso la primera vez que se abre el juego.

Parte de la idea de [Texture Optimizer 256](https://steamcommunity.com/sharedfiles/filedetails/?id=3864246296), de FearZel. No usa nada de su código ni lo necesita: conviene dejar activo solo uno de los dos. Si están los dos, funcionan, pero el original sigue limitando a 256 aunque se apague la opción de este.

## Qué cambia

| | Juego en 256 px, o el original | Este mod |
|---|---|---|
| Dónde se achica | En el hilo principal, hasta 16 texturas en un cuadro: se congelan las dos mitades | En los hilos que leen los archivos |
| Color de lo semitransparente | Más oscuro que en la textura sin achicar | Igual que en la textura sin achicar |
| Qué texturas | El original suma una lista fija de 13.803 nombres | Las que el propio juego marca como modelo o vehículo, de cualquier mod |
| Si el juego se actualiza | El original se apaga | Sigue; si algo no encaja, las achica el juego como siempre |

La interfaz, el mapa y los periódicos no se tocan. Las dos vistas comparten las mismas texturas: jugar de a dos no las duplica.

## La opción

**Opciones → Mods → LX Texture Optimizer → Limitar las texturas a 256 px.** Se maneja con mando. Apagada, valen los tamaños elegidos en el juego y se siguen achicando sin trabar. Se aplica al reiniciar.

## Cómo está hecho

- `Patches.java`: tres enganches de ZombieBuddy. Ninguno corre por cuadro, solo al cargar una textura.
- `Loading.java`: el límite, qué texturas lo llevan y el aviso en `console.txt` (`[LX_TEXTURE_OPTIMIZER]`).
- `Smaller.java`: achica con las mismas cuentas que el juego, sin armar los tamaños que no se usan.
- `LXTO_Options.lua`: la opción. `Translate/*/UI.json` sale de `textos.json`.

## Probar

Desde `_claude_work`:

    bash scripts/build_javamod.sh LX_SPLITSCREEN_TEXTURE_OPTIMIZER
    bash scripts/test_texture_optimizer.sh "tope -" "sintope -" "tope original"

Usa el cargador real del juego y compara 400 texturas de la instalación, píxel por píxel, con lo que haría el juego.

## Límites

- Probado solo fuera del juego y sin placa de video. Falta verlo en partida: cómo quedan las prendas semitransparentes y cuánto bajan los tirones.
- Una textura muy grande también baja a 256: los helicópteros de 4096x2048 quedan en 256x128, igual que con el juego en 256.
- Las texturas que ya están en la placa no cambian de tamaño hasta reiniciar.
