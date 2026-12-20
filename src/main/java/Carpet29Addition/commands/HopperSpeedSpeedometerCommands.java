package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;
import carpet.utils.Messenger;
import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import static Carpet29Addition.RegistrationRules.hopperSpeedSpeedometer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

// 漏斗速测速器
// 测量一个机器的平均漏斗速；支持多个槽位并行测量，互不影响
// 指令：
//   /hopperSpeed start <槽位> <物品数量> ?<偏移量> -> 开启指定槽位的测量
//   /hopperSpeed finish <槽位> -> 完成指定槽位的测量，并播报平均漏斗倍速
//   /hopperSpeed stop <槽位> -> 强制停止指定槽位的测量，不计算平均漏斗倍速
//   /hopperSpeed list -> 列出所有正在进行的测量
// 公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间
public class HopperSpeedSpeedometerCommands implements CommandRegistrar
{
    public static final int SLOT_COUNT = 8;//槽位数量，槽位编号 0 ~ SLOT_COUNT-1

    //单个槽位的测量数据；capacity 为 0 表示该槽位空闲
    public static class Measurement
    {
        long capacity;//物品数量
        long startTick;//开始测量时的游戏刻
        long offset;//偏移量，单位 gt
        ResourceKey<Level> dimension;//开始测量时所在的维度
    }

    //全服共享一份测量数组，不同槽位互不影响
    private static final Measurement[] measurements = new Measurement[SLOT_COUNT];

    static
    {
        for (int i = 0; i < SLOT_COUNT; i++) measurements[i] = new Measurement();
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> hopperSpeedSpeedometerCommands = literal("hopperSpeed")
                .requires(Requires.booleanRulesAndOps(() -> hopperSpeedSpeedometer));
        // /hopperSpeed start <槽位> <物品数量> ?<偏移量>
        hopperSpeedSpeedometerCommands.then(literal("start")
                .then(argument("slot", integer(0, SLOT_COUNT - 1))//槽位
                        .then(argument("capacity", integer(1, 10000000))//限制物品数量为[1，1kw]
                                .executes(c -> start(c.getSource(), getInteger(c, "slot"), getInteger(c, "capacity"), 0))
                                .then(argument("offset", integer())//偏移量
                                        .executes(c -> start(c.getSource(), getInteger(c, "slot"), getInteger(c, "capacity"), getInteger(c, "offset")))))));
        // /hopperSpeed finish <槽位>
        hopperSpeedSpeedometerCommands.then(literal("finish")
                .then(argument("slot", integer(0, SLOT_COUNT - 1))
                        .executes(c -> finish(c.getSource(), getInteger(c, "slot")))));
        // /hopperSpeed stop <槽位>
        hopperSpeedSpeedometerCommands.then(literal("stop")
                .then(argument("slot", integer(0, SLOT_COUNT - 1))
                        .executes(c -> stop(c.getSource(), getInteger(c, "slot")))));
        // /hopperSpeed list
        hopperSpeedSpeedometerCommands.then(literal("list").executes(c -> list(c.getSource())));
        dispatcher.register(hopperSpeedSpeedometerCommands);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    //清空某个槽位的数据，表示该槽位空闲
    private static void clear(Measurement m)
    {
        m.capacity = 0;
        m.startTick = 0;
        m.offset = 0;
        m.dimension = null;
    }

    //开启测量
    public int start(CommandSourceStack c, int slot, int capacity, int offset)
    {
        Measurement m = measurements[slot];
        if (m.capacity != 0)//该槽位不为空，说明有测量正在进行
        {
            c.sendSuccess(() -> Messenger.c("y 槽位" + slot + "当前有正在进行的测量，请先完成或停止它！"), false);
            return 0;
        }
        m.capacity = capacity;
        m.offset = offset;
        m.startTick = c.getLevel().getGameTime();
        m.dimension = c.getLevel().dimension();
        c.sendSuccess(() -> Messenger.c("y 槽位" + slot + "：物品数量为" + capacity + "、游戏刻偏移量为" + offset + "的测量已开启"), false);
        return 1;
    }

    //完成测量并计算平均漏斗倍速
    public int finish(CommandSourceStack c, int slot)
    {
        Measurement m = measurements[slot];
        if (m.capacity == 0)
        {
            c.sendSuccess(() -> Messenger.c("r 槽位" + slot + "当前无正在进行中的测量！"), false);
            return 0;
        }
        //开始和结束不在同一维度，经过的时间没有意义，拒绝计算
        if (!m.dimension.equals(c.getLevel().dimension()))
        {
            c.sendSuccess(() -> Messenger.c("r 槽位" + slot + "的测量是在其他维度开启的，请回到开启时的维度再完成！"), false);
            return 0;
        }
        long duration = c.getLevel().getGameTime() - m.startTick;//获取经过的游戏刻数
        if (duration <= m.offset)
        {
            c.sendSuccess(() -> Messenger.c("r 测量时间不足，无法计算平均漏斗倍速！"), false);
            return 0;
        }
        //计算平均漏斗倍速。公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间
        double rate = (double) m.capacity / (duration - m.offset) * HopperBlockEntity.MOVE_ITEM_SPEED;
        double perSecond = rate * 20.0 / HopperBlockEntity.MOVE_ITEM_SPEED;//每秒产出物品数
        double perHour = rate * 72000.0 / HopperBlockEntity.MOVE_ITEM_SPEED;//每小时产出物品数
        String rateStr = String.format("%.2f", rate);
        String perSecondStr = String.format("%.2f", perSecond);
        String perHourStr = String.format("%.0f", perHour);
        clear(m);//将槽位清空，表示测量已完成
        c.sendSuccess(() -> Messenger.c("y 槽位" + slot + "测量已完成"), false);
        c.sendSuccess(() -> Messenger.c(" 当前机器的平均漏斗倍速", "g :", "c " + rateStr + " 倍"), false);
        c.sendSuccess(() -> Messenger.c(" 产出速度", "g :", "c " + perSecondStr + " 个/s", "g ,", "c " + perHourStr + " 个/h"), false);
        return 1;
    }

    //强制停止测量，不计算平均漏斗倍速
    public int stop(CommandSourceStack c, int slot)
    {
        Measurement m = measurements[slot];
        if (m.capacity == 0)
        {
            c.sendSuccess(() -> Messenger.c("r 槽位" + slot + "当前无正在进行中的测量！"), false);
            return 0;
        }
        clear(m);//将槽位清空，表示测量已停止
        c.sendSuccess(() -> Messenger.c("y 槽位" + slot + "的测量已停止！"), false);
        return 1;
    }

    //列出所有正在进行的测量
    public int list(CommandSourceStack c)
    {
        boolean any = false;
        long now = c.getLevel().getGameTime();
        for (int i = 0; i < SLOT_COUNT; i++)
        {
            Measurement m = measurements[i];
            if (m.capacity == 0) continue;
            any = true;
            final int slot = i;
            final long capacity = m.capacity;
            final long offset = m.offset;
            final long elapsed = now - m.startTick;
            final boolean sameDimension = m.dimension.equals(c.getLevel().dimension());
            c.sendSuccess(() -> Messenger.c("y 槽位" + slot + "：数量 " + capacity + "，已运行 " + elapsed + "gt，偏移量 " + offset + (sameDimension ? "" : "（其他维度）")), false);
        }
        if (!any)
        {
            c.sendSuccess(() -> Messenger.c("y 当前没有进行中的测量"), false);
            return 0;
        }
        return 1;
    }
}
