//代码直接从carpet.Suggestion.HopperCounter里改过来

package Carpet29Addition.mixins;

import carpet.helpers.HopperCounter;
import carpet.utils.Messenger;

import Carpet29Addition.utils.rules.HopperCounterBoxLoaderInterface;

import it.unimi.dsi.fastutil.objects.Object2LongMap;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.DyeColor;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;

import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static carpet.helpers.HopperCounter.guessColor;

@Mixin(HopperCounter.class)
public abstract class HopperCounterCalculateBoxLoaderMixin implements HopperCounterBoxLoaderInterface
{
    @Shadow private long startMillis;
    @Shadow private long startTick;
    @Final @Shadow private String coloredName;
    @Final @Shadow public DyeColor color;
    @Final @Shadow private Object2LongMap<Item> counter;
    @Shadow public abstract long getTotalItems();

    //输出漏斗计数器时给每个物品加上打包机数量,realtime暂时用不上，先注释掉
    public List<Component> Carpet29Addition$formatWithBoxLoader(MinecraftServer server, boolean realTime, int box_Loader_Rate) //最后还有参数brief，我下面注释掉了，这里就先删了
    {
        long ticks = Math.max(realTime ? (System.currentTimeMillis() - startMillis) / 50 : server.overworld().getGameTime() - startTick, 1);
        if (startTick < 0)
        {

            /*    /log counter <羊毛颜色> 才用得到
            if (brief)
            {
                return Collections.singletonList
                        (
                        Messenger.c
                                   ("b" + coloredName,
                                    "w : ",
                                    "gi -, -/h, - min "
                                   )
                        );
            }
            */
            return Collections.singletonList(Messenger.c(coloredName, "w  hasn't started counting yet"));
        }
        long total = getTotalItems();
        if (total == 0)
        {
            /* /log counter 才用得到
            if (brief)
            {
                return Collections.singletonList(Messenger.c
                        ("b" + coloredName,
                         "w : ",
                         "wb 0",
                         "w , ",
                         "wb 0",
                         "w /h, ",
                         String.format("wb %.1f ", ticks / (20.0 * 60.0)),
                         "w min"));
            }
             */
            //这个不知道干嘛的，放着好了，可能是为了防止漏条件
            return Collections.singletonList
            (
                    Messenger.c
                    (
                            "w No items for ",
                            coloredName,
                            String.format("w  yet (%.2f min.%s)", ticks / (20.0 * 60.0), (realTime ? " - real time" : "")),
                            "nb  [X]", "^g reset", "!/counter " + color.getName() + " reset"
                    )
            );
        }
        //  /log counter ~ 才用得到
        /*
        if (brief)
        {
            return Collections.singletonList
                    (
                            Messenger.c
                                    (
                                            "b" + coloredName,
                                            "w : ",
                                            "wb " + total,
                                            "w , ",
                                            "wb " + (total * (20 * 60 * 60) / ticks),
                                            "w /h, ",
                                            String.format("wb %.1f ", ticks / (20.0 * 60.0)),
                                            "w min"
                                    )
                    );
        }
         */
        List<Component> items = new ArrayList<>();
        //这里输出什么，这里是漏斗计数器中物品的总数
        items.add
                (
                        Messenger.c
                                (
                                        "w Items for ",
                                        coloredName,
                                        "w  (",
                                        String.format("wb %.2f", ticks * 1.0 / (20 * 60)),
                                        "w  min" + (realTime ? " - real time" : "") + "), ",
                                        "w total: ",
                                        "wb " + total,
                                        "w , (",
                                        String.format("wb %.1f", total * 1.0 * (20 * 60 * 60) / ticks),
                                        "w /h):",
                                        "nb [X]", "^g reset", "!/counter " + color + " reset"
        ));
        items.addAll
                (counter.object2LongEntrySet().stream().sorted((e, f)
                -> Long.compare(f.getLongValue(), e.getLongValue())).map
                (e ->
                {
                    Item item = e.getKey();
                    MutableComponent itemName = Component.translatable(item.getDescriptionId());
                    Style itemStyle = itemName.getStyle();
                    TextColor color;
                    //? if < 26.1{
                    color = guessColor(item, server.registryAccess());
                    //?}else{
                    /*color = guessColor(item, server.overworld());
                    *///?}
                    itemName.setStyle((color != null) ? itemStyle.withColor(color) : itemStyle.withItalic(true));
                    long count = e.getLongValue();
                    //这里输出什么，这里是漏斗计数器每个物品的名字、总数、效率条目的字符串格式
                    return Messenger.c
                            (
                                    "g - ",
                                    itemName,//没有加颜色就是默认白色
                                    "g : ",
                                    "wb " + count,
                                    "g , ",
                                    String.format("wb %.1f", count * (20.0 * 60.0 * 60.0) / ticks),
                                    "w /h",
                                    "g , ",
                                    "wb " + box_Loader_Rate,
                                    Component.translatable("Carpet29Addition.mixins.HopperCounterCalculateBoxLoaderMixin.box_loader_rate").withStyle(Messenger.parseStyle("w")),
                                    Component.translatable("Carpet29Addition.mixins.HopperCounterCalculateBoxLoaderMixin.box_loader_rate_colon").withStyle(Messenger.parseStyle("g")),
                                    String.format("wb %.0f",Math.ceil((double) count * 8.0 / ((double) ticks * box_Loader_Rate)))   //完整的是count * (20.0 * 60.0 * 60.0) / ticks /(box_Loader_Rate * 9000L)，自动简化了
                            );
                }
                ).toList()
                );
        return items;
    }
}