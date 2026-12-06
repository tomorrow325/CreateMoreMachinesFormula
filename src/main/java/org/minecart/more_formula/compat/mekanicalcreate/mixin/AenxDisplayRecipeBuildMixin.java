package org.minecart.more_formula.compat.mekanicalcreate.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.minecart.more_formula.Config;
import org.minecart.more_formula.compat.mekanicalcreate.MekanicalCreateRecipeGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "io.github.langqi99.mekanicalcreate.content.SimulationRecipeResolver$DisplayRecipeBuild",
        remap = false)
public abstract class AenxDisplayRecipeBuildMixin {
    @Inject(
            method = "append(Lio/github/langqi99/mekanicalcreate/content/SimulationRecipeResolver$Candidate;)V",
            at = @At("RETURN"), remap = false)
    private void moreFormula$filterMinimumTierDisplay(CallbackInfo ci) {
        try {
            Object current = field("current").get(this);
            boolean fluid = (boolean) accessor(current, "fluid");
            @SuppressWarnings("unchecked")
            List<Object> displays = (List<Object>) field(fluid ? "fluids" : "items").get(this);
            if (displays.isEmpty()) {
                return;
            }
            Object display = displays.get(displays.size() - 1);
            ResourceLocation displayId = (ResourceLocation) accessor(display, "id");
            ItemStack module = (ItemStack) accessor(display, "module");
            int requiredTier = Config.getRequiredTier(
                    MekanicalCreateRecipeGate.sourceRecipeId(displayId));
            if (requiredTier != 0 && !MekanicalCreateRecipeGate.isMinimumTier(
                    MekanicalCreateRecipeGate.getModuleTier(module), requiredTier)) {
                displays.remove(displays.size() - 1);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("无法读取 AENX Mekanical-Create 展示配方", exception);
        }
    }

    private Field field(String name) throws NoSuchFieldException {
        for (Class<?> type = getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Continue through the transformed target's hierarchy.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object accessor(Object target, String name)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }
}
