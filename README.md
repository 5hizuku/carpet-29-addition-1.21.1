<!--suppress MarkdownUnresolvedLinkLabel -->
# Carpet 29 Addition 
## 简介
29的一些妙妙工具，尤其为储电添加了一些实用的工具

> **1.21.1 移植版**：本仓库基于上游 [Cupperum29/carpet-29-addition](https://github.com/Cupperum29/carpet-29-addition) 的提交 `f986215`，适配 Minecraft 1.21.1（Fabric Loader 0.17.2 / Fabric API 0.116.12 / Carpet 1.21-1.4.147）。
> 构建：`gradle :1.21.1:build`（或 `gradlew build`），产物位于 `versions/1.21.1/build/libs/`。

## 内容
### 指令
- `/explainPermissionLevel` \
  解释了5种权限等级的意义，用于玩家让玩家看到规则的`0`、`1`、`2`、`3`、`4`等级时迅速了解其区别
<img width="1322" height="361" alt="image" src="https://github.com/user-attachments/assets/02778cb9-1810-4439-a507-b628e680be1e" />

### 地毯规则
**Ctrl+F可在网页内搜索**
#### 分类
新增了分类
- `29`
- `储电`
- `计算器`
#### 规则（本模组中划入`实验性`分类的规则表示代码不完整，可能功能不全、完全无法使用或导致性能问题）
- **金锭效率计算器（goldAmountCalculatorForPiglin）**
  - 分类：`29`、`储电`、`计算器`、`Scarpet脚本语言`
  - 默认值：`开启（true）`
  - 脚本名：`gold_amount_calculator_for_piglin.sc`
  - 功能：
    - 根据投掷器/合成器数量计算其能供给的猪灵的数量
    - 根据猪灵的数量计算所需的投掷器/合成器数量
  - 指令：
    - `/gold_amount_calculator_for_piglin dropper <投掷器数量>` -> 根据投掷器数量计算其能供给的猪灵的数量
    - `/gold_amount_calculator_for_piglin crafter <合成器数量>` -> 根据合成器数量计算其能供给的猪灵的数量
    - `/gold_amount_calculator_for_piglin piglin <猪灵数量>` -> 根据猪灵的数量计算所需的投掷器/合成器数量
- **猪灵交易效率计算器（piglinTradeEfficiencyCalculator）**
  - 分类：`29`、`储电`、`计算器`、`Scarpet脚本语言`
  - 默认值：`开启（true）`
  - 脚本名：`piglin_trade_efficiency_calculator.sc`
  - 功能：自动检测游戏版本并区分1.21.6+和1.21.6-，根据猪灵数量计算每种产物的效率，单独或成表输出
  - 指令：
    - /piglin_trade_efficiency_calculator <猪灵数量> -> 成表输出各个物品的交易效率
    - /piglin_trade_efficiency_calculator <猪灵数量> <物品> -> 单独输出单独输出指定物品的交易效率
  - 注意事项：1.21.6多了个失水恶魂，导致其他物品的期望发生了变化，本计算器进行了区分，因此支持1.21.6以后的版本
- **容器进脏报警器（itemAlarmForContainer）**
  - 分类：`29`、`储电`、`创造`
  - 默认值：`关闭（false）`
  - 功能：容器中的某个物品达到特定条件即向设置者报警；警报触发或容器失效后自动结束
  - 指令：
    - 黑名单模式：`/itemAlarmForContainer blacklist <方块坐标> <物品>` -> 容器进入指定的物品即报警
    - 白名单模式：`/itemAlarmForContainer whitelist <方块坐标> <物品>` -> 容器进入非指定的物品即报警
    - 数量检测模式：容器中某个物品数量达到特定条件即报警
      - 大于：`/itemAlarmForContainer greater <方块坐标> <物品> <数量>` -> 容器内指定物品总数大于指定数量即报警
      - 小于：`/itemAlarmForContainer less <方块坐标> <物品> <数量>` -> 小于指定数量即报警
      - 等于：`/itemAlarmForContainer equal <方块坐标> <物品> <数量>` -> 等于指定数量即报警
      - 不等于：`/itemAlarmForContainer notEqual <方块坐标> <物品> <数量>` -> 不等于指定数量即报警
    - 检测周期
      - 修改周期：`/itemAlarmForContainer cycle <tick>` -> 将检测周期修改为指定值，单位gt
      - 获取当前周期：`/itemAlarmForContainer cycle` -> 获取当前检测周期
    - 查看状态：`/itemAlarmForContainer list` -> 显示当前警报的坐标、模式、物品、阈值与周期
    - 停止警报：`/itemAlarmForContainer stop` -> 立即停止并移除当前警报
  - 注意：每个玩家同时只能设置一个警报，对同一玩家再次设置会覆盖旧警报
- **打包机数量计算器（boxLoaderAmountCalculator）**
  - 分类：`29`、`储电`、`计算器`、`Scarpet脚本语言`
  - 默认值：`开启（true）`
  - 脚本名：`box_loader_amount_calculator.sc`
  - 功能：
    - 根据物品的效率（单位：个/h）算出所需的打包机的倍速（尽量取大）和打包机数量
    - 根据物品的效率和打包机的倍速算出所需的打包机数量
  - 指令：
    - `/box_loader_amount_calculator <物品效率>` -> 根据物品的效率算出所需的打包机的倍速和打包机数量
    - `/box_loader_amount_calculator <物品效率> <打包机倍速>` -> 根据物品的效率和打包机倍速算出所需的打包机数量
- **漏斗计数器计算打包机数量（hopperCounterCalculateBoxLoader）**
  - 分类：`29`、`储电`、`创造`、`特性`
  - 默认值：`关闭（false）`
  - 功能：为漏斗计数器每种物品的效率后添加需要多少个指定倍速的打包机
  - 指令：
    - `/counter <打包机倍速>` -> 列出所有颜色羊毛的漏斗计数器的效率列表和每种物品所需的指定的打包机数量
    - `/counter <羊毛颜色> <打包机倍速>` -> 列出指定颜色羊毛的漏斗计数器的效率列表和每种物品所需的指定的打包机数量
   <img width="1204" height="720" alt="image" src="https://github.com/user-attachments/assets/e6160e24-96ca-469d-a489-08e7e17e479f" />
   
- **铲子右键土径变成泥土（shovelRightClickToDirt）**
  - 分类：`29`、`生存`、`特性`
  - 默认值：`关闭（false）`
  - 功能：在生存模式，铲子对着土径右键可将其变回泥土（连点刷使用量警告）
- **右键切换珊瑚类死活（switchBetweenLiveAndDeadCorals）**
  - 分类：`29`、`创造`、`特性`
  - 默认值：`关闭（false）`
  - 功能：在创造模式中，空手右键珊瑚类（珊瑚、珊瑚扇、珊瑚块）可切换死活，并且切换过来的活珊瑚不会失活
- **右键切换珊瑚类死活报警器（switchBetweenLiveAndDeadCoralsAlarm）**
  - 分类：`29`、`创造`、`特性`
  - 默认值：`开启（true）`
  - 功能：提示玩家被转换的珊瑚的坐标和转换前的珊瑚和转换后的珊瑚，并提供两个用于快速定位的按钮，并播放音效加强提醒
<img width="948" height="335" alt="image" src="https://github.com/user-attachments/assets/6e1eb6a5-f3a1-4f06-8432-884011cb4061" />

- **坚韧的雪傀儡（snowGolemImmuneMelting）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：雪傀儡在恶地、沙漠、热带草原以及它们的变种等生物群系、下界、水中和雨中不会受伤
- **输入间隔遍历器（inputIntervalIterator）**
  - 分类：`29`、`特性`、`储电`
  - 默认值：`关闭（false）`
  - 功能：遍历假人右键[n,m]gt所有的间隔p次，可随时查询遍历进度和终止遍历
  - 指令：
    - `/inputIntervalIterator fakePlayerUse <假人名> <beginInterval> <endInterval> <useTimes>` -> 假人右键间隔遍历[beginInterval,endInterval]，每个间隔遍历useTimes次
    - `/inputIntervalIterator fakePlayerUse stop ?<假人名>` -> 停止所有假人右键间隔遍历，有假人名则只停止该假人的遍历进度
    - `/inputIntervalIterator fakePlayerUse status ?<假人名>` -> 查询所有假人右键间隔遍历进度，有假人名则只查询该假人的遍历进度\
  *命令方块仅可使用stop和status指令，创建遍历需要op玩家权限*
- **容器容量计算器（containerCapacityCalculator）**
  - 分类：`29`、`储电`、`计算器`
  - 默认值：`开启（true）`
  - 功能：计算指定范围内所有容器的容量总和
  - 指令：
    - `/containerCapacityCalculator <角点1> <角点2> ?<堆叠数量> ?shulker` -> 计算指定范围内的容器容量总和
    - `/containerCapacityCalculator litematica ?<堆叠数量> ?shulker` -> 计算投影选框范围内容器容量总和
    - `/containerCapacityCalculator <角点1> <角点2> item <物品> ?shulker` -> 按该物品的最大堆叠数计算容量，并追加折合的满潜影盒数量与余量
    - `/containerCapacityCalculator litematica item <物品> ?shulker` -> 同上，范围取投影选区\
      有stack_size则按照指定堆叠数量的物品计算，默认堆叠数量为64\
      有shulker则计算能装多少盒装物品（由于无法盒套盒，因此不考虑盒子中的盒装物品），无则计算能装多少散货
- **TNT不会被其他TNT引燃（tntImmuneToOtherTntIgnition）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启规则后，TNT不会引燃其他TNT，但是仍然会被炸没
- **幻翼忽略玩家（phantomIgnorePlayer）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启规则后，幻翼不会攻击玩家，只会攻击生存模式的假人
- **漏斗计数器统计潜影盒类型（hopperCounterParseBoxType）**
  - 分类：`29`、`特性`、`储电`
  - 默认值：`关闭（false）`
  - 功能：开启规则后，漏斗计数器会统计空盒、不满盒、满盒、纯盒、杂盒的数量以及盒子的总数
  - 指令：
    - `/counterBox` -> 列出所有颜色的漏斗计数器里的盒子类型以及数量
    - `/counterBox <羊毛颜色>` -> 列出指定颜色的漏斗计数器里的盒子类型以及数量
    - `/counterBox reset` -> 重置所有漏斗计数器的盒子类型数量
    - `/counterBox reset <羊毛颜色>` -> 重置指定颜色的漏斗计数器的盒子类型数量\
  注意：/counter reset并不能重置盒子类型解析的计数，它只能由/counterBox reset来重置
- **安全的TNT硫方怪（safeTntSulfurCube）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：TNT硫方怪不会被岩浆块、带岩浆块的硫方怪、火焰引爆，但仍然会被打火石直接点燃
- **诸葛连弩（ZhugeCrossbow）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：弩的蓄力时间缩短为0
- **宝库无冷却（vaultNoCooldown）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：删去宝库的对玩家的冷却和自身的动画冷却\
  弹出物品分为5波，每波都至少需要1gt，因此仍然有5gt的冷却，再加上unlocking阶段的1gt，总共6gt\
  搭配IGNY拓展的”瞬间宝库生成战利品“规则,可真正实现无冷却
- **开启宝库不消耗钥匙（noTrialKeyConsumption）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启宝库不会消耗钥匙
- **无害的掠夺者**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：掠夺者生成时不会携带弩
- **假人默认游戏模式**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，假人的默认游戏模式将由本规则指定
- **大宗物品计数器（bulkItemCounter）**
  - 分类：`29`、`储电`
  - 默认值：`开启（true）`
  - 功能：开启后，大宗物品计数器会统计指定范围内所有物品的数量
  - 指令：
    - `/counterContainers <角点1> <角点2> ?shulker ?listAll` -> 获取范围内容器的物品的总数和类型数
      - ?shulker：是否只统计容器中的盒子中的物品
      - ?listAll：是否列出前32项物品
    - `/counterContainers litematica ?shulker ?listAll` -> 使用投影的选区来统计
- **漏斗速测速器（hopperSpeedSpeedometer）**
  - 分类：`29`、`储电`、`计算器`
  - 默认值：`开启（true）`
  - 功能：测量机器的平均漏斗倍速（建议搭配命令方块使用），支持 0~7 共 8 个槽位同时独立测量
  - 指令：
    - `/hopperSpeed start <槽位> <物品数量> ?<偏移量>` -> 开启指定槽位的测量（在机器启动时使用该指令）
      - 槽位：0~7，不同槽位互不影响
      - 物品数量：机器要处理的物品的总数，可以通过`/counterContainers`获取
      - 偏移量：测量的偏移量，通常为机器处理完所有物品到机器完全停机的所需的游戏刻数，不填默认0，单位为gt
    - `/hopperSpeed finish <槽位>` -> 完成指定槽位的测量，并播报平均漏斗倍速、个/s、个/h（在机器处理完所有物品或完全停机时使用该指令）
    - `/hopperSpeed stop <槽位>` -> 立即终止指定槽位的测量，不得出漏斗倍速
    - `/hopperSpeed list` -> 列出所有正在进行的测量
  - 注意：开始与完成需在同一维度；同一槽位需先 finish 或 stop 才能再次 start
- **斧头告示牌去蜡（axeRemoveWaxFromSign）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，斧头右键可以去除告示牌上的蜡
- **斧头告示牌去蜡消耗耐久（axeRemoveWaxFromSignConsumesDurability）**
  - 分类：`29`、`特性`
  - 默认值：`开启（true）`
  - 功能：开启后，斧头右键去除告示牌上的蜡时，会消耗斧头的耐久
- **发射器使用打火石失败不消耗耐久（dispenserFlintAndSteelFailKeepDurability）**
  - 分类：`29`、`漏洞修复`
  - 默认值：`开启（true）`
  - 功能：修复26.2~26.3中发射器使用打火石失败时，会消耗打火石耐久的问题[（MC-312654）](https://bugs.mojang.com/browse/MC/issues/MC-312654)
- **荧石粉点亮告示牌（glowstoneLightUpSigns）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：荧石粉能像荧光墨囊一样高亮告示牌中的文字
- **可拆解冰块（iceBreakdown）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，1个浮冰可以合成9个冰块，1个蓝冰可以合成9个浮冰
- **有用的树脂团（usefulResinClump）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，1个树脂团和1个粘液球可以合成2个粘液球
- **冰锥合成冰块（iciclesCraftIntoIce）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，4个冰锥可以合成1个冰块，与滴水石锥一致
- **冰锥合成冰晶（iciclesCraftIntoIceCrystal）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，2个冰锥可以合成1个冰晶
- **禁用首领僵尸（disableLeaderZombie）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：开启后，首领僵尸不会生成
- **雪人发射冰球（snowGolemShootIceBalls）**
  - 分类：`29`、`特性`
  - 默认值：`关闭（false）`
  - 功能：雪人不发射雪球，而发射冰球
- **投影堆叠粘贴**
  - 分类：`29`、`特性`、`创造`、`客户端`
  - 默认值：`关闭（false）`
  - 功能：启用该规则后，允许堆叠粘贴投影
  - 指令：
    - `/stackAndPasteScheme <堆叠次数> <步数>` -> 粘贴当前选中的投影，而后在玩家的朝向上按一定步数堆叠指定次数，因此一共会粘贴堆叠次数+1次
    - `/stackAndPasteScheme <堆叠次数>` -> 粘贴当前选中的投影，而后在玩家的朝向上堆叠指定次数，投影会互相紧贴
  - 注意：粘贴后需自行删除指令创建的放置
### 记录器
- `/log counterBox <羊毛颜色>` -> 在tab栏显示指定颜色的漏斗计数器里的盒子类型以及数量，默认为白色
### 闪烁标语
添加了150+条梗闪烁标语，涵盖动漫梗、古诗词经典、游戏梗、影视名场面、网络热梗等诸多领域
