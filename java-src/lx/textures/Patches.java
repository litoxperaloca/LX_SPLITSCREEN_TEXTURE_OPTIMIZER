package lx.textures;

import me.zed_0xff.zombie_buddy.Patch;
import zombie.asset.Asset;

/** Parches de ZombieBuddy. Solo delegan en Loading. Ninguno corre por cuadro: solo cuando se carga una textura. */
public final class Patches {
    private Patches() {}

    @Patch(className = "zombie.core.Core", methodName = "getMaxTextureSizeFromFlags")
    public static class Limit {
        @Patch.OnExit
        public static void onExit(@Patch.Argument(0) int flags, @Patch.Return(readOnly = false) int max) {
            max = Loading.limit(flags, max);
        }
    }

    @Patch(className = "zombie.core.textures.TextureIDAssetManager", methodName = "startLoading")
    public static class Asked {
        @Patch.OnEnter
        public static void onEnter(@Patch.Argument(0) Asset asset) {
            Loading.asked(asset);
        }
    }

    @Patch(className = "zombie.asset.FileTask_LoadImageData", methodName = "call")
    public static class Read {
        @Patch.OnExit
        public static void onExit(@Patch.This Object self, @Patch.Return(readOnly = false) Object result) {
            result = Loading.read(self, result);
        }
    }
}
