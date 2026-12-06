# Spec Delta

## MODIFIED Requirements

### Requirement: JEI 按最低适用档过滤

Mekanical-Create 与 AENX-Mekanical-Create 的 JEI 视图中，每个配方 SHALL 只显示刚好满足其门槛的最低档机器（创造级门槛只显示创造模块），高级档位不再重复刷屏；被双重派生的候选 ID SHALL 能还原出原配方 ID 用于门槛解析。

#### Scenario: 最低档去重展示

- **WHEN** 某 `Tier.BRASS` 门槛配方存在黄铜、末影、超越、创造四档可执行的派生条目
- **THEN** JEI 只显示黄铜档机器对应的条目

#### Scenario: AENX 展示目录保持门槛过滤

- **WHEN** AENX-Mekanical-Create 0.4.0 的模拟腔 JEI 目录包含由 CMM 分级模块产生的候选配方
- **THEN** 候选仍按原始配方 ID 的等级门槛过滤，并只展示最低适用档

### Requirement: 速度与并行倍率

装有受支持 Mekanical 实现时，启用中的分级模块 SHALL 提供速度/并行加成：模拟腔最终 lane 数按 Mekanical 原生并行数、对应 CMM 档位及机器类型的 `processing_multiple`、以及 More Formula Mekanical 倍率三者相乘计算，并在超过 `Integer.MAX_VALUE` 时饱和到该上限；工厂多方块每 tick 的 work budget 继续按最高启用催化剂的 More Formula 配置倍率放大，单条配方的总能耗 MUST NOT 被重复放大；多个催化剂同时生效时取最高倍率，MUST NOT 相乘。

#### Scenario: 模拟腔并行倍率读取 CMM 对应设置

- **WHEN** 模拟腔插入某 CMM 档位的分级模块，且该档位与机型的 CMM `processing_multiple` 为 16、Mekanical 原生并行数为 5
- **THEN** 模拟腔 lane 数为 80

#### Scenario: 并行 lane 放大

- **WHEN** 模拟腔插入倍率 3 的模块，Mekanical 原生并行数为 5，且对应 CMM `processing_multiple` 为 1
- **THEN** 其并行 lane 数为 15

#### Scenario: 模拟腔 lane 数饱和到整数上限

- **WHEN** Mekanical 原生并行数与 CMM `processing_multiple` 的乘积超过 `Integer.MAX_VALUE`
- **THEN** 最终 lane 数为 `Integer.MAX_VALUE`，且 MUST NOT 发生整数回绕

#### Scenario: CMM 倍率配置变更同步到模拟腔

- **WHEN** 服务器 CMM 配置中的对应档位/机型 `processing_multiple` 改变并重新加载
- **THEN** 模拟腔后续计算使用更新后的值

#### Scenario: 工厂 work budget 仍使用 More Formula 倍率

- **WHEN** 工厂多方块同时启用多个分级催化剂
- **THEN** work budget 按最高启用催化剂的 More Formula 配置倍率放大，而非按 CMM `processing_multiple` 或多个倍率相乘

#### Scenario: 多催化剂取最高

- **WHEN** 工厂同时启用倍率 2 与倍率 4 的催化剂
- **THEN** work budget 按 4 倍（最高者）放大，而非 8 倍

### Requirement: 模组缺席不生效

未安装 Mekanical-Create（`mekanicalcreate`）或 AENX-Mekanical-Create（`aenx_mekanical_create`）时，本兼容 SHALL 完全不生效：游戏正常启动、无报错，倍率配置段不产生作用，其余功能不受影响。两种实现共享包名，MUST NOT 在同一游戏实例中同时安装。

#### Scenario: 两种 Mekanical 实现均缺席

- **WHEN** 游戏实例未安装 `mekanicalcreate` 和 `aenx_mekanical_create`
- **THEN** 游戏正常启动，兼容层 mixin 不应用，其他门槛功能照常工作

#### Scenario: 缺席 Mekanical-Create 正常启动

- **WHEN** 游戏实例未安装 Mekanical-Create
- **THEN** 游戏正常启动，日志无兼容层错误，门槛功能照常工作

#### Scenario: 两种 Mekanical 实现同时安装

- **WHEN** 游戏实例同时安装 `mekanicalcreate` 和 `aenx_mekanical_create`
- **THEN** 该组合被标记为不受支持，文档说明不得同时安装

## ADDED Requirements

### Requirement: AENX Mekanical-Create 版本识别

兼容层 SHALL 支持 Mekanical-Create `mekanicalcreate` 0.2.8+ 与 AENX-Mekanical-Create `aenx_mekanical_create` 0.4.0+；仅在检测到其中一种实现时应用对应兼容入口。

#### Scenario: AENX 特供版在场

- **WHEN** 游戏实例安装 AENX-Mekanical-Create 0.4.0+ 且未安装原 Mekanical-Create
- **THEN** 配方门槛、序列模块匹配、JEI 最低档过滤及模拟腔并行兼容生效

#### Scenario: 原 Mekanical-Create 在场

- **WHEN** 游戏实例仅安装 Mekanical-Create 0.2.8+
- **THEN** 原有兼容行为继续生效

### Requirement: Create: More Machines 3.0+ 处理倍率映射

兼容层 SHALL 将 CMM 分级模块的档位与机器类型映射到 CMM 3.0+ 对应配置的 `processing_multiple`，用于模拟腔并行计算；无匹配档位或机型时 SHALL 使用倍率 1。项目 SHALL 保持 CMM 3.0 运行时下限。

#### Scenario: CMM 机型读取对应处理倍率

- **WHEN** 模拟腔使用黄铜级压机模块，且 CMM 配置中黄铜压机的 `processing_multiple` 为 4
- **THEN** 并行计算使用倍率 4，而不是其他机型或档位的值

#### Scenario: CMM 3.0 下限版本支持倍率读取

- **WHEN** 游戏使用 CMM 3.0，模拟腔插入对应机型与档位的分级模块
- **THEN** 兼容层读取 CMM 3.0 的 `processing_multiple` 并按其计算并行数

#### Scenario: CMM 未提供对应机型倍率

- **WHEN** 分级模块无法映射到 CMM 档位或机器类型
- **THEN** CMM 并行倍率按 1 处理
