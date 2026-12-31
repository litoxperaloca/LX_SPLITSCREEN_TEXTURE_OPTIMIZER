package lx.textures;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import se.krka.kahlua.integration.annotations.LuaMethod;
import zombie.ZomboidFileSystem;
import zombie.asset.Asset;
import zombie.core.Core;
import zombie.core.textures.ImageData;
import zombie.core.textures.TextureID;

/**
 * El juego lee las texturas en dos hilos de carga, pero las achica en el principal, hasta 16 en un mismo cuadro: eso
 * congela las dos mitades de la pantalla. Aca se achican en el hilo que las leyo. Cuando llegan al principal ya entran
 * en el limite y TextureID.limitMaxSize no tiene nada que hacer; si algo falla, las achica el juego como siempre.
 */
public final class Loading {
    private Loading() {}

    /** Marcas que pone el juego al pedir la textura: modelo, ropa u objeto (128) y vehiculo (256). */
    private static final int MODEL_OR_VEHICLE = 128 | 256;
    private static final int CAP = 256;

    /** Texturas pedidas con limite que todavia no se leyeron: archivo y lado maximo. */
    private static final ConcurrentHashMap<String, Integer> WAITING = new ConcurrentHashMap<>();
    private static final AtomicInteger COUNT = new AtomicInteger();
    private static final AtomicLong BEFORE = new AtomicLong(), AFTER = new AtomicLong();
    private static final Field FLAGS = field("zombie.core.textures.TextureID$TextureIDAssetParams", "flags");
    private static final Field FILE = field("zombie.asset.FileTask_LoadImageData", "imageName");
    private static volatile boolean told;

    /** null si el juego cambio. */
    private static Field field(String type, String name) {
        try {
            Field f = Class.forName(type).getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            failed(t);
            return null;
        }
    }

    /** La opcion se lee una vez, con la primera textura: las que ya estan en la placa no cambian de tamaño. */
    private static final class Option {
        static final boolean CAPPED = read();

        private static boolean read() {
            try {
                Path options = Path.of(ZomboidFileSystem.instance.getCacheDir(), "Lua", "ModOptions.ini");
                return !Files.exists(options) || !Files.readString(options).contains("tickbox|LXTextureOptimizer|cap|false");
            } catch (Throwable t) {
                return true;
            }
        }
    }

    @LuaMethod(name = "lxto_isLoaded", global = true)
    public static boolean isLoaded() { return true; }

    /** Lado maximo segun el juego, con el tope del mod si esta encendido. */
    public static int limit(int textureFlags, int max) {
        return (textureFlags & MODEL_OR_VEHICLE) != 0 && Option.CAPPED ? Math.min(max, CAP) : max;
    }

    /** Hilo principal: el juego pide una textura. */
    public static void asked(Asset asset) {
        if (FLAGS == null || FILE == null) return;
        try {
            TextureID texture = (TextureID) asset;
            int asked = texture.assetParams == null ? 0 : FLAGS.getInt(texture.assetParams);
            if ((asked & MODEL_OR_VEHICLE) != 0) WAITING.put(texture.getPath().getPath(), Core.getInstance().getMaxTextureSizeFromFlags(asked));
        } catch (Throwable t) {
            failed(t);
        }
    }

    /** Hilo de carga: la imagen recien leida. Devuelve la que tiene que recibir el juego. */
    public static Object read(Object task, Object result) {
        if (WAITING.isEmpty() || !(result instanceof ImageData data)) return result;
        try {
            Integer max = WAITING.remove((String) FILE.get(task));
            if (max == null) return result;
            long before = 4L * data.getWidthHW() * data.getHeightHW();
            ImageData small = Smaller.of(data, max);
            if (small != data) tell(before, 4L * small.getWidthHW() * small.getHeightHW());
            return small;
        } catch (Throwable t) {
            failed(t);
            return result;
        }
    }

    private static void tell(long before, long after) {
        long was = BEFORE.addAndGet(before), is = AFTER.addAndGet(after);
        int n = COUNT.incrementAndGet();
        if (n == 1 || n % 250 == 0) log(n + " texturas achicadas en los hilos de carga: de " + (was >> 20) + " MB a " + (is >> 20) + " MB sin comprimir");
    }

    /** Se avisa una vez. La textura queda para que la achique el juego. */
    private static void failed(Throwable t) {
        if (told) return;
        told = true;
        log("no se pudo, la achica el juego como siempre: " + t);
    }

    private static void log(String text) { System.out.println("[LX_TEXTURE_OPTIMIZER] " + text); }
}
