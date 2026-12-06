package org.minecart.more_formula.compat.mekanicalcreate;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class MoreFormulaAenxMekanicalCreateMixinConfigPlugin implements IMixinConfigPlugin {
    private boolean aenxLoaded;
    private boolean originalLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        var loadingModList = FMLLoader.getLoadingModList();
        aenxLoaded = loadingModList != null
                && loadingModList.getModFileById("aenx_mekanical_create") != null;
        originalLoaded = loadingModList != null
                && loadingModList.getModFileById("mekanicalcreate") != null;
        if (aenxLoaded && originalLoaded) {
            System.err.println("More Formula: Mekanical-Create 与 AENX 特供版不能同时安装");
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return aenxLoaded && !originalLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
                         String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
                          String mixinClassName, IMixinInfo mixinInfo) {
    }
}
