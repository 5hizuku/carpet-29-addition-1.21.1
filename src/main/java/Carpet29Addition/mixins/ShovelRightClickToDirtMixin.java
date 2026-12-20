package Carpet29Addition.mixins;

import java.util.List;
import java.util.Map;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
//? if >=26.3{
/*import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
*///?}


import net.minecraft.sounds.SoundEvents;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=26.3{
/*import net.minecraft.world.item.component.BlockTransformers;
*///?}
//? if < 26.3{
import net.minecraft.world.item.ShovelItem;
//?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.shovelRightClickToDirt;

/*
想要铲子右键土径变成泥土
要修改的类是transformBlock方法，要往里面加一个土径变泥土的转换逻辑，并且要限制玩家拿着铲子右键
*/
//? if >=26.3{
/*@Mixin(BlockTransformer.class)
public class ShovelRightClickToDirtMixin
{
    @Unique
    private static BlockTransformer carpet29Addition$dirtPathTransformer;

    //土径变泥土的转换逻辑
    @Unique
    private static BlockTransformer carpet29Addition$dirtPathTransformer()
    {
        if (carpet29Addition$dirtPathTransformer == null)
        {
            carpet29Addition$dirtPathTransformer = new BlockTransformer
                    (
                            ImmutableList.of
                                    (
                                            BlockTransformer.BlockTransformData.builder
                                                            (
                                                                    BlockPredicate.matchesBlocks(Blocks.DIRT_PATH), //当前方块为土径
                                                                    Blocks.DIRT //目标方块是泥土
                                                            )
                                                    .sound(SoundEvents.SHOVEL_FLATTEN) //播放铲子铲平音效
                                                    .disallowedFaces(List.of(Direction.DOWN)) //底部右键不生效
                                                    .build() //转化
                                    )
                    );
        }
        return carpet29Addition$dirtPathTransformer;
    }
    //判断触发条件，也就是玩家拿着铲子对着右键
    @Inject
            (
                    method = "transformBlock",
                    at = @At("HEAD"),
                    cancellable = true
            )
    private void carpet29Addition$shovelDirtPathToDirt(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir)
    {
        if (!shovelRightClickToDirt) {return;}//检测规则启动
        BlockTransformer rule = carpet29Addition$dirtPathTransformer();
        if ((Object) this == rule) {return;}//防止自己调自己时无限递归
        ItemStack stack = context.getItemInHand(); //获取主手物品
        Holder<BlockTransformer> transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null || !transformer.is(BlockTransformers.SHOVEL)) {return;}//检测铲子
        Player player = context.getPlayer();
        if (player != null && (  player.isCreative() || player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && player.isSecondaryUseActive())){return;}//排除非生存模式的玩家和玩家在生存模式中下蹲时右键土径的情况
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.DIRT_PATH)) {return;}//检测土径
        cir.setReturnValue(rule.transformBlock(context)); //走原版的逻辑
    }
}
*///?}

//? if < 26.3{
@Mixin(ShovelItem.class)
public class ShovelRightClickToDirtMixin
{
    @Shadow
    @Final
    protected static Map<Block, BlockState> FLATTENABLES;
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addCustomFlattenable(CallbackInfo ci)
    {
        FLATTENABLES.put(Blocks.DIRT_PATH, Blocks.DIRT.defaultBlockState());
    }
}
//?}