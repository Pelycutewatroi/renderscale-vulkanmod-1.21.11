package dev.zelo.renderscale.compat.vulkanmod;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.vulkanmod.vulkan.framebuffer.Framebuffer;
import net.vulkanmod.vulkan.framebuffer.RenderPass;

import java.util.function.IntSupplier;

/** The set of DefaultMainPass fields that together describe one render target configuration. */
public record RenderPassSnapshot(
        Framebuffer framebuffer,
        RenderPass main,
        RenderPass aux,
        IntSupplier imageIdx,
        GpuTexture[] colors,
        GpuTextureView[] views,
        GpuTexture depth) {
}
