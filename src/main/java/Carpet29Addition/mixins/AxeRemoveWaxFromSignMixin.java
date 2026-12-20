package Carpet29Addition.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.axeRemoveWaxFromSign;
import static Carpet29Addition.RegistrationRules.axeRemoveWaxFromSignConsumesDurability;

@Mixin(SignBlock.class)
public class AxeRemoveWaxFromSignMixin
{
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    public void useItemOn
            (
                    ItemStack itemStack,
                    BlockState state,
                    Level level,
                    BlockPos pos,
                    Player player,
                    InteractionHand hand,
                    BlockHitResult hitResult,
                    CallbackInfoReturnable<InteractionResult> cir
            )
    {
        if(!axeRemoveWaxFromSign)return;
        if (!(level instanceof ServerLevel serverLevel))return;
        if
        (
                (itemStack.is(ItemTags.AXES))//玩家手上拿的是斧头并且右键的方块是告示牌
                && level.getBlockEntity(pos) instanceof SignBlockEntity signBlockEntity //这里不能用pos.……，因为pos是绑定维度的
                && signBlockEntity.isWaxed()//告示牌有涂蜡，没这句的话拿着斧头的时候没法打开编辑界面
        )
        {
            signBlockEntity.setWaxed(false);
            serverLevel.playSound(null, signBlockEntity.getBlockPos(), signBlockEntity.getSignInteractionFailedSoundEvent(), SoundSource.BLOCKS);
            if(axeRemoveWaxFromSignConsumesDurability)//默认不会消耗耐久，由规则控制是否消耗耐久
            {//用斧头刮个蜡能耗啥耐久啊我靠
                //? if < 26.1{
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                //?}else{
                /*itemStack.hurtAndBreak(1, player, hand);
                *///?}
            }
            //? if < 26.1{
            cir.setReturnValue(InteractionResult.SUCCESS);
            //?}else{
            /*cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
            *///?}
        }
    }
}
