package lx.textures;

import java.nio.ByteOrder;
import java.nio.IntBuffer;
import zombie.core.textures.ImageData;
import zombie.core.utils.DirectBufferAllocator;
import zombie.core.utils.WrappedBuffer;

/**
 * Achica una imagen a la mitad las veces que haga falta, con las mismas cuentas que el juego (ImageData.generateMipMaps):
 * el mismo tamaño y la misma transparencia, pixel por pixel. Dos diferencias:
 * - El juego arma todos los tamaños hasta 1x1 y ademas procesa la imagen original, que despues tira. Aca, solo lo que se usa.
 * - El juego multiplica el color por la transparencia y despues lo dibuja como si no: lo semitransparente queda mas oscuro
 *   que en la imagen sin achicar. Aca el color queda como en la original.
 */
public final class Smaller {
    private Smaller() {}

    private static final int PAIR = 0x00FF00FF; // dos de los cuatro canales, con lugar para sumar

    /** La imagen achicada (y la original, liberada), o la misma si ya entra. */
    public static ImageData of(ImageData data, int max) {
        if (data.getWidth() <= max && data.getHeight() <= max || data.getMipMapCount() == 0) return data; // 0: sin datos (animada)
        int w = data.getWidthHW(), h = data.getHeightHW(), steps = 0;
        while (w >> steps > max || h >> steps > max) steps++;

        IntBuffer pixels = data.getData().getBuffer().duplicate().clear().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
        int[] rows = new int[w * Math.min(h, 2)];
        int[] out = new int[half(w) * half(h)];
        for (int y = 0; y < half(h); y++) {
            pixels.get(y * 2 * w, rows);
            halve(rows, 0, w, h, out, y, true);
        }
        for (int step = 1; step < steps; step++) { // sobre el mismo arreglo: siempre se escribe antes de donde se lee
            w = half(w);
            h = half(h);
            for (int y = 0; y < half(h); y++) halve(out, y * 2 * w, w, h, out, y, step < 2);
        }
        w = half(w);
        h = half(h);

        WrappedBuffer buffer = DirectBufferAllocator.allocate(w * h * 4);
        buffer.getBuffer().duplicate().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().put(out, 0, w * h);
        ImageData small = new ImageData(side(data.getWidth(), steps, w), side(data.getHeight(), steps, h), buffer);
        small.alphaPaddingDone = true; // como limitMaxSize
        data.dispose();
        return small;
    }

    private static int half(int side) { return Math.max(1, side / 2); }

    /** Parte util de un lado. Nunca tan chica como para que el juego crea que la fila mide la mitad. */
    private static int side(int used, int steps, int full) { return Math.max(used >> steps, full / 2 + 1); }

    /** Una fila de la imagen achicada. solid: como el juego en los dos primeros pasos, lo transparente no cuenta. */
    private static void halve(int[] from, int at, int w, int h, int[] to, int y, boolean solid) {
        int size = half(w), start = y * size, all = (w > 1 ? 2 : 1) * (h > 1 ? 2 : 1);
        for (int x = 0; x < size; x++) {
            int i = at + x * 2, n = all;
            int a = from[i], b = w > 1 ? from[i + 1] : 0, c = h > 1 ? from[i + w] : 0, d = all == 4 ? from[i + w + 1] : 0;
            if (solid) {
                n = 1;
                if (b >>> 24 != 0) n++; else b = 0;
                if (c >>> 24 != 0) n++; else c = 0;
                if (d >>> 24 != 0) n++; else d = 0;
            }
            int even = (a & PAIR) + (b & PAIR) + (c & PAIR) + (d & PAIR);
            int odd = (a >>> 8 & PAIR) + (b >>> 8 & PAIR) + (c >>> 8 & PAIR) + (d >>> 8 & PAIR);
            to[start + x] = n == 3 ? third(even) | third(odd) << 8 : even >>> (n >> 1) & PAIR | (odd >>> (n >> 1) & PAIR) << 8;
        }
    }

    private static int third(int pair) { return (pair & 0xFFFF) / 3 | (pair >>> 16) / 3 << 16; }
}
