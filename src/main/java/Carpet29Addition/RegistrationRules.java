package Carpet29Addition;


import carpet.CarpetServer;
import carpet.api.settings.*;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

import java.util.Objects;

import static carpet.api.settings.RuleCategory.*;

public class RegistrationRules
{
    //新建规则分类，记得去语言文件添加翻译键
    //翻译键格式："carpet.category.分类名"，分类名即下面等于号后面的字符串，没有不会报错但是没法翻译
    public static final String STORAGE_TECH = "StorageTech";// 储电分类
    public static final String CALCULATOR = "Calculator";// 计算器分类

    //规则设置，记得为每个规则添加.name、.desc、.extra.x（可选）翻译键
    //没有name和desc会报错no language key provided！！
    //extra. 后面的数字区别行，虽然支持换行符\n，但是这样看着清爽些（不过我还是用了换行符）

    //所有控制配方开关的规则都要带这个验证器
    private static class ReloadRecipeOnChange extends Validator<Boolean>
    {
        @Override
        public Boolean validate(CommandSourceStack source, CarpetRule<Boolean> rule, Boolean newValue, String userInput)
        {
            MinecraftServer server = CarpetServer.minecraft_server;
            //1. server为null：启动阶段从carpet.conf读规则值，服务器还没启动
            //2. !isRunning()：服务器还在初始化，此时reload会出问题
            //3. source为null：静默加载配置，不是玩家或命令触发的改动
            if (server != null && server.isRunning() && source != null)
            {
                //这里得到的值是更改前的值，所以要取反表示修改后的值
                if (!newValue.equals(rule.value()))
                {
                    CommandSourceStack commandSourceStack = server.createCommandSourceStack();
                    server.getCommands().performPrefixedCommand(Objects.requireNonNull(commandSourceStack), "reload");
                }
            }
            return newValue;//原样返回 = 接受这个新值
        }
    }

