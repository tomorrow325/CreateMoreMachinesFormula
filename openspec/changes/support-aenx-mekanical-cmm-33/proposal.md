# Proposal

## Why

AENX-Mekanical-Create 0.4.0 更改了 Mekanical-Create 的 mod ID，并调整了配方展示目录；当前兼容层仍检测旧 mod ID，且 JEI 注入依赖已移除的方法，因此无法可靠支持特供版。项目同时固定在 Create: More Machines 3.0，未利用新版按档位和机器类型配置的处理倍率，模拟腔并行数也无法与 CMM 配置同步。

## What Changes

- 保留现有 Mekanical-Create 兼容，并新增 AENX 特供版 0.4.0 的可选运行时识别与适配；两者不得在同一实例中同时安装。
- 将 CMM 编译与开发测试基线升级到 3.3，同时保留运行时最低版本 3.0；按模块档位和机器类型读取对应的 `processing_multiple`。
- 模拟腔 lane 数以 Mekanical 原生并行数乘对应 CMM 处理倍率；最终结果以 `Integer.MAX_VALUE` 饱和，避免整数溢出。
- 保持工厂 work budget 继续使用 More Formula 现有倍率配置；调整特供版配方候选过滤、序列模块匹配和 JEI 展示接入点。
- 更新依赖说明、兼容规格与回归测试，覆盖缺席/在场门控及乘积边界。

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `compat/mekanicalcreate`: 扩展 Mekanical 实现识别与配方/JEI 适配，并以 CMM 档位和机型处理倍率放大 Mekanical 原生模拟腔并行数。

## Impact

影响 `compat/mekanicalcreate` 的 Mixin 插件、配方解析器适配、模拟腔倍率接入、Gradle/`mods.toml` 可选依赖声明、CMM 3.0/3.3 本地编译依赖选择、`ConfigTest`、`BUILD.md` 与 Mekanical-Create 兼容文档。目标 API 基线为 AENX-Mekanical-Create 0.4.0、CMM 3.3，CMM 声明下限保持 3.0。
