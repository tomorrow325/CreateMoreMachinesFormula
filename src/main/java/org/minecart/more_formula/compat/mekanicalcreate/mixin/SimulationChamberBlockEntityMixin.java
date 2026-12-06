package org.minecart.more_formula.compat.mekanicalcreate.mixin;

import mekanism.common.inventory.slot.BasicInventorySlot;
import org.minecart.more_formula.compat.mekanicalcreate.MekanicalCreateSpeedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "io.github.langqi99.mekanicalcreate.content.SimulationChamberBlockEntity", remap = false)
public abstract class SimulationChamberBlockEntityMixin {
    @Shadow(remap = false)
    private BasicInventorySlot moduleSlot;

    @Inject(method = "getParallelProcessCount()I", at = @At("RETURN"), cancellable = true,
            remap = false)
    private void moreFormula$applyCmmParallelMultiplier(
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(MekanicalCreateSpeedConfig.scaleParallelCount(
                cir.getReturnValue(), moduleSlot.getStack()));
    }
}
