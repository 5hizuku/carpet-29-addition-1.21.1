package Carpet29Addition.client.commands;

import Carpet29Addition.client.utils.ClientCommandRegistrar;
import Carpet29Addition.client.commands.validators.Requires;
import Carpet29Addition.helpers.LitematicaSelectionHelper;

import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import com.mojang.brigadier.arguments.IntegerArgumentType;
//? }
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.commands.CommandBuildContext;
//? if >= 26.4{
/*import net.minecraft.commands.arguments.IntegerArgument;
*///? }
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

import static Carpet29Addition.RegistrationRules.litematicaPasteStackably;

//? if < 26.1{
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
//?}else{
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
*///?}

import static net.minecraft.world.level.block.Rotation.CLOCKWISE_90;
import static net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90;

//堆叠粘贴投影指令
//第一次写客户端指令，要慢慢来
//客户端注册指令和服务端注册指令不一样，要勤加注意
//OK大致掌握了客户端指令的开头写法
//现在开始写完整的指令
//指令：
//    /stackAndPasteScheme <times> <steps> -> 粘贴投影，隔几个方块，粘贴几次，没有times就只粘贴投影本身和粘贴一次步进
//    /stackAndPasteScheme <times> -> 自动解析当前投影大小，让投影互相紧贴着粘贴
public class LitematicaPasteStackablyCommands implements ClientCommandRegistrar
{
    private static final SimpleCommandExceptionType NO_LITEMATICA = new SimpleCommandExceptionType(Component.literal("安装投影模组后方可使用该指令！"));
    private static final SimpleCommandExceptionType RULE_OFF = new SimpleCommandExceptionType(Component.literal("规则未开启！"));
    private static final SimpleCommandExceptionType UNSELECTED = new SimpleCommandExceptionType(Component.literal("当前尚未选择放置！"));

    @Override
    public void register
            (
                    CommandDispatcher<FabricClientCommandSource> dispatcher,
                    CommandBuildContext buildContext
            )
    {
        LiteralArgumentBuilder<FabricClientCommandSource> stackAndPasteScheme = literal("stackAndPasteScheme")// /stackAndPasteScheme
                .requires(Requires.booleanRules(() -> litematicaPasteStackably))//判断对应规则是否开启
                .executes(context -> pasteStackably(context.getSource()));
        //? if < 26.4{
        stackAndPasteScheme.then(argument("times", IntegerArgumentType.integer(1)).then(argument("steps", IntegerArgumentType.integer(1))
                        .executes(context -> pasteStackably(context.getSource(), context.getArgument("times", Integer.class), context.getArgument("steps", Integer.class)))));
        stackAndPasteScheme.then(argument("times", IntegerArgumentType.integer(1))
                .executes(context -> pasteStackably(context.getSource(), context.getArgument("times", Integer.class))));
        //? }else{
        /*stackAndPasteScheme.then(argument("times", IntegerArgument.integer(1))
                        .executes(context -> pasteStackably(context.getSource(), IntegerArgument.getInteger(context, "times")))
                .then(argument("steps", IntegerArgument.integer(1))
                //26.4客户端指令里，整数参数只能用IntegerArgument.integer(……)，不能用IntegerArgumentType.integer(……)，26.3也不能用IntegerArgument.integer(……)
                .executes(context -> pasteStackably(context.getSource(), IntegerArgument.getInteger(context, "times"), IntegerArgument.getInteger(context, "steps")))));
        *///? }

        dispatcher.register(stackAndPasteScheme);
    }

