# Design

## Context

当前兼容层通过字符串 Mixin 目标访问 Mekanical 内部类：旧版使用 `mekanicalcreate` ID；AENX 0.4.0 改用 `aenx_mekanical_create`，保留 `io.github.langqi99.mekanicalcreate` 包名，但配方展示由目录类构建，旧版 `appendDisplayRecipes` 不再存在。两个实现不能同时装入同一实例。当前 CMM 依赖为 3.0；CMM 3.3 的 `CMMTier` 能按 `BuiltInAdvancedMachineTypes` 读取配置中的 `processing_multiple`。AENX 的 `getParallelProcessCount()` 提供 Mekanical 原生 lane 数。

## Goals / Non-Goals

**Goals:**

- 支持旧 Mekanical-Create 与 AENX 0.4.0 两种实现，并在运行时按 mod ID 应用各自兼容入口。
- 以 CMM 3.3 对应档位/机型的配置倍率扩展 Mekanical 原生模拟腔并行数，溢出时饱和到 `Integer.MAX_VALUE`。
- 保持工厂 work budget 使用当前 More Formula 倍率逻辑。
- 将 CMM 依赖基线、JAR 选择方式和运行限制写入构建说明。

**Non-Goals:**

- 修改 AENX-Mekanical-Create 上游源码或增加其专用 API。
- 支持同一实例同时安装原版与 AENX 版。
- 改变 CMM 自身倍率配置、配方门槛规则或工厂 work budget 的倍率语义。

## Decisions

1. **以 mod ID 选择 Mekanical 兼容入口。** 保留公共模块映射和门槛逻辑；对配方展示等结构不同的入口分离旧版与 AENX 专用 mixin，插件只在对应实现存在时启用。这样不要求两版内部方法保持一致。共享包名意味着本地开发运行配置和文档必须要求两版 JAR 二选一。

2. **按模块档位及 ModuleKind 映射 CMM API。** 将 deployer、press、mixer、spout、crushing wheel、saw 分别映射到 CMM 3.3 的 `DEPLOYER`、`PRESS`、`MIXER`、`SPOUT`、`CRUSHING_WHEEL`、`SAW`，并从对应 `CMMTier` 读取已加载的 `processing_multiple`。无法映射或值不可用时按 1 处理；读取配置值而非复制默认数字，确保服务器配置重载后生效。

3. **在模拟腔路径组合三方倍率。** AENX 0.4.0 通过公开 API 接收 More Formula 注册的并行修改器；官方 Mekanical-Create 保留原 Mixin 路径。两条路径都使用 `Mekanical 原生 lane 数 × CMM processing_multiple × More Formula Mekanical 倍率`，乘积以 `long` 计算后饱和到 `Integer.MAX_VALUE`。More Formula 工厂 work budget 仍按催化剂中的最高自身倍率计算，不与 CMM 处理倍率重复叠加。

4. **以 CMM 3.3 为默认编译/开发版本，保持 3.0 运行时下限。** Gradle 的 `cmmVersion` 属性默认选择 3.3；设为 3.0 时使用仓库现有 JAR 编译并启动最低版本验证。`mods.toml` 继续声明 `[1.21.1-3.0,)`。CMM 3.0 JAR 已核实包含 `getProcessingMultiple` 和所需内置机型类型；实现只依赖这些 3.0 已有 API。Mekanical 依赖仍为可选项，按当前开发/测试目标放入其中一种实现的 JAR。

5. **按兼容分支验证配方展示。** AENX 分支继续在 resolver 的候选构建和模块匹配入口应用门槛及序列模块规则；JEI 最低档过滤适配新的展示目录和 `DisplayRecipe` 记录，不再调用缺失的批量追加方法。旧版展示 mixin 保持原路径。

## Risks / Trade-offs

- CMM 创造级或自定义 `processing_multiple` 可能非常大；最终 lane 数虽不溢出，但极大值仍可能造成不现实的处理负载。→ 按用户确定的要求仅饱和到 `Integer.MAX_VALUE`，不额外施加 64 上限；测试覆盖算术饱和。
- CMM 3.0+ 配置尚未加载时 API 可能返回无效/默认态。→ 无效或未映射倍率回退为 1，并验证加载后读取更新值。
- AENX 展示目录和旧 resolver 私有实现不同，Mixin 注入点变化可能导致启动失败。→ 分开版本入口，`runClient` 对目标版本做启动、门槛和 JEI 冒烟；缺席依赖运行再用 `runClientNoOpt` 验证。
- 两种 Mekanical JAR 同时进入开发运行时会因重复类而冲突。→ 构建文档明确 `libs/` 中一次只放一个版本，并分别验证两种运行配置。

## Migration Plan

1. 将本地 CMM 3.3 JAR 设为默认编译/开发依赖并保留 `mods.toml` 3.0 下限，再实现倍率读取及 Mekanical 版本分流。
2. 在 AENX 0.4.0 + CMM 3.3 与原 Mekanical-Create + CMM 3.0 各自单独安装的运行配置中验证；最后执行无可选依赖启动验证。
3. 若出现兼容回归，回退本变更的依赖与 mixin 分流改动；配方门槛数据及玩家存档格式不变，无数据迁移步骤。
