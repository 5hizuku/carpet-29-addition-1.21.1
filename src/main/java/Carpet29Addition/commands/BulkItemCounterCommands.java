package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.helpers.ContainerCounterHelper;
import Carpet29Addition.helpers.ContainerScanner;
import Carpet29Addition.network.registration.LitematicaSelectionArea;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >= 26.1{
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.*;

import static Carpet29Addition.RegistrationRules.bulkItemCounter;
import static Carpet29Addition.helpers.ContainerCounterHelper.getBoxContents;
import static carpet.helpers.HopperCounter.guessColor;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

//计算指定范围内容器内的物品总数和各物品的数量
//模式：非盒模式和盒模式
// 盒模式：只计算盒子中装的物品的数量，不计算非盒物品的数量——/counterContainers <from> <to> shulker
// 默认模式：同时计算容器内盒子里的物品和容器内物品的数量——/counterContainers <from> <to>
// /counterContainers litematica ?shulker ——使用投影选区计算物品数量
// 尾部加listAll表示列出前32种物品的，没有则只计算总量
public class BulkItemCounterCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> bulkItemCounterCommands = literal("counterContainers")
                .requires(Requires.booleanRulesAndOps(() -> bulkItemCounter));
        //坐标模式
        bulkItemCounterCommands
                .then(argument("from", BlockPosArgument.blockPos())
                                .then(argument("to", BlockPosArgument.blockPos())
                                        .executes(c -> countTotalItemPos
                                                        (
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                false,
                                                                false
                                                        )
                                                )
                                        .then(literal("listAll")
                                                .executes(c -> countTotalItemPos
                                                        (
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                false,
                                                                true
                                                        )
                                                         )
                                             )
                                        .then(literal("shulker")
                                                        .executes(c -> countTotalItemPos
                                                                (
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        true,
                                                                        false
                                                                )
                                                                 )
                                                .then(literal("listAll")
                                                        .executes(c -> countTotalItemPos
                                                                (
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        true,
                                                                        true
                                                                )
                                                                 )
                                                    )
                                             )
                                     )
                    );
        //投影选框模式
        bulkItemCounterCommands
                .then(
                        literal("litematica")
                                .executes(c -> countTotalItemLitematica
                                        (
                                                c.getSource(),
                                                false,
                                                false
                                        )
                                         )
                                .then(literal("listAll")
                                        .executes(c -> countTotalItemLitematica
                                                (
                                                        c.getSource(),
                                                        false,
                                                        true
                                                )
                                                 )
                                     )
                                .then(literal("shulker")
                                        .executes(c -> countTotalItemLitematica
                                                (
                                                        c.getSource(),
                                                        true,
                                                        false
                                                )
                                                 )
                                        .then(literal("listAll")
                                                .executes(c -> countTotalItemLitematica
                                                        (
                                                                c.getSource(),
                                                                true,
                                                                true
                                                        )
                                                         )
                                             )
                                     )
                        );
        dispatcher.register(bulkItemCounterCommands);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    //brigadier格式的无物品提示
    public static final SimpleCommandExceptionType noItemExceptionType
            = new SimpleCommandExceptionType(Component.literal("范围内的容器中没有物品！"));
    //无容器提示
    public static final SimpleCommandExceptionType noContainerExceptionType
            = new SimpleCommandExceptionType(Component.literal("范围内的没有容器！"));
    //区块全部未加载提示：按区块遍历会跳过未加载区块，所以要跟“真的没放容器”区分开
    public static final SimpleCommandExceptionType noLoadedChunkExceptionType
            = new SimpleCommandExceptionType(Component.literal("范围内的区块都没有加载，无法统计！"));
    //发包后保存的参数：额外记下维度和过期 tick。
    //维度：玩家在“发包”和“回包”之间换了维度的话，旧坐标算到新维度里结果是错的，要拒绝。
    //过期 tick：玩家发包后直接退出游戏，条目会留在 map 里；下次任何人回包时顺手清掉过期的（惰性 GC）。
    public record Pending(boolean shulker, boolean listAll, ResourceKey<Level> dimension, long expireTick) {}
    //指令的参数区分玩家
    public static final Map<UUID, BulkItemCounterCommands.Pending> PENDING = new HashMap<>();
    //投影选区是客户端本地读取、立刻回包，600 tick（30 秒）已经非常宽松
    private static final long REQUEST_TIMEOUT_TICKS = 600L;
    //坐标模式执行的方法
    public static int countTotalItemPos
    (CommandSourceStack source, BlockPos posFrom, BlockPos posTo,boolean shulker,boolean listAll) throws CommandSyntaxException
    {
        //计数器是本次执行的局部变量：中途抛异常也不会把半份数据带到下一次执行，
        //也不用担心同 tick 两个来源交替调用时互相污染（以前它是命令对象上的字段）
        Object2LongMap<Item> counter = new Object2LongLinkedOpenHashMap<>();
        //按“区块”遍历范围内的容器：只读已加载的区块，不会像逐方块 getBlockEntity(pos) 那样强制加载区块
        ContainerScanner.Result scanResult = ContainerScanner.forEachContainer
                (
                        source.getLevel(),
                        posFrom,
                        posTo,
                        (container, blockEntity) -> countItemInContainer(container, shulker, counter)
                );
        if (scanResult.areaTooLarge()) throw ContainerScanner.AREA_TOO_LARGE.create();
        if (scanResult.containers() == 0)
        {
            //一个容器都没有：要区分“玩家没放容器”和“区块根本没加载”，后者不是玩家的配置问题
            if (scanResult.skippedChunks() > 0) throw noLoadedChunkExceptionType.create();
            throw noContainerExceptionType.create();
        }
        if(counter.isEmpty()) throw noItemExceptionType.create();
        //有区块没加载时结果会偏小，先提醒玩家，避免把偏小的结果当真
        if (scanResult.skippedChunks() > 0)
        {
            source.sendSuccess(() -> Messenger.c
                    (
                            "y 注意", "g : ",
                            "r " + scanResult.skippedChunks(), "y 个区块未加载，统计结果偏小",
                            "g （可等区块加载后重试）"
                    ), false);
        }
        //输出列表也参考漏斗计数器，先列出总数，然后给value降序排序，再给每个物品添加颜色，最后按一样的格式输出
        List<Component> items = new ArrayList<>();
        items.add
                (
                        Messenger.c
                                (
                                        "w 范围内物品的总数","g : " ,
                                        "w " + counter.values().longStream().sum(),
                                        "g ,",
                                        "w 物品类型数量","g : ",
                                        "w " + counter.size()
                                )
                );
        if(listAll)
        {
            items.addAll
                    (counter.object2LongEntrySet().stream().sorted((e, f)
                            -> Long.compare(f.getLongValue(), e.getLongValue())).map(e
                            ->
                    {
                        Item item = e.getKey();
                        MutableComponent itemName = Component.translatable(item.getDescriptionId());
                        Style itemStyle = itemName.getStyle();
                        TextColor color;
                        //? if < 26.1{
                        color = guessColor(item, source.registryAccess());
                        //?}else{
                        /*color = guessColor(item, source.getLevel());
                        *///?}
                        itemName.setStyle((color != null) ? itemStyle.withColor(color) : itemStyle.withItalic(true));
                        long count = e.getLongValue();
                        return Messenger.c("g - ", itemName, "g : ", "wb " + count);
                    }).toList());
        }
        for (int i = 0; i < items.size(); i++)
        {
            Component message = items.get(i);
            source.sendSuccess(() -> message, false);
            if(i == 31)
            {
                source.sendSuccess(() -> Messenger.c("w 剩余","b " + (items.size()-32),"w 种物品已隐藏"), false);
                break;
            }
        }
        //counter 是局部变量，方法结束自动回收，不需要也不能 clear()
        return 1;
    }
    //投影模式执行的方法
    public int countTotalItemLitematica(CommandSourceStack source,boolean shulker,boolean listAll) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayerOrException();
        if(!ServerPlayNetworking.canSend(player, LitematicaSelectionArea.REQUEST_POS))
        {
            source.sendFailure(Component.literal("安装投影模组后方可使用该指令！").withStyle(ChatFormatting.RED));
            return 0;
        }
        ServerPlayNetworking.send(player, new LitematicaSelectionArea.RequestPosPayload(BulkItemCounterCommands.class.getSimpleName()));//发包告诉客户端我要你投影选区的两个角点
        //把指令的参数存好，等客户端发回来再计算；同时记下维度和过期时间
        long now = player.level().getGameTime();
        //发包前也顺手清理一次过期请求：否则“只用过一次、之后再没人用”的服务器上，旧条目会一直留到重启
        PENDING.entrySet().removeIf(entry -> entry.getValue().expireTick() < now);
        PENDING.put(player.getUUID(), new Pending
                (
                        shulker,
                        listAll,
                        player.level().dimension(),
                        now + REQUEST_TIMEOUT_TICKS
                ));//.put()是直接替换value
        //这里只发包不进行计算，不然只会计算第一个发包的玩家给的数据
        return 1;
    }
    //是盒子就把盒子内的物品数量和物品种类累加到 counter 里（counter 由调用方传入，方法本身不存状态）
    public static void countItemInBoxItem(ItemStack stack, Object2LongMap<Item> counter)
    {
        if(!ContainerCounterHelper.isShulkerBox(stack)) {return;}
        //直接读 CONTAINER 组件并遍历非空槽位：不再 new SimpleContainer、不再整份拷贝
        ItemContainerContents contents = getBoxContents(stack);
        //? if < 26.1{
        contents.nonEmptyStream().forEach(boxStack ->
        {
            Item item = boxStack.getItem();//获取物品类型
            //给对应物品累加数量，依旧照搬地毯的漏斗计数器添加物品的写法
            counter.put(item, counter.getLong(item) + boxStack.getCount());
        });
        //?}else{
        /*for (ItemStackTemplate template : contents.nonEmptyItems())
        {
            Item item = template.item().value();//获取物品类型
            //给对应物品累加数量，依旧照搬地毯的漏斗计数器添加物品的写法
            counter.put(item, counter.getLong(item) + template.count());
        }
        *///?}
    }
    public static void countItemInContainer(Container container, boolean shulker, Object2LongMap<Item> counter)
    {
        for(int i = 0; i < container.getContainerSize(); i++)
        {
            ItemStack slot = container.getItem(i);
            if(slot.isEmpty()) continue;
            if(!shulker)//默认还要计算容器内的所有物品
            {
                Item item = slot.getItem();
                counter.put(item, counter.getLong(item) + slot.getCount());
            }
            countItemInBoxItem(slot, counter);
        }
    }
    public static void finishCount(ServerPlayer player, BlockPos pos1, BlockPos pos2) throws CommandSyntaxException
    {
        long now = player.level().getGameTime();
        Pending pending = PENDING.remove(player.getUUID());
        //惰性清理：每次回包都把所有人的过期请求扫一遍，玩家中途退出留下的条目不会永久占内存
        PENDING.entrySet().removeIf(entry -> entry.getValue().expireTick() < now);
        if (pending == null) return;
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
        countTotalItemPos
                (
                        source,
                        pos1,
                        pos2,
                        pending.shulker(),
                        pending.listAll()
                );
    }
}
