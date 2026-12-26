# 更新日志 / Changelog

本文件记录 1.21.1（NeoForge）分支的更新内容；标题中的版本号与 `gradle.properties` 中的 `mod_version` 一致，
完整格式为 `1.21.1-<版本>`。1.20.1 及更早版本的更新记录请见上游仓库
[TinkersCalibration](https://github.com/Jamesdsj/TinkersCalibration)。

## 1.2.6b（NeoForge 1.21.1）

### 🔧 修复
- **钻石耐久（`tinkerscalibration:diamond_damage`）护盾恒为 0**：恢复 1.20.1 的自定义配方 `DiamondDamageModifierRecipe` 与序列化器 `tinkerscalibration:diamond_damage_modifier`
  - 首次用钻石添加：需要 1 个空升级槽，同时附加原版 `tconstruct:diamond`，护盾初始化为最大耐久的 50%
  - 再次用钻石：每颗最多恢复 390 点护盾，不超过上限；满护盾时不再消耗钻石
  - 已有 1.2.6a 存档中已装该强化但缺少护盾键的护甲：首次 tick 自动补满并 clamp 到上限
  - 移除强化时清理持久化护盾键
- 同类排查：其余护盾类强化（Overshield 靠黏液覆层充能、TreeWall 靠 tick 增长、Falsite 未启用）无同类恒 0 问题；全量比对配方类型后只有 `diamond_damage_modifier` 一个自定义序列化器在移植时丢失，已补回

## 1.2.6a（NeoForge 1.21.1）

### 🌍 世界生成
- **修复晶洞完全不生成**：补上冰洲石/黄玉晶洞的 `configured_feature`、`placed_feature` 与 `neoforge/biome_modifier`（此前只有方块、模型和纹理，没有任何世界生成数据），冰洲石与黄玉现在会在寒冷群系/主世界正常生成
- 逐一核对 11 个矿物的 biome modifier 与 placed/configured feature，全部对得上

### 🧱 浇筑
- **修复黑曜石大板、镐头等 head 类部件无法浇筑**：校准黑曜石改用独占流体 `tinkerscalibration:moltenobsidian`（含纹理、桶、流体标签与熔化配方），不再与 TiC 本体 `tconstruct:molten_obsidian` 抢同一条 `material_fluid`，大整合包里也不会再被本体配方顶掉
- 新增 `obsidian_shard`（黑曜石碎片）：1 黑曜石 → 4 碎片、4 碎片 → 1 黑曜石，碎片熔成 250mB 熔融黑曜石（1 块黑曜石 = 1000mB，与本体一致）。熔炼输入换成独占物品，避开同一物品两条熔化配方的竞争
- 删除 `data/tconstruct` 下无效的黑曜石 stats 覆盖（`MergingJsonDataLoader` 是合并语义，`{"stats": {}}` 不会清空本体数据）

### 📖 大百科
- 内置「可制作强化」标签：`mossmending`、`overshield`、`necroticrewrite`、`defense_respawn`、`scute` 现在会自动出现在《工匠大百科》对应章节，不再需要玩家额外装数据包
- 补上缺失的 `data/tinkerscalibration/tinkering/modifiers/overshield.json`
- 修正 `modifier_icons.json` 里 `mossy_mending` 的 id 拼写（真实 id 是 `mossmending`）

### 🔧 修复
- **护盾 HUD 不显示**：`OvershieldHud` 只有渲染方法没有注册，改由 `RegisterGuiLayersEvent` 挂到生命值层之上
- **暮色森林护甲强化注册时机错误**：`InitT` 原本在 `FMLCommonSetupEvent` 里调用，此时 `DeferredRegister` 早已过期（装了暮色森林会直接抛 `Cannot register new entries to DeferredRegister`），移到构造期并保留 mod 加载判断
- **三个状态效果周期回调改名没跟上**：`isDurationEffectTick` → `shouldApplyEffectTickThisTick`（1.20.5 起），此前「失衡」「涡旋」「沉重」的定时逻辑完全没有生效
- `ArmorIncandescentModifier` 的受伤类型从 `magic` 改回 `onFire`（移植时改错，会影响抗火与免疫判定）

### 🧹 清理
- 清掉 126 个带 UTF-8 BOM 的资源 JSON（Minecraft 的 JSON 解析不跳过 BOM，这些文件此前会被静默忽略）
- 删除 `tiers/` 下两个引用 ProjectE、且全仓库没有任何引用的死类（1.21 已移除 `TierSortingRegistry`）
- 去掉一批英文解释性注释、未使用 import 与 AI 风格的占位代码，注释统一为中文

### 🔄 同步上游 1.2.2（1.20.1-1.2.2-hotfix1）
- **新材料**：兔铁 / 蘑菇铁 / 甜菜铁（锭、粒、材料定义与统计、特质、铸造 / 熔炼 / 合成配方），共 6 个物品
- **新方块**：魂金块（含物品、掉落表、合成与材料配方）
- **新护甲强化**：回味、饱足、食疗，配合新增的 `PlayerEatMixin` 在进食时结算
- **新效果**：回味（进食后持续恢复饱食度）
- **资源同步**：从上游 jar 同步 290 个资源文件，包括按材料分目录的新纹理结构、34 个盔甲纹饰材料数据、新强化配方、复合材质配方、拆解配方
- **语言**：中英各补 43 / 75 条词条
- **剔除不支持的联动**：Blue Skies、Upgraded Netherite、Mana and Artifice 的 94 条配方与相关 Java 引用（这些模组没有 1.21.1 版本）

### 🔧 再次修复
- **6 个护甲强化用的 `TinkerDataCapability.CAPABILITY` 在 1.21 已不存在**（编译级错误），改用 `TinkerDataCapability.getOptional(entity)`
- **三组护甲数据键重名**（`heavy`、`over_natural_armor`、`retribution`）会让三个强化互相污染等级，已各自拆开
- 红物质 / 暗物质材料的 `mining_tier` 从 `minecraft:iron` 提升到 `minecraft:netherite`
- 删除 4 处对 `UpgradedNetheriteConfig` 的引用（该模组没有 1.21 版本，原代码在真实 gradle 环境下根本无法编译）

### 🎯 1.2.2 剩余内容补齐
- **5 个投射物强化**：折跃（`end_speed`）、火成（`igneous_projectile`）、沉着力量（`patient_power`）、光伏（`photovoltaic_projectile`）、锐如玻璃（`sharp_like_glass_projectile`）
- **3 个按维度生效的投射物强化**：流通（`circulation_projectile`，主世界加伤害、其它维度加速度）、炼狱（`purgatory_projectile`，下界加速度）、喜水（`hydrophilous_projectile`，水下持续加速）
- **钻石耐久**（`diamond_damage`）：护盾容量为耐久一半，带独立耐久条
- 上述强化的配方数据已从上游同步并转成 1.21 格式

### ❌ 按 1.21 兼容性剔除（无对应模组版本）
- 三个纹饰 mixin（`ArmorTrimRecipeMixin` / `TrimMixin` / `TooltipTrimMixin`）：全部依赖 `upgradedtrims` / `upgradedcore`，这两个模组没有 1.21.1 版本
- `WarPickGlobalEvent`：战镐的左键联动，依赖旧版 Forge capability 写法
- `ArrowDamageMixin`：需要精确改写 `AbstractArrow.onHitEntity` 的局部变量，写错会直接影响所有弹射物伤害，未启用
- `FilePackResources` + `gobber_trim` 内嵌资源包：1.21 需改用 `AddPackFindersEvent`，未做
- `PartSwappingMixin`（部件替换后同步材料强化）：类已移植，但未加入 `mixins.json`，需要实机验证后再启用

## 1.2.5a（NeoForge 1.21.1）

### 🔧 兼容性修复
- **修复与 More Resilient Tinkers（`more_resilient_tinkers`）共存时，自动修复特性会不断消耗工具最高耐久的问题**：
  该模组在 `ToolDamageUtil.repair` 的头部注入逻辑，每次修复武器或盔甲都会累加「最高耐久的 3~8% 加 10~25 点固定值」
  的永久耐久损失（记在持久化数据 `more_resilient_tinkers:max_durability_lost` 上，并在重建属性时扣减最高耐久）。
  该机制本意是让工作台修复有所代价，但「修复苔藓」每 5 tick 就会自动修复一次，于是最高耐久被持续扣光。
  现在自动修复会先记下修复前的累计值、修复后还原并重建属性，只抵消本次自动修复产生的损耗；
  工作台修复与使用磨损造成的损失保持不变，未安装该模组时行为完全不变。
- **同类问题一并处理**：除「修复苔藓」外，「雨后春笋」（含盔甲版本）、「冰冷」、「月之力量」的自动修复
  也统一走新增的 `library/ToolRepairHelper`，不再被上述磨损机制反复扣除最高耐久。

## 1.2.4a（NeoForge 1.21.1）

### 🔧 严重修复
- **修复在创造模式物品栏搜索物品时游戏崩溃的问题**：崩溃堆栈为 `Cannot invoke "LivingEntity.getEffect(...)" because "entity" is null`（`VibratingModifier` 第 58 行）。
  搜索界面渲染工具提示时是**没有玩家实体**的（`player == null`），而「振动」强化的提示逻辑在判空前就去读取玩家身上的状态效果，
  而匠魂的 `TinkerEffect.getAmplifier(entity, effect)` 内部不做空检查，于是直接空指针崩溃。
  现已改为**先判空再取加成**，并在加成计算函数内部做空实体保护（无实体时返回 0，不显示该提示）。
- **同类问题一并修复**：同为“读取实体状态效果计算加成”的强化在相同路径上也会崩溃，现已全部加固：
  「嫉妒（Envy）」「嗜血（Bloodthirsty）」「无懈可击（Impregnable）」的工具提示，以及「无懈可击」在无实体持有时
  计算耐久减免的路径（`onDamageTool` 的 `holder` 参数本身允许为 null）。

### 🧹 代码清理
- 删除移植过程中遗留的空判断与注释代码（`VibratingModifier` 中已无作用的 `if (arrow != null) {}`、
  `GlobalTravellerModifier` 末尾整段注释掉的旧版 `addTooltip` 实现）及无用的重复 import。

## 1.2.3a（NeoForge 1.21.1）

### 🔧 修复
- **修复「苔藓修复」强化耐久不实时显示的问题**：修复后重新写入数据组件，使客户端能实时同步修复状态（此前只有重新加载物品才更新）
- **修复弓箭蓄力准星框与实际蓄力不一致的问题**：HUD 改用实际蓄力时间（拉弓时写入的 drawtime），不再使用旧版公式，准星不再提前显示满蓄力；松手时机与实际威力一致，箭矢弹道随之恢复正常

## 1.2.2a（NeoForge 1.21.1）

### 🔧 严重修复
- **修复所有工具无法挖掘方块的问题**：晶洞模块（冰岛晶石/月光石）的注册类未被类加载触发，导致 12 个晶体方块未注册，`minecraft:mineable/pickaxe` 标签加载失败，进而使全部工具的挖掘方块表为空
- **修复手持弓箭蓄力时快捷栏变色的问题**：蓄力 HUD 修改渲染混合模式后未恢复，污染了后续 GUI 层渲染

### 🧹 跨模组依赖清理（不再强依赖其他模组）
- 为约 76 个引用 blue_skies / upgradednetherite / mna / twilightforest / projecte 的配方添加 `neoforge:mod_loaded` 条件，对应模组缺失时自动跳过，不再报错
- 删除 15 个引用不存在物品的孤儿配方/战利品表（sunstone、moonstone、prehnite、moonsteel、ichor 弹弓等）
- `tconstruct:wood_variants/planks|logs` 标签中 blue_skies 条目改为可选（`required: false`），blue_skies 缺失时不再导致标签加载失败
- 修正战利品表与配方中 `wheat_rod` 拼写错误为 `hard_wheat_rod`

### 💧 流体修复
- 修正熔化配方引用未注册流体的问题：`moltenwither` → `moltenwitherium`、`refinedquartz` → `moltenrefinedquartz`
- 全量核对 54 个流体，无其他缺失引用

### 🌐 翻译补全
- 补充硝石/滑石的矿石与矿物块中文名称（硝石矿石、深层硝石矿石、硝石块、滑石矿石、深层滑石矿石、滑石块）
- 补充强化「月光之力」（Moon Power）的中文名称、风味与描述
- 英文语言文件同步补全

## 1.2.1a（NeoForge 1.21.1）

### 🔧 修复
- 修复材料覆盖问题（mining_tier 等）
- 修复苔藓修复等强化在 1.21.1 中失效的问题（`max_level` 字段迁移）

## 1.2.0a（NeoForge 1.21.1）

### ✨ 新增
- 首个 1.21.1 NeoForge 移植版本：将 Tinkers Calibration 从 Minecraft 1.20.1（Forge）迁移至 NeoForge 1.21.1，
  强化（工具 / 盔甲）改写为匠魂 3.12.6 的 `Modifier` 钩子体系，配方、标签、材料与晶洞世界生成改为数据驱动，
  并同步整理中英文语言文件。
