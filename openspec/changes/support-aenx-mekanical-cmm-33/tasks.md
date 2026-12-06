# Tasks

## 1. 依赖与运行版本选择

- [x] 1.1 将本地 CMM 编译 JAR 与 Gradle 默认版本设为 3.3，同时保持 `mods.toml` 的 3.0 下限；使用 `-PcmmVersion=3.0` 与默认 3.3 分别验证主源码编译。
- [x] 1.2 为原版 Mekanical-Create 与 AENX 特供版分别声明可选运行依赖/运行配置，确保开发实例只加载一个实现；更新 `BUILD.md` 中 JAR 放置和互斥说明，并验证两个配置均能解析依赖。

## 2. CMM 倍率与模拟腔 lane 计算

- [x] 2.1 将六类 CMM 模块及档位映射到 CMM 3.0+ 的机器类型和 `processing_multiple`，未映射或不可用时回退为 1；在 `ConfigTest` 覆盖六类映射、档位及回退，并更新兼容说明。
- [x] 2.2 将 CMM 对应倍率和 More Formula Mekanical 倍率共同乘到 Mekanical 原生并行数，使用宽整数计算并在最终 lane 数超过 `Integer.MAX_VALUE` 时饱和；在 `ConfigTest` 覆盖正常乘积、边界值、饱和及无溢出断言。
- [x] 2.3 确保工厂 work budget 仍按 More Formula 现有倍率配置取最高值且不叠乘，并在 `ConfigTest` 覆盖该行为不受 lane 倍率改动影响。

## 3. Mekanical 实现分流与配方展示

- [x] 3.1 按 `mekanicalcreate` 与 `aenx_mekanical_create` mod ID 分流 mixin，保留原版入口并为 AENX 0.4.0 适配候选构建、模块/序列匹配；验证缺席、任一单独在场及双实现冲突分支。
- [x] 3.2 为 AENX 新展示目录实现 JEI 最低适用档过滤，保持原版展示适配；更新兼容指南并验证门槛配方只显示最低可用档。

## 4. 集成验证

- [x] 4.1 在 AENX 0.4.0 + CMM 3.3 环境运行 `gradlew.bat check` 和 `runClient`，验证启动、JEI 展示、门槛过滤及 lane 配置读取。
- [x] 4.2 在旧版 Mekanical-Create + CMM 3.0 单独安装环境运行 `-PcmmVersion=3.0 runClient`，并通过 `-PnoOptionalRuntime runClientNoOpt` 验证最低 CMM 版本、旧版兼容与可选依赖缺席隔离。
