package dev.zelo.renderscale.compat.vulkanmod;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.vulkanmod.render.engine.VkGpuTexture;
import net.vulkanmod.vulkan.Renderer;
import net.vulkanmod.vulkan.framebuffer.Framebuffer;
import net.vulkanmod.vulkan.texture.VulkanImage;

/**
 * Owns the reduced-resolution colour/depth pair that VulkanMod's main pass renders the world into.
 * The pair is a TextureTarget, so the same images can be sampled by RenderScale's upscale pass.
 */
public final class VulkanScaledMain {
    private static TextureTarget target;
    private static Framebuffer framebuffer;
    private static int width;
    private static int height;
    private static boolean active;

    private VulkanScaledMain() {}

    public static void begin(int w, int h) {
        if (active || !VulkanModCompat.isActive()) return;
        ScaledMainPassAccess access = access();
        if (access == null) return;
        if (target == null || width != w || height != h) {
            rebuild(w, h, access);
        }
        access.renderScale$useScaled(framebuffer);
        active = true;
    }

    public static void end() {
        if (!active) return;
        ScaledMainPassAccess access = access();
        if (access != null) access.renderScale$useMain();
        active = false;
    }

    /** Scaled colour target, valid between begin() and the upscale. */
    public static RenderTarget target() {
        return target;
    }

    private static void rebuild(int w, int h, ScaledMainPassAccess access) {
        access.renderScale$resetScaled();
        if (framebuffer != null) framebuffer.cleanUp(false);
        if (target != null) target.destroyBuffers();
        target = new TextureTarget("RenderScale", w, h, true);
        VulkanImage color = ((VkGpuTexture) target.getColorTexture()).getVulkanImage();
        VulkanImage depth = ((VkGpuTexture) target.getDepthTexture()).getVulkanImage();
        framebuffer = Framebuffer.builder(color, depth).build();
        width = w;
        height = h;
    }

    private static ScaledMainPassAccess access() {
        return Renderer.getInstance().getMainPass() instanceof ScaledMainPassAccess a ? a : null;
    }
}
