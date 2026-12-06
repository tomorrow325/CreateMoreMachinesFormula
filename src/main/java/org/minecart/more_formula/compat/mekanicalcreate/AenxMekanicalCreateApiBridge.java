package org.minecart.more_formula.compat.mekanicalcreate;

import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.minecart.more_formula.More_formula;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.ToIntBiFunction;

public final class AenxMekanicalCreateApiBridge {
    private static boolean registered;

    private AenxMekanicalCreateApiBridge() {
    }

    public static void register(FMLCommonSetupEvent ignored) {
        if (registered || !isAenxOnly()) {
            return;
        }
        try {
            Class<?> hooks = Class.forName(
                    "io.github.langqi99.mekanicalcreate.api.AenxMekanicalHooks");
            Method registerMethod = hooks.getMethod(
                    "registerSimulationChamberParallelModifier",
                    String.class, ToIntBiFunction.class);
            ToIntBiFunction<Object, Integer> modifier = (chamber, baseCount) -> {
                try {
                    Method moduleAccessor = chamber.getClass()
                            .getMethod("getSimulationModuleStack");
                    ItemStack module = (ItemStack) moduleAccessor.invoke(chamber);
                    return MekanicalCreateSpeedConfig.scaleParallelCount(baseCount, module);
                } catch (ReflectiveOperationException exception) {
                    throw new IllegalStateException(
                            "无法读取 AENX 模拟腔模块，跳过并行倍率", exception);
                }
            };
            registerMethod.invoke(null, "more_formula", modifier);
            registered = true;
            More_formula.LOGGER.info("已注册 AENX-Mekanical-Create 模拟腔并行倍率 API");
        } catch (ClassNotFoundException | NoSuchMethodException
                 | IllegalAccessException | InvocationTargetException exception) {
            More_formula.LOGGER.error("无法注册 AENX-Mekanical-Create 模拟腔并行 API", exception);
        }
    }

    private static boolean isAenxOnly() {
        var loadingModList = FMLLoader.getLoadingModList();
        return loadingModList != null
                && loadingModList.getModFileById("aenx_mekanical_create") != null
                && loadingModList.getModFileById("mekanicalcreate") == null;
    }
}
