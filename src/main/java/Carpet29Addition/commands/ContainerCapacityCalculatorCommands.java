package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.helpers.ContainerScanner;
import Carpet29Addition.network.registration.LitematicaSelectionArea;
import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

import java.util.*;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4{
import static net.minecraft.commands.SharedSuggestionProvider.suggest;
//?}else{
/*import static net.minecraft.commands.suggestions.SuggestLiteralString.suggestLiteral;
*///?}


/*   实现功能：计算容器容量
*    两个模式：潜影盒模式和非盒模式
*    盒模式：先计算出范围内有多少个容器槽位，相当于有多少个盒子，再计算出盒子的容量
*    散货模式：直接计算出容器的容量
*    注意：1.不同类型的堆叠物品在槽位中能存放的数量不同，
*         例如，64堆叠一个槽位最多放64个，16堆叠一个槽位最多放16个，8堆叠一个槽位最多放8个，不可堆叠一个槽位只能放1个
*         2.盒子中不能装盒子，所以潜影盒模式中要把盒子排除！！！！！！！！！！！
*         3.inventory_size会把大箱子当成54，然后如果直接按坐标遍历，会导致槽位重复计算
*    有两个方法
*        （用方法2）
*        1. 直接一张写死每种容器的槽位数量，
*           例如建一个final hashmap，key是容器类型，value是容器的槽位数量，
*           从世界获取方块的种类，然后统计hashmap中每个key对应的容器类型的总数
*           后直接根据hashmap的key对应的value计算出范围内的槽位总数
*        2. 逐个解析容器的槽位数量，每个坐标做判断是否为容器（两个箱子相连形成的大箱子是否重复计算？会！）
*           然后取其槽位数量（可能会获取到实体（例如漏斗矿车和运输矿车）的槽位数量？），最后相加得到总和
*           tips：要排除实体，要排除大箱子，只算小箱子
*   指令：
*     非盒模式：/containerCapacityCalculator <from> <to> ?<stack_size> -> 计算当前范围容器内能装多少散装物品
*     潜影盒模式：/containerCapacityCalculator <from> <to> ?<stack_size> shulker-> 计算当前范围容器内能装多少盒装物品
*     物品模式：/containerCapacityCalculator <from> <to> item <item> ?shulker -> 按物品最大堆叠数计算，并折合潜影盒数量
*     无stack_size则默认64堆叠的物品
*     输入litematica自动将两个角点构成的区域替换成投影的选区
* */
public class ContainerCapacityCalculatorCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        LiteralArgumentBuilder<CommandSourceStack> containerCapacityCalculatorCommand = literal("containerCapacityCalculator")
                .requires(Requires.booleanRulesAndOps(() -> RegistrationRules.containerCapacityCalculator));
        //手动输入坐标
        containerCapacityCalculatorCommand
                .then(
                        argument("from", BlockPosArgument.blockPos())//角点1
                                .then(
                                        argument("to", BlockPosArgument.blockPos())//角点2
                                                //物品模式：/containerCapacityCalculator <from> <to> item <item> ?shulker
                                                .then(literal("item")
                                                        .then(itemArgument(context)
                                                                .executes(c ->
                                                                        getCapacityByItem(
                                                                                c.getSource(),
                                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                                c.getArgument("item", ItemInput.class).getItem(),
                                                                                false //潜影盒模式为否
                                                                        ))
                                                                .then(literal("shulker").executes(c ->
                                                                        getCapacityByItem(
                                                                                c.getSource(),
                                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                                c.getArgument("item", ItemInput.class).getItem(),
                                                                                true //潜影盒模式为是
                                                                        )))
                                                        )
                                                )
                                                .then(argument("stack_size", integer())//堆叠数量
                                                           .suggests(
                                                                   //? if < 26.4{
                                                                   (ctx, suggestionsBuilder)
                                                                    -> suggest(Arrays.stream(new String[]{"1", "16", "64"}), suggestionsBuilder)//只建议，验证得在execute中
                                                                    //?}else{
                                                                   /*suggestLiteral("1", "16", "64")
                                                                    /^^/*///?}
                                                                    ).executes(
                                                                        c
                                                                                -> getCapacity(
                                                                                         c.getSource(),//命令源，用于播报和获取维度
                                                                                                        //用getLoadedBlockPos方法可以检查坐标所在的区块是否被加载
                                                                                         BlockPosArgument.getLoadedBlockPos(c, "from"), //角点1
                                                                                         BlockPosArgument.getLoadedBlockPos(c, "to"), //角点2
                                                                                         c.getArgument("stack_size", Integer.class),//物品是不可堆叠，16还是64堆叠
                                                                                         false //潜影盒模式为否
                                                                                         )
                                                                             ).then(literal("shulker").executes
                                                                        (c
                                                                        -> getCapacity(
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        c.getArgument("stack_size", Integer.class),
                                                                        true //潜影盒模式为是
                                                                        )
                                                                ))
                                                    )
                                                //没输入堆叠数量，默认64堆叠
                                                .executes(c
                                                        -> getCapacity
                                                                (
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                64,
                                                                false //潜影盒模式为否
                                                                )
                                                          )
                                                .then(literal("shulker").executes(c
                                                                -> getCapacity(
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                64,
                                                                true //潜影盒模式为是
                                                        )
                                                ))
                                )
                );
            containerCapacityCalculatorCommand
                    .then
                            (
                                    literal("litematica")
                                            //投影 + 物品模式：/containerCapacityCalculator litematica item <item> ?shulker
                                            .then(literal("item")
                                                    .then(itemArgument(context)
                                                            .executes(c ->
                                                                    getCapacityLitematicaArea(
                                                                            c.getSource(),
                                                                            c.getArgument("item", ItemInput.class).getItem(),
                                                                            false //潜影盒模式为否
                                                                    ))
                                                            .then(literal("shulker").executes(c ->
                                                                    getCapacityLitematicaArea(
                                                                            c.getSource(),
                                                                            c.getArgument("item", ItemInput.class).getItem(),
                                                                            true //潜影盒模式为是
                                                                    )))
                                                    )
                                            )
                                            .executes(c
                                                    -> getCapacityLitematicaArea(c.getSource(), 64, false) //潜影盒模式为否
                                            )
                                            .then(literal("shulker").executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), 64, true) //潜影盒模式为是
                                                    ))
                                            .then(argument("stack_size", integer())//堆叠数量
                                                    .suggests(
                                                            //? if < 26.4{
                                                            (ctx, suggestionsBuilder)
                                                            -> suggest(Arrays.stream(new String[]{"1", "16", "64"}), suggestionsBuilder)//只建议，验证得在execute中
                                                            //?}else{
                                                            /*suggestLiteral("1", "16", "64")
                                                            *///?}
                                                    ).executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), c.getArgument("stack_size", Integer.class), false //潜影盒模式为否
                                                            )
                                                    ).then(literal("shulker").executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), c.getArgument("stack_size", Integer.class), true //潜影盒模式为是
                                                            )
                                                    ))
                                            )
                            );
        dispatcher.register(containerCapacityCalculatorCommand);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher){}

    //物品参数节点：1.21.11~26.3 需要传入 CommandBuildContext，26.4+ 改为无参
    private static RequiredArgumentBuilder<CommandSourceStack, ItemInput> itemArgument(CommandBuildContext context)
    {
        //? if < 26.4{
        return argument("item", ItemArgument.item(context));
        //?}else{
        /*return argument("item", ItemArgument.item());
        *///?}
    }

    private static final Set<Integer> legalStackSize = Set.of(1, 16, 64);//合法的堆叠数量
    private static final SimpleCommandExceptionType illegalStackSizeException = new SimpleCommandExceptionType(Component.literal("堆叠数量只能是1、16、64！"));

    public void stackSizeValidator (int stackSize) throws CommandSyntaxException
    {if (!legalStackSize.contains(stackSize))throw illegalStackSizeException.create();}

    //统计结果：槽位总数 + 因为区块未加载而跳过的区块数（大于0说明结果偏小）
    public record InventorySize(int slots, int skippedChunks) {}

    //统计范围内所有容器的槽位数量：按“区块”遍历，不会强制加载任何区块
    public InventorySize getTotalInventorySize(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, boolean shulker) throws CommandSyntaxException
    {
        //lambda 里改不了外面的局部变量，用一个只有一个元素的数组当可变计数器（Java 里最常见的小技巧）
        int[] slots = {0};
        ContainerScanner.Result scanResult = ContainerScanner.forEachContainer
                (
                        source.getLevel(),
                        posFrom,
                        posTo,
                        (container, blockEntity) ->
                        {
                            //潜影盒模式下盒子不能装盒子，跳过盒子本身的槽位
                            if (shulker && blockEntity instanceof ShulkerBoxBlockEntity) return;
                            slots[0] += container.getContainerSize();
                        }
                );
        if (scanResult.areaTooLarge()) throw ContainerScanner.AREA_TOO_LARGE.create();
        return new InventorySize(slots[0], scanResult.skippedChunks());
    }

    //物品模式：按物品的最大堆叠数计算容量（散货模式）
    public int getCapacityByItem(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, Item item, boolean shulker) throws CommandSyntaxException
    {
        int stackSize = new ItemStack(item).getMaxStackSize();//该物品的最大堆叠数量
        return getCapacity(source, posFrom, posTo, stackSize, shulker, item);
    }

    //指令方法，计算范围内所有容器的容量总和，考虑堆叠数量和是否为潜影盒模式
    public int getCapacity(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, int stackSize, boolean shulker) throws CommandSyntaxException
    {
        return getCapacity(source, posFrom, posTo, stackSize, shulker, null);
    }

    //item 不为 null 时表示物品模式：结果追加潜影盒折合（满盒数 + 余量）
    public int getCapacity(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, int stackSize, boolean shulker, Item item) throws CommandSyntaxException
    {
        if (item == null) stackSizeValidator(stackSize);//物品模式的堆叠数由物品决定，无需校验
        InventorySize inventorySize = getTotalInventorySize(source, posFrom, posTo, shulker);
        long totalCapacity = (long) inventorySize.slots()
                            * stackSize
                            * (shulker ? ShulkerBoxBlockEntity.CONTAINER_SIZE : 1);//三元表达式true在前false在后
        source.sendSuccess(() ->
                {
                    if (totalCapacity <= 0)//为0则说明范围内没有可用容器
                    {
                        //没槽位也要区分：是玩家没放容器，还是区块根本没加载（后者不是配置问题，提示要准确）
                        return Component.literal
                                (
                                        inventorySize.skippedChunks() > 0
                                                ? "范围内的区块都没有加载，无法计算！"
                                                : "范围内没有可用容器！"
                                ).withStyle(ChatFormatting.RED);
                    }
                    MutableComponent message = Component.literal("范围内所有容器的容量总和为").withStyle(ChatFormatting.WHITE)
                            .append(Component.literal(String.valueOf(totalCapacity)).withStyle(ChatFormatting.GOLD))
                            .append(Component.literal("（" + stackSize + "）").withStyle(ChatFormatting.GOLD));
                    //物品模式：追加折合的潜影盒数量（每盒 27 格，每格 stackSize 个）
                    if (item != null)
                    {
                        long perBox = (long) ShulkerBoxBlockEntity.CONTAINER_SIZE * stackSize;
                        long fullBoxes = totalCapacity / perBox;
                        long remainder = totalCapacity % perBox;
                        message.append
                                (
                                        Component.literal("，折合" + fullBoxes + "个满潜影盒" + (remainder > 0 ? "又" + remainder + "个" : ""))
                                                .withStyle(ChatFormatting.GOLD)
                                );
                    }
                    //有未加载区块时结果偏小，追加提示
                    if (inventorySize.skippedChunks() > 0)
                    {
                        message.append
                                (
                                        Component.literal("（" + inventorySize.skippedChunks() + " 个区块未加载，已跳过）")
                                                .withStyle(ChatFormatting.YELLOW)
                                );
                    }
                    return message;
                }
                ,false);//false表示不给所有的op播报，只给命令源和控制台播报
        return 1;
    }
    public int getCapacityLitematicaArea(CommandSourceStack source, int stackSize, boolean shulker) throws CommandSyntaxException
    {
        return getCapacityLitematicaArea(source, stackSize, shulker, null);
    }

    //投影 + 物品模式
    public int getCapacityLitematicaArea(CommandSourceStack source, Item item, boolean shulker) throws CommandSyntaxException
    {
        return getCapacityLitematicaArea(source, new ItemStack(item).getMaxStackSize(), shulker, item);
    }

    //item 不为 null 时表示物品模式
    private int getCapacityLitematicaArea(CommandSourceStack source, int stackSize, boolean shulker, Item item) throws CommandSyntaxException
    {
        if (item == null) stackSizeValidator(stackSize);
        ServerPlayer player = source.getPlayerOrException();
        if(!ServerPlayNetworking.canSend(player, LitematicaSelectionArea.REQUEST_POS))
        {
            source.sendFailure(Component.literal("安装投影模组后方可使用该指令！").withStyle(ChatFormatting.RED));
            return 0;
        }
        ServerPlayNetworking.send(player, new LitematicaSelectionArea.RequestPosPayload(ContainerCapacityCalculatorCommands.class.getSimpleName()));//发包告诉客户端我要你投影选区的两个角点
        //把指令的参数存好，等客户端发回来再计算；同时记下维度和过期时间
        long now = player.level().getGameTime();
        //发包前也顺手清理一次过期请求：否则“只用过一次、之后再没人用”的服务器上，旧条目会一直留到重启
        PENDING.entrySet().removeIf(entry -> entry.getValue().expireTick() < now);
        PENDING.put(player.getUUID(), new Pending
                (
                        stackSize,
                        shulker,
                        item,
                        player.level().dimension(),
                        now + REQUEST_TIMEOUT_TICKS
                ));//.put()是直接替换value
        //这里只发包不进行计算，不然只会计算第一个发包的玩家给的数据
        return 1;
    }
    //把指令的参数存好，等客户端发回来再计算。
    //维度：玩家在“发包”和“回包”之间换了维度的话，旧坐标算到新维度里结果是错的，要拒绝。
    //过期 tick：玩家发包后直接退出游戏，条目会留在 map 里；下次任何人回包时顺手清掉过期的（惰性 GC）。
    public record Pending(int stackSize, boolean shulker, Item item, ResourceKey<Level> dimension, long expireTick) {}
    //指令的参数区分玩家
    public static final Map<UUID, Pending> PENDING = new HashMap<>();
    //投影选区是客户端本地读取、立刻回包，600 tick（30 秒）已经非常宽松
    private static final long REQUEST_TIMEOUT_TICKS = 600L;
    //由LitematicaSelectionArea#registerServerReceivers回调：客户端把投影选区的角点发回来了，
    //取出指令发包时暂存在PENDING里的参数（stackSize、shulker和item），完成容量计算
    public static void finishCapacityCalc(ServerPlayer player, BlockPos pos1, BlockPos pos2) throws CommandSyntaxException
    {
        long now = player.level().getGameTime();
        Pending pending = PENDING.remove(player.getUUID());
        //惰性清理：每次回包都把所有人的过期请求扫一遍，玩家中途退出留下的条目不会永久占内存
        PENDING.entrySet().removeIf(entry -> entry.getValue().expireTick() < now);
        if (pending == null) return;
        //这里的player是SeverPlayer类，方法需要CommandSourceStack类，要用createCommandSourceStack()把SeverPlayer类转换为CommandSourceStack类
        CommandSourceStack source = player.createCommandSourceStack();
        if (pending.expireTick() < now)
        {
            source.sendFailure(Component.literal("投影选区请求已超时，请重新执行指令！").withStyle(ChatFormatting.RED));
            return;
        }
        //回包时玩家可能已经换了维度，旧维度的坐标算到新维度里结果是错的
        if (!pending.dimension().equals(player.level().dimension()))
        {
            source.sendFailure(Component.literal("执行指令后切换了维度，请重新执行指令！").withStyle(ChatFormatting.RED));
            return;
        }
        new ContainerCapacityCalculatorCommands().getCapacity
                (
                        source,
                        pos1,
                        pos2,
                        pending.stackSize(),
                        pending.shulker(),
                        pending.item()
                );
    }
}
