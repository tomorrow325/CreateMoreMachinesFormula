package org.minecart.more_formula.compat.mekanicalcreate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yxiao233.createmoremachines.api.registry.BuiltInAdvancedMachineTypes;
import net.yxiao233.createmoremachines.api.registry.CMMTier;
import org.minecart.more_formula.Config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MekanicalCreateRecipeGate {
    private static final String CMM_NAMESPACE = "createmoremachines";
    private static final String CANDIDATE_SUFFIX = "/mekanicalcreate_";
    /** 按候选类分桶缓存 id() 访问器：单一 Method 按「首个类」定型后，异类候选 invoke 会抛未捕获的 IllegalArgumentException。 */
    private static final Map<Class<?>, Method> CANDIDATE_ID_ACCESSORS = new ConcurrentHashMap<>();

    public enum ModuleKind {
        NONE,
        DEPLOYER,
        PRESS,
        MIXER,
        SPOUT,
        CRUSHING_WHEEL,
        SAW
    }

    private MekanicalCreateRecipeGate() {
    }

    public static int getModuleTier(ItemStack module) {
        return module.isEmpty() ? 0 : getModuleTier(BuiltInRegistries.ITEM.getKey(module.getItem()));
    }

    public static ModuleKind getModuleKind(ResourceLocation moduleId) {
        if (moduleId == null || !isTieredModuleNamespace(moduleId.getNamespace())) {
            return ModuleKind.NONE;
        }
        String path = moduleId.getPath();
        if (hasTieredMachineName(path, "deployer")) {
            return ModuleKind.DEPLOYER;
        }
        if (hasTieredMachineName(path, "mechanical_press")) {
            return ModuleKind.PRESS;
        }
        if (hasTieredMachineName(path, "mechanical_mixer")) {
            return ModuleKind.MIXER;
        }
        if (hasTieredMachineName(path, "spout")) {
            return ModuleKind.SPOUT;
        }
        if (hasTieredMachineName(path, "crushing_wheel")) {
            return ModuleKind.CRUSHING_WHEEL;
        }
        if (hasTieredMachineName(path, "mechanical_saw")) {
            return ModuleKind.SAW;
        }
        return ModuleKind.NONE;
    }

    public static String cmmMachineTypeName(ModuleKind kind) {
        return switch (kind) {
            case DEPLOYER -> "deployer";
            case PRESS -> "press";
            case MIXER -> "mixer";
            case SPOUT -> "spout";
            case CRUSHING_WHEEL -> "crushing_wheel";
            case SAW -> "saw";
            case NONE -> null;
        };
    }

    public static ResourceLocation cmmTierId(ResourceLocation moduleId) {
        String tierName = switch (getModuleTier(moduleId)) {
            case Config.CREATIVE_TIER -> "creative";
            case 1 -> "brass";
            case 2 -> "netherite";
            case 3 -> "end";
            case 4 -> "beyond";
            default -> null;
        };
        return tierName == null ? null
                : ResourceLocation.fromNamespaceAndPath(CMM_NAMESPACE, tierName);
    }

    public static int getCmmProcessingMultiple(ResourceLocation moduleId) {
        ModuleKind kind = getModuleKind(moduleId);
        ResourceLocation tierId = cmmTierId(moduleId);
        if (tierId == null || cmmMachineTypeName(kind) == null) {
            return 1;
        }

        CMMTier tier = CMMTier.getTiers().get(tierId);
        if (tier == null) {
            return 1;
        }
        int multiplier = tier.getProcessingMultiple(cmmMachineType(kind));
        return multiplier > 0 ? multiplier : 1;
    }

    private static BuiltInAdvancedMachineTypes.AdvancedMachineType<?> cmmMachineType(
            ModuleKind kind) {
        return switch (kind) {
            case DEPLOYER -> BuiltInAdvancedMachineTypes.DEPLOYER;
            case PRESS -> BuiltInAdvancedMachineTypes.PRESS;
            case MIXER -> BuiltInAdvancedMachineTypes.MIXER;
            case SPOUT -> BuiltInAdvancedMachineTypes.SPOUT;
            case CRUSHING_WHEEL -> BuiltInAdvancedMachineTypes.CRUSHING_WHEEL;
            case SAW -> BuiltInAdvancedMachineTypes.SAW;
            case NONE -> null;
        };
    }

    public static boolean isSupportedModule(ItemStack module, boolean allowFluidProcessing) {
        return !module.isEmpty() && isSupportedModule(
                BuiltInRegistries.ITEM.getKey(module.getItem()), allowFluidProcessing);
    }

    public static boolean isSupportedModule(ResourceLocation moduleId, boolean allowFluidProcessing) {
        ModuleKind kind = getModuleKind(moduleId);
        return kind == ModuleKind.DEPLOYER || kind == ModuleKind.PRESS
                || kind == ModuleKind.CRUSHING_WHEEL || kind == ModuleKind.SAW
                || allowFluidProcessing && (kind == ModuleKind.MIXER || kind == ModuleKind.SPOUT);
    }

    public static boolean matchesCreateModule(ItemStack module, Item createModule,
                                              boolean allowFluidProcessing) {
        if (module.isEmpty()) {
            return false;
        }
        ResourceLocation moduleId = BuiltInRegistries.ITEM.getKey(module.getItem());
        ResourceLocation createModuleId = BuiltInRegistries.ITEM.getKey(createModule);
        return matchesCreateModule(moduleId, createModuleId, allowFluidProcessing);
    }

    public static boolean matchesCreateModule(ResourceLocation moduleId,
                                              ResourceLocation createModuleId,
                                              boolean allowFluidProcessing) {
        if (createModuleId == null || !"create".equals(createModuleId.getNamespace())) {
            return false;
        }
        ModuleKind kind = getModuleKind(moduleId);
        if (!allowFluidProcessing && (kind == ModuleKind.MIXER || kind == ModuleKind.SPOUT)) {
            return false;
        }
        String path = createModuleId.getPath();
        return switch (kind) {
            case DEPLOYER -> path.equals("deployer");
            case PRESS -> path.equals("mechanical_press");
            case MIXER -> path.equals("mechanical_mixer");
            case SPOUT -> path.equals("spout");
            case CRUSHING_WHEEL -> path.equals("crushing_wheel");
            case SAW -> path.equals("mechanical_saw");
            case NONE -> false;
        };
    }

    public static boolean matchesSequenceModule(ItemStack selectedModule, ItemStack sequenceModule) {
        if (selectedModule.isEmpty() || sequenceModule.isEmpty()) {
            return false;
        }
        return matchesSequenceModule(
                BuiltInRegistries.ITEM.getKey(selectedModule.getItem()),
                BuiltInRegistries.ITEM.getKey(sequenceModule.getItem()));
    }

    public static boolean matchesSequenceModule(ResourceLocation selectedModuleId,
                                                ResourceLocation sequenceModuleId) {
        ModuleKind selectedKind = getModuleKind(selectedModuleId);
        if (!"create".equals(sequenceModuleId.getNamespace())) {
            return false;
        }
        String path = sequenceModuleId.getPath();
        return switch (selectedKind) {
            case DEPLOYER -> path.equals("deployer");
            case PRESS -> path.equals("mechanical_press");
            case SPOUT -> path.equals("spout");
            case SAW -> path.equals("mechanical_saw");
            // 破碎不是序列装配步骤；混合/未知机器也不参与序列加成映射。
            case CRUSHING_WHEEL, MIXER, NONE -> false;
        };
    }

    private static boolean hasTieredMachineName(String path, String machineName) {
        return path.equals(machineName) || path.equals("creative_" + machineName)
                || path.equals("brass_" + machineName)
                || path.equals("netherite_" + machineName)
                || path.equals("end_" + machineName)
                || path.equals("beyond_" + machineName);
    }

    /** CMM 3.0（CMMM 已并入）的分级机器都挂在 createmoremachines 命名空间下。 */
    private static boolean isTieredModuleNamespace(String namespace) {
        return CMM_NAMESPACE.equals(namespace);
    }

    public static int getModuleTier(ResourceLocation moduleId) {
        if (moduleId == null || !isTieredModuleNamespace(moduleId.getNamespace())) {
            return 0;
        }
        String path = moduleId.getPath();
        if (path.startsWith("creative_")) {
            return Config.CREATIVE_TIER;
        }
        if (path.startsWith("brass_")) {
            return 1;
        }
        if (path.startsWith("netherite_")) {
            return 2;
        }
        if (path.startsWith("end_")) {
            return 3;
        }
        if (path.startsWith("beyond_")) {
            return 4;
        }
        return 0;
    }

    public static boolean isAllowed(int moduleTier, int requiredTier) {
        if (requiredTier == Config.CREATIVE_TIER) {
            return moduleTier == Config.CREATIVE_TIER;
        }
        return requiredTier <= 0
                || moduleTier == Config.CREATIVE_TIER
                || moduleTier >= requiredTier;
    }

    public static boolean isMinimumTier(int moduleTier, int requiredTier) {
        if (requiredTier == Config.CREATIVE_TIER) {
            return moduleTier == Config.CREATIVE_TIER;
        }
        return requiredTier >= Config.MIN_TIER && requiredTier <= Config.MAX_TIER
                && moduleTier == requiredTier;
    }

    public static ResourceLocation sourceRecipeId(ResourceLocation candidateId) {
        if (candidateId == null) {
            return null;
        }
        int suffixIndex = candidateId.getPath().indexOf(CANDIDATE_SUFFIX);
        if (suffixIndex < 0) {
            return candidateId;
        }
        String sourcePath = candidateId.getPath().substring(0, suffixIndex);
        if (sourcePath.isEmpty()) {
            return candidateId;
        }
        return ResourceLocation.fromNamespaceAndPath(candidateId.getNamespace(), sourcePath);
    }

    public static List<?> filterCandidates(ItemStack module, List<?> candidates) {
        int moduleTier = getModuleTier(module);
        List<Object> allowed = new ArrayList<>(candidates.size());
        for (Object candidate : candidates) {
            ResourceLocation recipeId = sourceRecipeId(getCandidateId(candidate));
            if (isAllowed(moduleTier, Config.getRequiredTier(recipeId))) {
                allowed.add(candidate);
            }
        }
        return List.copyOf(allowed);
    }

    public static List<?> filterMinimumTierCandidates(ItemStack module, List<?> candidates) {
        int moduleTier = getModuleTier(module);
        List<Object> minimumTier = new ArrayList<>(candidates.size());
        for (Object candidate : candidates) {
            ResourceLocation recipeId = sourceRecipeId(getCandidateId(candidate));
            if (isMinimumTier(moduleTier, Config.getRequiredTier(recipeId))) {
                minimumTier.add(candidate);
            }
        }
        return List.copyOf(minimumTier);
    }

    private static ResourceLocation getCandidateId(Object candidate) {
        try {
            Method accessor = CANDIDATE_ID_ACCESSORS.computeIfAbsent(candidate.getClass(), cls -> {
                try {
                    Method method = cls.getDeclaredMethod("id");
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException exception) {
                    throw new IllegalStateException("Unable to read Mekanical-Create candidate id", exception);
                }
            });
            return (ResourceLocation) accessor.invoke(candidate);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Unable to read Mekanical-Create candidate id", exception);
        }
    }
}
