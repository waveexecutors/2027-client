package dev.twentyseven.mixin;

import dev.twentyseven.client.render.XrayState;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class XrayBlockStateMixin {
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void twentyseven$hideNonOres(CallbackInfoReturnable<BlockRenderType> cir) {
        if (XrayState.enabled()
                && !XrayState.isOre(((AbstractBlock.AbstractBlockState) (Object) this).getBlock())) {
            cir.setReturnValue(BlockRenderType.INVISIBLE);
        }
    }
}
