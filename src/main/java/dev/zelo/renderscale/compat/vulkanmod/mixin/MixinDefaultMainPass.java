package dev.zelo.renderscale.compat.vulkanmod.mixin;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.zelo.renderscale.compat.vulkanmod.RenderPassSnapshot;
import dev.zelo.renderscale.compat.vulkanmod.ScaledMainPassAccess;
import net.vulkanmod.vulkan.Renderer;
import net.vulkanmod.vulkan.framebuffer.Framebuffer;
import net.vulkanmod.vulkan.framebuffer.RenderPass;
import net.vulkanmod.vulkan.pass.DefaultMainPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.IntSupplier;

@Mixin(DefaultMainPass.class)
public abstract class MixinDefaultMainPass implements ScaledMainPassAccess {
    @Shadow private Framebuffer mainFramebuffer;
    @Shadow private RenderPass mainRenderPass;
    @Shadow private RenderPass auxRenderPass;
    @Shadow IntSupplier imageIdxSupplier;
    @Shadow private GpuTexture[] colorAttachmentTextures;
    @Shadow private GpuTextureView[] colorAttachmentTextureViews;
    @Shadow private GpuTexture depthAttachmentTexture;
    @Shadow private void createRenderPasses();
    @Shadow private void createAttachmentTextures();

    @Unique private RenderPassSnapshot renderScale$main;
    @Unique private RenderPassSnapshot renderScale$scaled;
    @Unique private Framebuffer renderScale$scaledFb;
    @Unique private boolean renderScale$onScaled;

    @Unique
    private RenderPassSnapshot renderScale$capture() {
        return new RenderPassSnapshot(this.mainFramebuffer, this.mainRenderPass, this.auxRenderPass,
                this.imageIdxSupplier, this.colorAttachmentTextures, this.colorAttachmentTextureViews,
                this.depthAttachmentTexture);
    }

    @Unique
    private void renderScale$apply(RenderPassSnapshot s) {
        this.mainFramebuffer = s.framebuffer();
        this.mainRenderPass = s.main();
        this.auxRenderPass = s.aux();
        this.imageIdxSupplier = s.imageIdx();
        this.colorAttachmentTextures = s.colors();
        this.colorAttachmentTextureViews = s.views();
        this.depthAttachmentTexture = s.depth();
    }

    @Unique
    private void renderScale$endIfBound() {
        Renderer renderer = Renderer.getInstance();
        RenderPass bound = renderer.getBoundRenderPass();
        if (bound != null && (bound == this.mainRenderPass || bound == this.auxRenderPass)) {
            renderer.endRenderPass(Renderer.getCommandBuffer());
        }
    }

    @Unique
    private static void renderScale$disposePasses(RenderPassSnapshot s) {
        s.main().cleanUp();
        s.aux().cleanUp();
    }

    @Override
    public void renderScale$useScaled(Framebuffer scaled) {
        if (this.renderScale$onScaled && this.renderScale$scaledFb == scaled) return;
        this.renderScale$endIfBound();
        if (this.renderScale$onScaled) {
            this.renderScale$apply(this.renderScale$main);
            this.renderScale$onScaled = false;
        }
        // Fields now describe the swapchain-backed main pass; keep it so we can restore it.
        this.renderScale$main = this.renderScale$capture();
        if (this.renderScale$scaled == null || this.renderScale$scaledFb != scaled) {
            if (this.renderScale$scaled != null) renderScale$disposePasses(this.renderScale$scaled);
            this.mainFramebuffer = scaled;
            this.createRenderPasses();
            this.createAttachmentTextures();
            this.renderScale$scaled = this.renderScale$capture();
            this.renderScale$scaledFb = scaled;
            this.renderScale$apply(this.renderScale$main);
        }
        this.renderScale$apply(this.renderScale$scaled);
        this.renderScale$onScaled = true;
    }

    @Override
    public void renderScale$useMain() {
        if (!this.renderScale$onScaled) return;
        this.renderScale$endIfBound();
        this.renderScale$apply(this.renderScale$main);
        this.renderScale$onScaled = false;
    }

    @Override
    public void renderScale$resetScaled() {
        if (this.renderScale$scaled != null) renderScale$disposePasses(this.renderScale$scaled);
        this.renderScale$scaled = null;
        this.renderScale$scaledFb = null;
    }
}
