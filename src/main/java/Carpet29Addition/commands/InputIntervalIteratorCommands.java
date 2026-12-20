package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.PlayerEntityType;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.commands.validators.Suggestion;
import Carpet29Addition.utils.CommandRegistrar;
import Carpet29Addition.utils.rules.InputIntervalIteratorInterface;

import carpet.patches.EntityPlayerMPFake;
import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.StringArgumentType.word;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.StringArgument.word;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import static Carpet29Addition.RegistrationRules.inputIntervalIterator;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4{
import static net.minecraft.commands.SharedSuggestionProvider.suggest;
 //?}else{
/*import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.suggestions.SuggestionProviders.serverOnly;
*///?}

/*
 * 注册指令
 * 两个模式：
 * 1.控制假人模式：
 *   控制指定的假人右键间隔遍历[begin,end]gt，每个间隔的右键次数可调整，不可调遍历步数
 *   例如[4,100]gt，每个间隔的右键次数为10次，那假人会以4gt间隔右键10次，然后5gt间隔右键10次，直至100gt间隔右键10次结束
 *   /inputIntervalIterator fakePlayerUse <fakePlayer> <beginInterval> <endInterval> <useTimes>
 * 2.生成掉落物模式：
 *   生成掉落物，生成间隔遍历[begin,end]gt，每个间隔的生成次数可调整，每次生成的掉落物数量可调整
 *   /inputIntervalIterator summonItem <item> <beginInterval> <endInterval> <summonTimes> <itemCount>
 * 两个模式的遍历都以n n n n+1 n+1 n+1 n+2 ... 为遍历序列
 */
public class InputIntervalIteratorCommands implements CommandRegistrar
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        //inputIntervalIterator
        LiteralArgumentBuilder<CommandSourceStack> inputIntervalIteratorCommand = literal("inputIntervalIterator")
                .requires(Requires.booleanRulesAndOps(() -> inputIntervalIterator));
        //  /inputIntervalIterator fakePlayerUse 系列指令
        inputIntervalIteratorCommand.then
                (
                literal("fakePlayerUse") //假人右键遍历模式（指令只负责传行为数据不负责遍历右键，因为这里没有tick方法）
//                        .requires(Requires::opCanUse)//启动遍历只允许玩家：命令方块/控制台的 source 执行完即失效，跨刻的完成播报会丢
                        .then(
                                argument("fakePlayer", word())
                                .suggests(fakePlayerSuggester())//限定为非shadow假人，不要玩家
                                .then(argument("beginInterval", integer(4))//开始间隔最小值为4gt，侦测器最小周期是4gt，小于这个周期也没用
                                        .then(argument("endInterval", integer(4))//结束间隔最小值为4gt，需大于等于开始间隔
                                                .then(argument("useTimes", integer(1))//点击次数最小值为1次，为0无意义
                                                        .executes(c
                                                                -> iterateFakePlayerUse
                                                                        (
                                                                                c.getSource(),
                                                                                c.getArgument("fakePlayer", String.class),
                                                                                c.getArgument("beginInterval", Integer.class),
                                                                                c.getArgument("endInterval", Integer.class),
                                                                                c.getArgument("useTimes", Integer.class)
                                                                        )
                                                                 )
                                                     )
                                              )
                                     )

                            )
                             .then(literal("status")
                                     .executes(c -> listAll(c.getSource()))
                                     .then(argument("fakePlayer", word())
                                            .suggests(fakePlayerSuggester())
                                             .executes(c
                                                     -> broadcastProgress(c.getSource(), c.getArgument("fakePlayer", String.class))
                                                      )
                                     )
                                  )
                             .then(literal("stop")//无参数时停止所有假人的遍历
                                     .executes(c -> stopAll(c.getSource()))
                                     .then(argument("fakePlayer", word())
                                            .suggests(fakePlayerSuggester())
                                             .executes(c
                                                     -> stopIterator(c.getSource(), c.getArgument("fakePlayer", String.class))
                                                      )
                                          )
                                   )
                );
        dispatcher.register(inputIntervalIteratorCommand);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    //假人建议列表的 SuggestionProvider（26.4 用 serverOnly 包装成标准类型）
    //? if < 26.4{
    private static SuggestionProvider<CommandSourceStack> fakePlayerSuggester()
    {
        return (c, b) -> suggest(Suggestion.getFakePlayerSuggestions(c.getSource().getServer()), b);
    }
    //?}else{
    /*private static SuggestionProvider<CommandSourceStack> fakePlayerSuggester()
    {
        return serverOnly((server, c, b) -> suggest(Suggestion.getFakePlayerSuggestions(server), b));
    }
    *///?}
    //key为fake人名，value为遍历数据，表示目前正在进行的遍历，用于status指令无指定玩家时输出所有目前正在进行的任务
    Map<String, double[]> traversedDataMap = new TreeMap<>();//数组为{beginInterval, endInterval, useTimes, progress}，progress∈[0,1]
    private int listAll(CommandSourceStack source)
    {
        if(!Requires.checkCreative(source)) { Messenger.m(source, "r 仅创造模式可用！"); return 0; }
        List<ServerPlayer> iterating = new ArrayList<>();
        for(ServerPlayer player : source.getServer().getPlayerList().getPlayers())//遍历所有在线玩家
        {
            if(!(player instanceof EntityPlayerMPFake)) continue;//真玩家不碰
            if(!((InputIntervalIteratorInterface) player).carpet_29_addition$isIterating()) continue;//只列正在跑的
            iterating.add(player);
        }
        List<Component> lines = new ArrayList<>();
        if(iterating.isEmpty())
        {
            lines.add(Messenger.c("r 当前没有假人正在遍历！"));
            sendLines(source, lines);
            return 0;
        }
        lines.add(Messenger.c("l 当前正在进行的遍历任务："));
        for(ServerPlayer player : iterating)
        {
            String name = player.getName().getString();
            //进度必须实时向假人查询，map 里的旧值只在执行过 status 时才会更新
            double progress = ((InputIntervalIteratorInterface) player).carpet_29_addition$getProgress();
            double[] data = traversedDataMap.get(name);
            String range = data == null ? "" : "[" + (int)data[0] + ", " + (int)data[1] + "]gt，遍历" + (int)data[2] + "次，";
            lines.add(Messenger.c("w 假人 " + name, "g ：", "w " + range,
                    "w " + String.format(Locale.ROOT, "%.2f%%", progress * 100)));//小数转百分数
        }
        sendLines(source, lines);
        return 1;
    }

    private int stopAll(CommandSourceStack source)
    {
        if(!Requires.checkCreative(source)) { Messenger.m(source, "r 仅创造模式可用！"); return 0; }
        List<String> stopped = new ArrayList<>();

        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers())  // 遍历所有在线玩家
        {
            if(!(player instanceof EntityPlayerMPFake)) continue;                     // 真玩家不碰
            InputIntervalIteratorInterface it = (InputIntervalIteratorInterface) player;
            if(!it.carpet_29_addition$isIterating()) continue;                         // 只处理真在跑的

            it.carpet_29_addition$stopIterator(source, false);                        // 静默停止
            stopped.add("假人 " + player.getName().getString());                       // 记录名字用于汇总，统一带"假人"前缀
            traversedDataMap.remove(player.getName().getString());                    // 顺手清理旁路记录
        }
        List<Component> lines = new ArrayList<>();
        if(stopped.isEmpty())
        {
            lines.add(Messenger.c("r 当前没有假人正在遍历"));
            sendLines(source, lines);
            return 0;
        }
        lines.add(Messenger.c("l 已停止 " + stopped.size() + " 个假人的遍历：", "w " + String.join("、", stopped)));
        sendLines(source, lines);
        return 1;
    }

    private int broadcastProgress(CommandSourceStack source, String fakePlayerName)
    {
        if(!Requires.checkCreative(source)) { Messenger.m(source, "r 仅创造模式可用！"); return 0; }
        ServerPlayer player = PlayerEntityType.getPlayer(source.getServer().getPlayerList(), fakePlayerName);//遍历状态挂在假人身上，所以要查的是假人，不是执行指令的玩家
        if(!PlayerEntityType.isPlayerEntityExist(source, fakePlayerName))return 0;
        if(!(player instanceof EntityPlayerMPFake))
        {
            sendLines(source, List.of(Messenger.c("rb 假人 " + fakePlayerName , "r 不是假人，请重新输入！")));
            return 0;
        }
        double progress = ((InputIntervalIteratorInterface) player).broadcast_29_addition$progress(source, false);//status 只回执给执行指令的玩家
        double[] data = traversedDataMap.get(fakePlayerName);
        if(data != null) data[3] = progress;//没启动过遍历的假人没有记录，避免空指针
        return 1;
    }
    //停止指定假人的遍历
    private int stopIterator(CommandSourceStack source, String fakePlayerName)
    {
        if(!Requires.checkCreative(source)) { Messenger.m(source, "r 仅创造模式可用！"); return 0; }
        ServerPlayer player = PlayerEntityType.getPlayer(source.getServer().getPlayerList(), fakePlayerName);
        //判断目标是否存在
        if(!PlayerEntityType.isPlayerEntityExist(source, fakePlayerName))return 0;
        if(!(player instanceof EntityPlayerMPFake))
        {
            sendLines(source, List.of(Messenger.c("rb 假人 " + fakePlayerName , "r 不是假人，请重新输入！")));
            return 0;
        }
        if(!PlayerEntityType.isFakePlayerExceptShadow(source, fakePlayerName))return 0;
        ((InputIntervalIteratorInterface) player).carpet_29_addition$stopIterator(source, true);//单假人停止需要播报，命令方块才能看到输出
        traversedDataMap.remove(fakePlayerName);
        return 1;
    }
    //消息统一出口：
    //玩家来源逐行发送，聊天栏里仍是多行；
    //命令方块/控制台来源合并成一条消息——它们每次 sendSystemMessage 都会覆盖"上一次输出"，
    //逐行发只会留下最后一行
    private static void sendLines(CommandSourceStack source, List<Component> lines)
    {
        if(lines.isEmpty()) return;
        if(source.getPlayer() != null)
        {
            for(Component line : lines) source.sendSystemMessage(line);
            return;
        }
        MutableComponent merged = Component.empty();
        for(int i = 0; i < lines.size(); i++)
        {
            if(i > 0) merged.append(Component.literal(" | "));
            merged.append(lines.get(i));
        }
        source.sendSystemMessage(merged);
    }
    //假人右键模式
    public int iterateFakePlayerUse(CommandSourceStack source, String fakePlayerName, int beginInterval, int endInterval, int useTimes)
    {
        if(!Requires.checkCreative(source)) { Messenger.m(source, "r 仅创造模式可用！"); return 0; }
        ServerPlayer fakePlayerEntity = PlayerEntityType.getPlayer(source.getServer().getPlayerList(), fakePlayerName);
        //限制开始间隔必须小于结束间隔，否则没有意义（先判断遍历的间隔是否合法，这样在如果不合法了可以少创建一个变量）
        if(beginInterval > endInterval)
        {
            Messenger.m(source, "r 末尾间隔不等小于初始间隔，请重新输入！");
            return 0;
        }
        //判断目标是否存在
        if(!PlayerEntityType.isPlayerEntityExist(source, fakePlayerName))return 0;
        //判断目标是否为非假人
        if(!(fakePlayerEntity instanceof EntityPlayerMPFake fake))
        {
            Messenger.m(source, "rb 假人 " + fakePlayerName , "r 不是假人，请重新输入！");
            return 0;
        }
        //判断目标是否为非shadow假人
        if(!PlayerEntityType.isFakePlayerExceptShadow(source, fakePlayerName))return 0;
        int totalTime = 0;//遍历所需的总时长，用于后面输出遍历进度
        //每个间隔i占 i * useTimes 刻（p次点击 + 最后一次点击之后那一整个间隔窗口），
        //所以总时长就是 Σ(i * useTimes)，不做任何末尾修正
        for(int interval = beginInterval; interval <= endInterval; interval++)
        {
            totalTime += interval * useTimes;
        }
        int totalClicks = (endInterval - beginInterval + 1) * useTimes;//总右键次数，用于核对
        //条件判断完参数合法就开始传给接口，接口把数据再给mixin，再由mixin混入到tick方法进行遍历
        //计时由 mixin 用玩家自己的 tick 次数来做，这里不再传服务器 tick
        ((InputIntervalIteratorInterface) fake).carpet_29_addition$startIntervalLoop(beginInterval, endInterval, useTimes, totalTime, source, fakePlayerName);
        Messenger.m(source, "c 遍历已开始！请等待……共 " + totalClicks + " 次右键，预计等待 " + totalTime + "gt");
        //往treemap添加当前任务的数据
        traversedDataMap.put(fakePlayerName, new double[]{beginInterval, endInterval, useTimes, 0});
        return 1;//表示成功，返回0表示失败
    }
}
//        MinecraftServer server = fake.level().getServer();
//    wssb，这里不能遍历，不然只会执行最后一个间隔的间隔右键n次
//    因为ap.start()只是负责把假人行为的数据发过去，真正执行的是ServerPlayer的tick方法，下面的代码得在mixin里写
//    int initialTick;//遍历开始时的服务器游戏刻
//    int totalUseTimes;//总的右键次数
//    boolean FakePlayerUse = false;//该模式是否开启
//        //下面开始遍历假人右键间隔
//        FakePlayerUse = true;
//
//        totalUseTimes = (endInterval - beginInterval + 1) * useTimes;//总的右键次数
//        for(int interval = beginInterval; interval <= endInterval; interval++)//遍历范围内的所有间隔
//        {
//            //当前间隔右键完输入的次数所需的游戏刻数
//            int currentIntervalDuration = interval * useTimes;
//            EntityPlayerActionPack ap = ((ServerPlayerInterface) fake).getActionPack();//用接口强转拿到action pack
//            ap.start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.interval(interval));//开始以当前的间隔右键
//        }