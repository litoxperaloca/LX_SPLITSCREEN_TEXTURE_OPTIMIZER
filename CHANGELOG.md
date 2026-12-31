# Cambios

## v0.1.0

Primera versión, para el juego 42.23. Probada solo fuera del juego.

- Personas, ropa, objetos y vehículos usan texturas de 256 px como máximo. Se puede apagar desde las opciones, con mando.
- Las texturas se achican en los hilos de carga. Con 400 texturas de más de 256 px pedidas juntas, el hilo principal pasa de unos 3,3 s de CPU a casi nada, y el peor cuadro de unos 255 ms a unos 10 ms.
- Lo semitransparente ya no se oscurece al achicarse: en esas 400 texturas, el juego oscurecía el 90 % de los píxeles semitransparentes.
- Con algunos tamaños (513 px de ancho, o muy pocos píxeles) el juego calcula mal la medida al achicar y la imagen sale corrida o vacía. Corregido.
