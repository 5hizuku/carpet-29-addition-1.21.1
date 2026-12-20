package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
//? if < 26.1{
import net.minecraft.resources.ResourceLocation;
//?}else{
/*import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static Carpet29Addition.RegistrationRules.itemAlarmForContainer;
import static carpet.script.value.NBTSerializableValue.getInventoryAt;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

//  功能概述：三个模式，一个黑名单一个白名单一个数量检测
//           黑名单模式：容器进入指定的物品即报警
//                      /itemAlarmForContainer blacklist <pos> <item>
//           白名单模式：容器进入非指定的物品即报警
//                      /itemAlarmForContainer whitelist <pos> <item>
//           数量检测模式：再细分四个模式，一个等于指定数量则报警，一个不等于指定数量则报警，一个大于指定数量则报警，一个小于指定数量则报警
//                      /itemAlarmForContainer <capacityMode> <pos> <item>  <capacity>
//           周期：修改与获取当前检测周期
//                 修改周期：
//                      /itemAlarmForContainer cycle <tick>
//                 获取当前周期：
//                      /itemAlarmForContainer cycle
//           停止：停止检测
//                      /itemAlarmForContainer stop
//           状态：获取当前检测状态
//                      /itemAlarmForContainer list
public class ItemAlarmForContainerCommands implements CommandRegistrar
{
    public static class Alarm
    {
        private UUID playerUUID;//玩家的UUID
        private int mode;//警报器的模式
        private Level level;//所在的维度
        private BlockPos pos;//检测的容器的坐标
        //? if < 26.1{
        private ResourceLocation itemId;//指令输入的物品，例如白色混凝土->white_concrete
        //?}else{
        /*private Identifier itemId;//指令输入的物品，例如白色混凝土->white_concrete
        *///?}
        private int capacity;//数量模式的数量阈值
        public int cycle = 1;//指令输入的周期，默认1gt
        private int offset;//检测周期的偏移值
        private float startTick;//报警器启动的gametick
        private boolean stop;//true时关闭
        public Alarm(){}
        public void setBlacklist(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick)
        {
            this.playerUUID = playerUUID;
            this.mode = 1;//黑名单
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
        }
        public void setWhitelist(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick)
        {
            this.playerUUID = playerUUID;
            this.mode = 2;//白名单
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
        }
        public void setGreater(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 3;//大于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setLess(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 4;//小于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setEqual(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 5;//等于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setNotEqual(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 6;//不等于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemOf(itemId));
            this.startTick = startTick;
            this.offset = (int)((startTick / this.cycle) * this.cycle - startTick);
            this.capacity = capacity;
        }
        public void modifyCycle(int cycle){this.cycle = cycle;}
        public void stop()//检测到意外终止时
        {
            this.stop = true;
            int modeValue = runningAlarm.get(this.playerUUID).mode - 1;
            MinecraftServer server = this.level.getServer();
            assert server != null;//正常这个永远不会触发空指针
            PlayerList playerList = server.getPlayerList();
            ServerPlayer player = playerList.getPlayer(playerUUID);
            if(player == null) return;
            if(modeValue >= 0 && modeValue <= 5){player.sendSystemMessage(Messenger.c("y 你设置的位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的" + "的警报（" + modeNames[modeValue] + "）已意外终止！"));}
            else{player.sendSystemMessage(Messenger.c("y 你设置的位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的警报（未知模式）已意外终止！"));}
        }
        public void finish()//检测到触发警报时
        {
            this.stop = true;
        }

    }
    public static final Map<UUID, Alarm> runningAlarm = new HashMap<>();

    public static void onTick(MinecraftServer server)
    {
        if(!itemAlarmForContainer)return;
        runningAlarm.forEach((uuid, alarm) ->
        {
            try{check(alarm);}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        });
        runningAlarm.entrySet().removeIf(entry -> entry.getValue().stop);
    }
    private static void check(Alarm alarm) throws CommandSyntaxException {
        if ((alarm.level.getGameTime() - alarm.offset) % alarm.cycle != 0) return;
        if (!(alarm.level.getBlockEntity(alarm.pos) instanceof Container)) {
            alarm.stop();
            return;
        }
        Container container = getInventoryAt((ServerLevel) alarm.level, alarm.pos);//双箱也能正常检测另一个箱子
        int total = 0;
        boolean isTriggered = false;
        ItemStack keyItem = null;
        for (int slotIndex = 0; slotIndex < container.getContainerSize(); slotIndex++) {
            ItemStack slot = container.getItem(slotIndex);
            if (slot.isEmpty()) continue;
            boolean isKeyItem = BuiltInRegistries.ITEM.getKey(slot.getItem()).equals(alarm.itemId);
            if (alarm.mode == 1 && isKeyItem || alarm.mode == 2 && !isKeyItem)//黑名单模式
            {
                alarm.finish();
                isTriggered = true;
                keyItem = slot;
//              player.sendSystemMessage(Messenger.c("y 该容器进入了" + (alarm.mode == 1 ? "黑名单" : "白名单以外的") + "物品[" + slot.getHoverName().getString() + "]！" ));

            } else if (isKeyItem) total += slot.getCount();//容量模式
        }
        if (isTriggered || alarm.mode == 3 && total > alarm.capacity || alarm.mode == 4 && total < alarm.capacity || alarm.mode == 5 && total == alarm.capacity || alarm.mode == 6 && total != alarm.capacity)//大于模式
        {
            alarm.finish();
            MinecraftServer server = alarm.level.getServer();
            assert server != null;//正常这个永远不会触发空指针
            ServerPlayer player = server.getPlayerList().getPlayer(alarm.playerUUID);
            if (player != null)
            {
                player.sendSystemMessage(Messenger.c("y 你设置的位于[" + alarm.pos.getX() + "," + alarm.pos.getY() + "," + alarm.pos.getZ() + "]的" + "的警报（" + modeNames[alarm.mode - 1] + "）已触发！"));
                switch (alarm.mode)
                {
                    case 1:
                        assert keyItem != null;
                        player.sendSystemMessage(Messenger.c("y 该容器进入了黑名单物品[" + keyItem.getHoverName().getString() + "]！"));
                        break;
                    case 2:
                        assert keyItem != null;
                        player.sendSystemMessage(Messenger.c("y 该容器进入了白名单以外的物品[" + keyItem.getHoverName().getString() + "]！"));
                        break;
                    case 3:
                        player.sendSystemMessage(Messenger.c("y 该容器的内" + new ItemStack(alarmItem(alarm)).getHoverName().getString() + "的数量大于[" + alarm.capacity + "]！"));
                        break;
                    case 4:
                        player.sendSystemMessage(Messenger.c("y 该容器的内" + new ItemStack(alarmItem(alarm)).getHoverName().getString() + "的数量小于[" + alarm.capacity + "]！"));
                        break;
                    case 5:
                        player.sendSystemMessage(Messenger.c("y 该容器的内" + new ItemStack(alarmItem(alarm)).getHoverName().getString() + "的数量等于[" + alarm.capacity + "]！"));
                        break;
                    case 6:
                        player.sendSystemMessage(Messenger.c("y 该容器的内" + new ItemStack(alarmItem(alarm)).getHoverName().getString() + "的数量不等于[" + alarm.capacity + "]！"));
                        break;
                }
            }
        }
    }
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher){}

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        LiteralArgumentBuilder<CommandSourceStack> itemAlarmForContainerCommands = literal("itemAlarmForContainer")
                .requires(Requires.booleanRulesAndOps(() -> itemAlarmForContainer));
        //stop
        itemAlarmForContainerCommands.then(literal("stop")
                .executes(c -> stop(c.getSource())));
        //list：查看当前警报状态
        itemAlarmForContainerCommands.then(literal("list")
                .executes(c -> list(c.getSource())));
        //黑名单模式 /itemAlarmForContainer blacklist <pos> <item>
        itemAlarmForContainerCommands.then(literal("blacklist")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .executes(c ->
                                        blacklist(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class))))));
        //白名单模式 /itemAlarmForContainer whitelist <pos> <item>
        itemAlarmForContainerCommands.then(literal("whitelist")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .executes(c ->
                                        whitelist(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class))))));
        //大于模式 /itemAlarmForContainer greater <pos> <item> <capacity>
        itemAlarmForContainerCommands.then(literal("greater")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                greater(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class),
                                                c.getArgument("capacity", Integer.class)))))));
        //小于模式
        itemAlarmForContainerCommands.then(literal("less")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                less(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class),
                                                c.getArgument("capacity", Integer.class)))))));
        //等于模式
        itemAlarmForContainerCommands.then(literal("equal")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                equal(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class),
                                                c.getArgument("capacity", Integer.class)))))));
        //不等于模式
        itemAlarmForContainerCommands.then(literal("notEqual")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                notEqual(c.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(c, "blockPos"),
                                                c.getArgument("item", ItemInput.class),
                                                c.getArgument("capacity", Integer.class)))))));
        //获取检测周期和修改检测周期
        itemAlarmForContainerCommands.then(literal("cycle")
                .executes(c -> getCycle(c.getSource()))
                .then(argument("cycle", integer(1))
                        .executes(c ->
                                modifyCycle(c.getSource(), c.getArgument("cycle", Integer.class))))
        );
        dispatcher.register(itemAlarmForContainerCommands);
    }
    //无容器提示
    private static final SimpleCommandExceptionType noPlayerExceptionType = new SimpleCommandExceptionType(Component.literal(
            "仅玩家可使用该指令！"));
    private static final SimpleCommandExceptionType noContainerExceptionType = new SimpleCommandExceptionType(Component.literal(
            "当前坐标的方块不是容器或容器已被破坏，请重新输入指令"));
    private static final SimpleCommandExceptionType noAlarmExceptionType = new SimpleCommandExceptionType(Component.literal(
            "当前容器未设置报警器！"));
    private static final String[] modeNames = {"黑名单模式", "白名单模式", "大于模式", "小于模式", "等于模式", "不等于模式"};
    public ServerPlayer isContainerAndFromPlayer(CommandSourceStack source, BlockPos pos) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if(player == null)throw noPlayerExceptionType.create();
        Level level = source.getLevel();
        BlockEntity be = level.getBlockEntity(pos);
        if(!(be instanceof Container container))throw noContainerExceptionType.create();
        return player;
    }

    public int stop(CommandSourceStack source) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if (player == null) throw noPlayerExceptionType.create();
        UUID playerUUID = player.getUUID();
        Alarm alarm = runningAlarm.get(playerUUID);
        if (alarm == null) throw noAlarmExceptionType.create();//没有警报时不再空指针
        runningAlarm.remove(playerUUID);//直接移除，不走stop()，避免误报“意外终止”
        source.sendSuccess(() -> Messenger.c("y 已停止位于[" + alarm.pos.getX() + "," + alarm.pos.getY() + "," + alarm.pos.getZ() + "]的警报！"), false);
        return 1;
    }
    //查看当前警报状态：坐标、模式、物品、阈值（数量模式）、周期
    public int list(CommandSourceStack source) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if (player == null) throw noPlayerExceptionType.create();
        Alarm alarm = runningAlarm.get(player.getUUID());
        if (alarm == null)
        {
            source.sendSuccess(() -> Messenger.c("y 当前没有正在运行的警报！"), false);
            return 0;
        }
        String message = "y 当前警报：位于[" + alarm.pos.getX() + "," + alarm.pos.getY() + "," + alarm.pos.getZ() + "]的容器"
                + "，模式：" + modeNames[alarm.mode - 1]
                + "，物品：" + new ItemStack(alarmItem(alarm)).getHoverName().getString()
                + (alarm.mode >= 3 ? "，阈值：" + alarm.capacity : "")
                + "，周期：" + alarm.cycle + "gt";
        source.sendSuccess(() -> Messenger.c(message), false);
        return 1;
    }
    public int blacklist(CommandSourceStack source, BlockPos pos, ItemInput itemId) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setBlacklist(playerUUDI, level, pos, itemId, level.getGameTime());
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已设置黑名单物品[" + itemName(itemId) + "]！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int whitelist(CommandSourceStack source, BlockPos pos, ItemInput itemId) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setWhitelist(playerUUDI, level, pos, itemId, level.getGameTime());
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已设置白名单物品[" + itemName(itemId) + "]！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int greater(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setGreater(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已限制物品[" + itemName(itemId) + "]的数量不得大于" + capacity + "！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int less(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setLess(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已限制物品[" + itemName(itemId) + "]的数量不得小于" + capacity + "！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int equal(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setEqual(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已限制物品[" + itemName(itemId) + "]的数量必须等于" + capacity + "！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int notEqual(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setNotEqual(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try{return Messenger.c("c 位于[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]的容器已限制物品[" + itemName(itemId) + "]的数量不得等于" + capacity + "！");}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int getCycle(CommandSourceStack source)  throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if (player == null)throw noPlayerExceptionType.create();
        if(!runningAlarm.containsKey(player.getUUID()))throw noAlarmExceptionType.create();
        int cycle = runningAlarm.get(player.getUUID()).cycle;
        source.sendSuccess(() -> Messenger.c("c 当前周期为" + cycle +"gt"),false);
        return 1;
    }
    public int modifyCycle(CommandSourceStack source, int cycle) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if (player == null)throw noPlayerExceptionType.create();
        if(!runningAlarm.containsKey(player.getUUID()))throw noAlarmExceptionType.create();
        runningAlarm.get(player.getUUID()).cycle = cycle;
        source.sendSuccess(() -> Messenger.c("c 周期已设置为" + cycle +"gt"),false);
        return 1;
    }

    //物品名称：1.21.1 的 ItemInput#createItemStack 需要 (数量, 是否允许超堆叠) 两个参数，26.x 只需数量
    private static String itemName(ItemInput item) throws CommandSyntaxException
    {
        //? if < 26.1{
        return item.createItemStack(1, false).getHoverName().getString();
        //?}else{
        /*return item.createItemStack(1).getHoverName().getString();
        *///?}
    }

    //从 ItemInput 取 Item：1.21.1 是 getItem()，26.x 是 item().value()
    private static Item itemOf(ItemInput item)
    {
        //? if < 26.1{
        return item.getItem();
        //?}else{
        /*return item.item().value();
        *///?}
    }

    //按存储的物品 id 取 Item：1.21.4 起 Registry#get 改为返回 Optional<Holder.Reference>，标量查询改用 getValue(...)
    private static Item alarmItem(Alarm alarm)
    {
        //? if < 26.1{
        return BuiltInRegistries.ITEM.getValue(alarm.itemId);
        //?}else{
        /*return BuiltInRegistries.ITEM.getValue(alarm.itemId);
        *///?}
    }
}
