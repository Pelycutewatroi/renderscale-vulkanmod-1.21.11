package dev.zelo.renderscale.compat.vulkanmod;

import net.vulkanmod.vulkan.framebuffer.Framebuffer;

/** Implemented by the injected DefaultMainPass mixin; lets RenderScale swap VulkanMod's main pass. */
public interface ScaledMainPassAccess {
    /** Makes the main pass render into {@code scaled} (same colour/depth format as the swapchain pass). */
    void renderScale$useScaled(Framebuffer scaled);

    /** Restores the swapchain-backed main pass. */
    void renderScale$useMain();

    /** Drops the cached scaled pass set (call only while useMain() is active). */
    void renderScale$resetScaled();
}