    //金锭效率计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "gold_amount_calculator_for_piglin"
         )
    public static boolean goldAmountCalculatorForPiglin = true; // 默认开启

    //猪灵交易效率计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "piglin_trade_efficiency_calculator"
         )
    public static boolean piglinTradeEfficiencyCalculator = true; // 默认开启

    //容器进脏报警器
    @Rule(categories = {"29", STORAGE_TECH, CREATIVE})
    public static boolean itemAlarmForContainer = false; // 默认关闭

    //打包机数量计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "box_loader_amount_calculator"
         )
    public static boolean boxLoaderAmountCalculator = true;

    //漏斗计数器计算打包机数量
    @Rule(categories = {"29", STORAGE_TECH, CREATIVE, FEATURE})
    public static boolean hopperCounterCalculateBoxLoader = false;

    //铲子右键土径变成泥土
    @Rule(categories = {"29", SURVIVAL, FEATURE})
    public static boolean shovelRightClickToDirt = false;

    //右键切换珊瑚类死活
    @Rule(categories = {"29", CREATIVE, FEATURE})
    public static boolean switchBetweenLiveAndDeadCorals = false;

    //右键切换珊瑚类死活报警器
    @Rule(categories = {"29", CREATIVE, FEATURE})
    public static boolean switchBetweenLiveAndDeadCoralsAlarm = true;

    //输入间隔遍历器
    @Rule(categories = {"29", CREATIVE, FEATURE, STORAGE_TECH})
    public static boolean inputIntervalIterator = false;

    //雪傀儡免疫融化
    @Rule(categories = {"29", FEATURE})
    public static boolean snowGolemImmuneMelting = false;

    //容器容量计算器
    @Rule(categories = {"29", STORAGE_TECH, CALCULATOR})
    public static boolean containerCapacityCalculator = true;

    //TNT不会被其他TNT引燃
    @Rule(categories = {"29", FEATURE})
    public static boolean tntImmuneToOtherTntIgnition = false;

    //幻翼忽略玩家
    @Rule(categories = {"29", FEATURE})
    public static boolean phantomIgnorePlayer = false;

    //漏斗计数器统计潜影盒类型
    @Rule(categories = {"29", FEATURE, STORAGE_TECH})
    public static boolean hopperCounterParseBoxType = false;

    //安全的TNT硫方怪
    //? if >=26.2{
    /*@Rule(categories = {"29", FEATURE})
    public static boolean safeTntSulfurCube = false;
    *///?}
    //诸葛连弩
    @Rule(categories = {"29", FEATURE})
    public static boolean ZhugeCrossbow = false;

    //宝库无冷却
    @Rule(categories = {"29", FEATURE})
    public static boolean vaultNoCooldown = false;

    //开启宝库不消耗钥匙
    @Rule(categories = {"29", FEATURE})
    public static boolean noTrialKeyConsumption = false;

    //无害的掠夺者
    @Rule(categories = {"29", FEATURE})
    public static boolean harmlessPillagers = false;

    //假人默认游戏模式
    @Rule(
            categories = {"29", FEATURE},
            options ={"false","survival","creative","adventure","spectator"}
            //默认严格模式，strict = false时才是建议项
         )
    public static String botGameMode = "false";

    //大宗物品计数器
    @Rule(categories = {"29", STORAGE_TECH})
    public static boolean bulkItemCounter = true;

    //漏斗速测速器
    @Rule(categories = {"29", STORAGE_TECH, CALCULATOR})
    public static boolean hopperSpeedSpeedometer = true;

    //斧头告示牌去蜡
    @Rule(categories = {"29", FEATURE})
    public static boolean axeRemoveWaxFromSign = false;

    //斧头告示牌去蜡消耗耐久
    @Rule(categories = {"29", FEATURE})
    public static boolean axeRemoveWaxFromSignConsumesDurability = true;

    //发射器使用打火石失败不消耗耐久
    //? if >=26.2 <26.4{
    /*@Rule(categories = {"29", BUGFIX})
    public static boolean dispenserFlintAndSteelFailKeepDurability = true;
    *///?}

    //荧石粉点亮告示牌
    @Rule(categories = {"29", FEATURE})
    public static boolean glowstoneLightUpSigns = false;

    /*
     * 要新建开关自定义配方的规则，除了完善规则、翻译键还有自定义的合成配方之外还需要
     * 1.先判断配方是否有序，然后往往GatedShapedRecipe类或者GatedShapelessRecipe类里的gateOpen方法里加入
     * if ("规则名".equals(gate)) return RegistrationRules.规则名;
     * 2.给规则加上validators = {ReloadRecipeOnChange.class}
     * 3.合成配方的json文件里要带上"gate" : "规则名",
     */
    //可拆解冰块
    @Rule(
            categories = {"29", FEATURE},
            validators = {ReloadRecipeOnChange.class}
         )
    public static boolean iceBreakdown = false;

    //有用的树脂团
    @Rule(
            categories = {"29", FEATURE},
            validators = {ReloadRecipeOnChange.class}
         )
    public static boolean usefulResinClump = false;
    //? if>=26.4{
    /*//冰锥合成冰块
    @Rule(
            categories = {"29", FEATURE},
            validators = {ReloadRecipeOnChange.class}
         )
    public static boolean iciclesCraftIntoIce = false;

    //冰锥合成冰晶
    @Rule(
            categories = {"29", FEATURE},
            validators = {ReloadRecipeOnChange.class}
         )
    public static boolean iciclesCraftIntoIceCrystal = false;
    *///?}

    //禁用首领僵尸
    @Rule(categories = {"29", FEATURE})
    public static boolean disableLeaderZombie = false;

    //雪人发射冰球
    //? if >=26.4{
    /*@Rule(categories = {"29", FEATURE})
    public static boolean snowGolemShootIceBalls = false;
    *///?}

    //投影堆叠粘贴
    @Rule(categories = {"29", FEATURE, CREATIVE, CLIENT})
    public static boolean litematicaPasteStackably = false;
}