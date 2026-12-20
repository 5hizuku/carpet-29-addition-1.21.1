package Carpet29Addition.helpers;

import carpet.CarpetSettings;
import carpet.utils.Messenger;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.utils.SoundPlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Map;

import static Carpet29Addition.RegistrationRules.switchBetweenLiveAndDeadCoralsAlarm;

public class CoralConvertHelper
{
    //珊瑚死活转换表（Map.of最多10个参数，也就是5对键值对，下面不能直接一直写下去，得用Map.entry()）
    private static final Map<Block, Block> coralDeadAlive = Map.ofEntries
            (
                    //活珊瑚块转死珊瑚块
                    Map.entry(Blocks.TUBE_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK),
                    Map.entry(Blocks.BRAIN_CORAL_BLOCK, Blocks.DEAD_BRAIN_CORAL_BLOCK),
                    Map.entry(Blocks.BUBBLE_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK),
                    Map.entry(Blocks.FIRE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK),
                    Map.entry(Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK),
                    //死珊瑚块转活珊瑚块
                    Map.entry(Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK),
                    Map.entry(Blocks.DEAD_BUBBLE_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK),
                    Map.entry(Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK),
                    Map.entry(Blocks.DEAD_TUBE_CORAL_BLOCK, Blocks.TUBE_CORAL_BLOCK),
                    Map.entry(Blocks.DEAD_HORN_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK),
                    //活珊瑚转死珊瑚
                    Map.entry(Blocks.TUBE_CORAL, Blocks.DEAD_TUBE_CORAL),
                    Map.entry(Blocks.BRAIN_CORAL, Blocks.DEAD_BRAIN_CORAL),
                    Map.entry(Blocks.BUBBLE_CORAL, Blocks.DEAD_BUBBLE_CORAL),
                    Map.entry(Blocks.FIRE_CORAL, Blocks.DEAD_FIRE_CORAL),
                    Map.entry(Blocks.HORN_CORAL, Blocks.DEAD_HORN_CORAL),
                    //死珊瑚转活珊瑚
                    Map.entry(Blocks.DEAD_FIRE_CORAL, Blocks.FIRE_CORAL),
                    Map.entry(Blocks.DEAD_BUBBLE_CORAL, Blocks.BUBBLE_CORAL),
                    Map.entry(Blocks.DEAD_BRAIN_CORAL, Blocks.BRAIN_CORAL),
                    Map.entry(Blocks.DEAD_TUBE_CORAL, Blocks.TUBE_CORAL),
                    Map.entry(Blocks.DEAD_HORN_CORAL, Blocks.HORN_CORAL),
                    //活珊瑚扇转死珊瑚扇
                    Map.entry(Blocks.TUBE_CORAL_FAN, Blocks.DEAD_TUBE_CORAL_FAN),
                    Map.entry(Blocks.BRAIN_CORAL_FAN, Blocks.DEAD_BRAIN_CORAL_FAN),
                    Map.entry(Blocks.BUBBLE_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL_FAN),
                    Map.entry(Blocks.FIRE_CORAL_FAN, Blocks.DEAD_FIRE_CORAL_FAN),
                    Map.entry(Blocks.HORN_CORAL_FAN, Blocks.DEAD_HORN_CORAL_FAN),
                    //死珊瑚扇转活珊瑚扇
                    Map.entry(Blocks.DEAD_FIRE_CORAL_FAN, Blocks.FIRE_CORAL_FAN),
                    Map.entry(Blocks.DEAD_BUBBLE_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN),
                    Map.entry(Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_FAN),
                    Map.entry(Blocks.DEAD_TUBE_CORAL_FAN, Blocks.TUBE_CORAL_FAN),
                    Map.entry(Blocks.DEAD_HORN_CORAL_FAN, Blocks.HORN_CORAL_FAN),
                    //活珊瑚墙扇转死珊瑚墙扇
                    Map.entry(Blocks.TUBE_CORAL_WALL_FAN, Blocks.DEAD_TUBE_CORAL_WALL_FAN),
                    Map.entry(Blocks.BRAIN_CORAL_WALL_FAN, Blocks.DEAD_BRAIN_CORAL_WALL_FAN),
                    Map.entry(Blocks.BUBBLE_CORAL_WALL_FAN, Blocks.DEAD_BUBBLE_CORAL_WALL_FAN),
                    Map.entry(Blocks.FIRE_CORAL_WALL_FAN, Blocks.DEAD_FIRE_CORAL_WALL_FAN),
                    Map.entry(Blocks.HORN_CORAL_WALL_FAN, Blocks.DEAD_HORN_CORAL_WALL_FAN),
                    //死珊瑚墙扇转活珊瑚墙扇
                    Map.entry(Blocks.DEAD_FIRE_CORAL_WALL_FAN, Blocks.FIRE_CORAL_WALL_FAN),
                    Map.entry(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, Blocks.BUBBLE_CORAL_WALL_FAN),
                    Map.entry(Blocks.DEAD_BRAIN_CORAL_WALL_FAN, Blocks.BRAIN_CORAL_WALL_FAN),
                    Map.entry(Blocks.DEAD_TUBE_CORAL_WALL_FAN, Blocks.TUBE_CORAL_WALL_FAN),
                    Map.entry(Blocks.DEAD_HORN_CORAL_WALL_FAN, Blocks.HORN_CORAL_WALL_FAN)
            );
    public static boolean DeadAliveConvertCreative(BlockState instance, Level level, Player player, BlockHitResult blockHitResult)
    {
        //排除非创造玩家、非空手的玩家和规则未开启的情况
        if(!player.isCreative() || !RegistrationRules.switchBetweenLiveAndDeadCorals || !player.getMainHandItem().isEmpty()){return false;}
        boolean previousSkipUpdates = CarpetSettings.impendingFillSkipUpdates.get();//Carpet自己也会在useItemOn期间设置这个标志，先记住原值
        CarpetSettings.impendingFillSkipUpdates.set(true);//转换期间抑制更新
        boolean result = DeadAlive(player,instance, level, blockHitResult);
        CarpetSettings.impendingFillSkipUpdates.set(previousSkipUpdates);//还原成进入前的值
        return result;
    }
    public static boolean DeadAlive(Player player,BlockState state, Level level, BlockHitResult hit)
    {
        Block block = state.getBlock();
        BlockPos pos = hit.getBlockPos();

        Block newBlock = coralDeadAlive.get(block);
        if(newBlock == null){return false;} //没这句其余所有的空手右键功能都会失效，因为没有对应的转换方块
        //以新方块的默认状态为底，把原状态里的属性（WATERLOGGED、FACING等）尽量拿过来
        //? if >=26.3{
        /*BlockState newState = newBlock.defaultBlockState().withPropertiesOf(state);
        *///?}
        //? if < 26.3{
        BlockState newState = newBlock.withPropertiesOf(state);
        //?}
        level.setBlock(pos, newState, Block.UPDATE_CLIENTS); //只同步客户端，不引发邻居更新
        level.setBlocksDirty(pos, state, newState);
        //悬浮提示要用翻译键只能用HoverEvent.ShowText(Component)
        MutableComponent tpButton = Component.literal(" [tp]")
                .withStyle(Style.EMPTY
                        .withColor(ChatFormatting.DARK_RED)
                        .withBold(true)
                        .withHoverEvent(showText(
                                        Component.translatable("Carpet29Addition.helpers.CoralConvert.translatable.tp")
                                                .withStyle(ChatFormatting.WHITE)
                                ))
                        .withClickEvent(runCommand(
                                        "/tp " + pos.getX() + " " + (pos.getY()+1) + " " + pos.getZ()//跳转到上方，防止被挤走
                                )));
        MutableComponent lookButton = Component.literal(" [look]")
                .withStyle(Style.EMPTY
                        .withColor(ChatFormatting.DARK_RED)
                        .withBold(true)
                        .withHoverEvent(showText(
                                        Component.translatable("Carpet29Addition.helpers.CoralConvert.translatable.look")
                                                .withStyle(ChatFormatting.WHITE)
                                ))
                        .withClickEvent(runCommand(
                                        "/player"+ " " + playerName(player) + " " + "look" + " " + "at" + " " + (pos.getX()+0.5) + " " + (pos.getY()+0.5) + " " + (pos.getZ()+0.5)
                                )));
        if(switchBetweenLiveAndDeadCoralsAlarm)
        {
            Messenger.m
                    (
                            player,
                            lookButton,
                            "w ",
                            tpButton,
                            "l " + " [" + pos.toShortString() + "]",
                            "w ,",
                            block.getName().withStyle(ChatFormatting.YELLOW),
                            "w  -> ",
                            newBlock.getName().withStyle(ChatFormatting.YELLOW)
                    );
            if (player instanceof ServerPlayer sp)//播放音效
            {
                SoundPlayer.alarmToPlayer(sp);
//                SoundPlayer.playTo(sp, SoundEvents.NOTE_BLOCK_BELL, SoundSource.BLOCKS,
//                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F, 1.0F);
            }
        }
        return true;
    }
    //悬浮文字：1.21.1 是 new HoverEvent(Action, value)，26.x 是 record 子类 HoverEvent.ShowText
    private static HoverEvent showText(Component text)
    {
        //? if < 26.1{
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, text);
        //?}else{
        /*return new HoverEvent.ShowText(text);
        *///?}
    }
    //点击执行指令：1.21.1 是 new ClickEvent(Action, value)，26.x 是 record 子类 ClickEvent.RunCommand
    private static ClickEvent runCommand(String command)
    {
        //? if < 26.1{
        return new ClickEvent(ClickEvent.Action.RUN_COMMAND, command);
        //?}else{
        /*return new ClickEvent.RunCommand(command);
        *///?}
    }
    //玩家名：1.21.1 只有 getScoreboardName()，26.x 有 getPlainTextName()
    private static String playerName(Player player)
    {
        //? if < 26.1{
        return player.getScoreboardName();
        //?}else{
        /*return player.getPlainTextName();
        *///?}
    }
}