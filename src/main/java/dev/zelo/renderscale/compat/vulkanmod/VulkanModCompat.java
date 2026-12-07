package dev.zelo.renderscale.compat.vulkanmod;

import dev.zelo.renderscale.Constants;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;

/**
 * Detects VulkanMod and provides render targets that behave correctly under it.
 *
 * <p>VulkanMod's {@code MainTargetMixin} overrides every {@link MainTarget}: its colour and depth
 * textures resolve to VulkanMod's own main-pass attachments, which are always swapchain-sized.
 * RenderScale's scaled targets must therefore be plain {@link TextureTarget}s when VulkanMod is
 * active, otherwise the world pass is rendered at full resolution and the scale is lost.
 */
public final class VulkanModCompat {
    /** VulkanMod's client entrypoint; present in every VulkanMod build that uses the Blaze3D renderer. */
    private static final String ENTRYPOINT_CLASS = "net.vulkanmod.Initializer";

    private static volatile Boolean active;

    private VulkanModCompat() {}

    public static boolean isActive() {
        Boolean cached = active;
        if (cached == null) {
            cached = detect();
            active = cached;
            Constants.LOG.info("VulkanMod detected: {}", cached);
        }
        return cached;
    }

    /** Creates an offscreen target for RenderScale's scaled world pass / intermediate buffers. */
    public static RenderTarget newScaledTarget(String label, int width, int height) {
        if (isActive()) {
            return new TextureTarget(label, width, height, true);
        }
        return new MainTarget(width, height);
    }

    private static boolean detect() {
        try {
            Class.forName(ENTRYPOINT_CLASS, false, VulkanModCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