    // /pastescheme
    public int pasteStackably(FabricClientCommandSource source) throws CommandSyntaxException
    {
        if(!LitematicaSelectionHelper.isAvailable())throw NO_LITEMATICA.create();
        if(!litematicaPasteStackably)throw RULE_OFF.create();
        DataManager.getSchematicPlacementManager().pasteCurrentPlacementToWorld(source.getClient());//InputHandler类里就是这么写的，我们直接照抄😋
        return 1;
    }
    // /pastescheme <steps> <times>
    public int pasteStackably(FabricClientCommandSource source, int times, int steps) throws CommandSyntaxException
    {
        if(!LitematicaSelectionHelper.isAvailable())throw NO_LITEMATICA.create();
        if(!litematicaPasteStackably)throw RULE_OFF.create();
        DataManager.getSchematicPlacementManager().pasteCurrentPlacementToWorld(source.getClient());
//下面参照方法actionPerformedWithButton里的写法
//actionPerformedWithButton原本的写法新建出来的放置的旋转角度和镜像翻转程度都为NONE，要手动同步当前选中的放置
        Direction direction = source.getPlayer().getDirection();
        SchematicPlacement currentPlacement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();//当前选中的投影的放置
        if(currentPlacement == null)throw UNSELECTED.create();//玩家可能没选到某个具体的放置，此时如果强行执行会报空指针
        BlockPos pos = currentPlacement.getOrigin();//当前选中的投影的原坐标
        LitematicaSchematic currentSchematic = currentPlacement.getSchematic();//当前选中的投影的schematic
        Rotation rotation = currentPlacement.getRotation();//当前选中的投影的旋转角度
        Mirror mirror = currentPlacement.getMirror();//当前选中的投影的镜像翻转程度
        String name = currentSchematic.getMetadata().getName();//当前选中的投影的名称
        SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();
        for(int i = 0; i < times; i++)
        {
            //要创建一个新放置，坐标要先取当前选中的放置的原坐标，然后根据玩家的朝向，让对应坐标的x/y/z增加步进得到新坐标
            //方向和XYZ的关系是：上 ：+Y ； 下 ：-Y ； 东 ：+X ； 西 ：-X ； 南 ：+Z ； 北 ：-Z
            pos = switch(direction)
            {
                case NORTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() - steps);
                case SOUTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() + steps);
                case EAST -> new BlockPos(pos.getX() + steps, pos.getY(), pos.getZ());
                case WEST -> new BlockPos(pos.getX() - steps, pos.getY(), pos.getZ());
                case UP -> new BlockPos(pos.getX(), pos.getY() + steps, pos.getZ());
                default -> new BlockPos(pos.getX(), pos.getY() - steps, pos.getZ());//DOWN
            };
            //然后在新坐标的位置创建新放置
            SchematicPlacement placement = SchematicPlacement.createFor(currentSchematic, pos, name, true, true);
            manager.addSchematicPlacement(placement, true);
            //创建的放置都是无旋转无镜像的，所以要手动设置旋转角度和镜像翻转程度
            placement.setRotation(rotation, null);
            placement.setMirror(mirror, null);
            //粘贴该放置
            //这里不用判断区块是否加载，因为自带判断，未加载区块他会直接暂停粘贴任务
            manager.pastePlacementToWorld(placement, source.getClient());
            /*
            这里要自动删除任务的话很麻烦
            因为有各种因素可以导致误判为粘贴完成而删掉放置的投影
            所以就忍受一下拉屎手动删除吧哈哈
            最后再提醒一下玩家要记得删掉多余的放置
            */
        }
        return 1;
    }
    //自动解析旋转后的投影在玩家朝向上的长度，然后当作步进
    public int pasteStackably(FabricClientCommandSource source, int times) throws CommandSyntaxException
    {
        if(!LitematicaSelectionHelper.isAvailable())throw NO_LITEMATICA.create();
        if(!litematicaPasteStackably)throw RULE_OFF.create();
        DataManager.getSchematicPlacementManager().pasteCurrentPlacementToWorld(source.getClient());
        Direction direction = source.getPlayer().getDirection();
        SchematicPlacement currentPlacement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
        if(currentPlacement == null)throw UNSELECTED.create();
        BlockPos pos = currentPlacement.getOrigin();
        LitematicaSchematic currentSchematic = currentPlacement.getSchematic();
        Rotation rotation = currentPlacement.getRotation();
        Mirror mirror = currentPlacement.getMirror();
        String name = currentSchematic.getMetadata().getName();
        SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();
        Vec3i size = currentSchematic.getTotalSize();//原投影大小 x*y*z
        if(rotation == CLOCKWISE_90 || rotation == COUNTERCLOCKWISE_90)
        {
            size = new Vec3i(size.getZ(), size.getY(), size.getX());
        }
        int steps = switch(direction)
        {
            case NORTH, SOUTH -> size.getZ();
            case EAST, WEST -> size.getX();
            default -> size.getY();
        };
        for(int i = 0; i < times; i++) {
            //要创建一个新放置，坐标要先取当前选中的放置的原坐标，然后根据玩家的朝向，让对应坐标的x/y/z增加步进得到新坐标
            //方向和XYZ的关系是：上 ：+Y ； 下 ：-Y ； 东 ：+X ； 西 ：-X ； 南 ：+Z ； 北 ：-Z
            pos = switch (direction)
            {
                case NORTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() - steps);
                case SOUTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() + steps);
                case EAST -> new BlockPos(pos.getX() + steps, pos.getY(), pos.getZ());
                case WEST -> new BlockPos(pos.getX() - steps, pos.getY(), pos.getZ());
                case UP -> new BlockPos(pos.getX(), pos.getY() + steps, pos.getZ());
                default -> new BlockPos(pos.getX(), pos.getY() - steps, pos.getZ());//DOWN
            };
            //然后在新坐标的位置创建新放置
            SchematicPlacement placement = SchematicPlacement.createFor(currentSchematic, pos, name, true, true);
            manager.addSchematicPlacement(placement, true);
            //创建的放置都是无旋转无镜像的，所以要手动设置旋转角度和镜像翻转程度
            placement.setRotation(rotation, null);
            placement.setMirror(mirror, null);
            //粘贴该放置
            //这里不用判断区块是否加载，因为自带判断，未加载区块他会直接暂停粘贴任务
            manager.pastePlacementToWorld(placement, source.getClient());
        }
        return 1;
    }
}
