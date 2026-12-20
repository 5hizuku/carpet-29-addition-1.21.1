package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.helpers.ContainerCounterHelper;
import Carpet29Addition.helpers.ContainerCounterHelper.Fill;
import Carpet29Addition.utils.rules.HopperCounterParseBoxTypeInterface;

import carpet.CarpetSettings;
import carpet.helpers.HopperCounter;

import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
//? if >= 26.1{
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}
import net.minecraft.world.item.component.ItemContainerContents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.helpers.ContainerCounterHelper.fillOf;
import static Carpet29Addition.helpers.ContainerCounterHelper.getBoxContents;
import static Carpet29Addition.helpers.ContainerCounterHelper.isSameItemAndComponents;

@Mixin(HopperCounter.class)
public class HopperCounterParseBoxTypeMixin implements HopperCounterParseBoxTypeInterface
{
    @Unique
    int[] boxType = {0, 0, 0, 0, 0, 0};//{盒子总数（0）、空盒（1）、不满盒（2）、满盒（3）、纯盒（4）、杂盒（5）}总共6个数据
    @Inject(method = "add", at = @At("HEAD"))
    private void Parse(MinecraftServer server, ItemStack stack, CallbackInfo ci)
    {
        if (!(RegistrationRules.hopperCounterParseBoxType && CarpetSettings.hopperCounters)) return;
        if(!ContainerCounterHelper.isShulkerBox(stack)) return;

        boxType[0] += stack.getCount();
        //直接读 CONTAINER 组件，不再 new SimpleContainer 拷贝一遍（这里每个盒子都会走一次）
        ItemContainerContents contents = getBoxContents(stack);

        //空盒、不满盒、满盒：等价于原版红石信号的 0、1~14、15
        Fill fill = fillOf(contents);
        if (fill == Fill.EMPTY) boxType[1] += stack.getCount();
        else if (fill == Fill.FULL) boxType[3] += stack.getCount();
        else boxType[2] += stack.getCount();

        //纯盒 / 杂盒：以第一个非空槽位为基准，比较后面每个非空槽位的“物品 + 组件”
        //? if < 26.1{
        ItemStack key = null;
        boolean pure = true;
        for (ItemStack slot : contents.nonEmptyStream().toList())
        {
            if (slot.isEmpty()) continue;
            if (key == null)//第一个非空槽位
            {
                key = slot;
                continue;
            }
            if (!isSameItemAndComponents(key, slot))//有任意一个不同就是杂盒
            {
                pure = false;
                break;
            }
        }
        //?}else{
        /*ItemStackTemplate key = null;
        boolean pure = true;
        for (ItemStackTemplate slot : contents.nonEmptyItems())
        {
            if (key == null)//第一个非空槽位
            {
                key = slot;
                continue;
            }
            if (!isSameItemAndComponents(key, slot))//有任意一个不同就是杂盒
            {
                pure = false;
                break;
            }
        }
        *///?}
        if (key != null)//空盒不算纯盒（key 从未被赋值）
        {
            if (pure) boxType[4] += stack.getCount();
            else boxType[5] += stack.getCount();
        }
    }
    @Override
    public int[] Carpet29Addition$boxType() {return this.boxType;}
}
