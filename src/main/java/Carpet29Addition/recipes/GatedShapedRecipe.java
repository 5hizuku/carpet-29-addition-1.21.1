package Carpet29Addition.recipes;
//这个import要留着别删
import Carpet29Addition.RegistrationRules;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

//? if < 26.1{
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
//?}
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
//? if >= 26.1{
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
//? if >= 26.1{
/*import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
*///?}
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.NonNull;

//一条"被规则把门的有序合成表"：材料必须按 pattern 的图案摆放（支持平移）
public class GatedShapedRecipe
//? if < 26.1{
        implements CraftingRecipe
//?}else{
        /*extends NormalCraftingRecipe
        *///?}
{
    private final String gate;                  //规则名，空串 = 不受控
    private final ShapedRecipePattern pattern;  //图案（原版封装：存形状+符号表+平移匹配）
    //? if < 26.1{
    //1.21.1 没有 CommonInfo / CraftingBookInfo，这些字段自己存
    private final boolean showNotification;
    private final CraftingBookCategory category;
    private final String group;
    private final ItemStack result;             //产物
    //?}else{
    /*private final ItemStackTemplate result;     //产物模板
    *///?}

    // ========== 构造器 ==========
    //? if < 26.1{
    //给 JSON codec 和网络通道共用：字段散着进来，直接存下
    public GatedShapedRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ShapedRecipePattern pattern, ItemStack result)
    {
        this.gate = gate;
        this.showNotification = showNotification;
        this.category = category;
        this.group = group;
        this.pattern = pattern;
        this.result = result;
    }
    //?}else{
    /*//给 JSON codec 用的构造器：散字段进来，先组装成基类要的两个信息盒
    public GatedShapedRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        this(gate, new Recipe.CommonInfo(showNotification), new CraftingRecipe.CraftingBookInfo(category, group), pattern, result);
    }

    //给网络通道用的构造器：信息盒已组装好
    public GatedShapedRecipe(String gate, Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        super(commonInfo, bookInfo);
        this.gate = gate;
        this.pattern = pattern;
        this.result = result;
    }
    *///?}

    // ========== 通道一：JSON -> Java ==========
    public static final MapCodec<GatedShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    //? if < 26.1{
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(GatedShapedRecipe::showNotification),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(GatedShapedRecipe::category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(GatedShapedRecipe::getGroup),
                    //注意：ShapedRecipePattern.MAP_CODEC 不加 fieldOf ——它的 "pattern" 和 "key"
                    //两个字段直接平铺到配方 JSON 顶层，和原版 ShapedRecipe 的 JSON 长得一模一样
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStack.CODEC.fieldOf("result").forGetter(r -> r.result)
                    //?}else{
                    /*Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.commonInfo.showNotification()),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(NormalCraftingRecipe::category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(NormalCraftingRecipe::group),
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStackTemplate.MAP_CODEC.fieldOf("result").forGetter(r -> r.result)
                    *///?}
            ).apply(instance, GatedShapedRecipe::new)
    );

    // ========== 通道二：网络包 <-> Java ==========
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapedRecipe::write,
            GatedShapedRecipe::read
    );

    //? if < 26.1{
    private static void write(RegistryFriendlyByteBuf buf, GatedShapedRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        buf.writeBoolean(recipe.showNotification);
        buf.writeEnum(recipe.category);
        buf.writeUtf(recipe.group);
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStack.STREAM_CODEC.encode(buf, recipe.result);
    }

    private static GatedShapedRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        boolean showNotification = buf.readBoolean();
        CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
        String group = buf.readUtf();
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        return new GatedShapedRecipe(gate, showNotification, category, group, pattern, result);
    }
    //?}else{
    /*private static void write(RegistryFriendlyByteBuf buf, GatedShapedRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        Recipe.CommonInfo.STREAM_CODEC.encode(buf, recipe.commonInfo);
        CraftingRecipe.CraftingBookInfo.STREAM_CODEC.encode(buf, recipe.bookInfo);
        //图案也有现成的 STREAM_CODEC，宽高和材料序列它自己写
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
    }

    private static GatedShapedRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        Recipe.CommonInfo commonInfo = Recipe.CommonInfo.STREAM_CODEC.decode(buf);
        CraftingRecipe.CraftingBookInfo bookInfo = CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        return new GatedShapedRecipe(gate, commonInfo, bookInfo, pattern, result);
    }
    *///?}

    //翻译官打包盒（和有序版完全同款的一行）
    //? if < 26.1{
    public static final RecipeSerializer<GatedShapedRecipe> SERIALIZER = new RecipeSerializer<GatedShapedRecipe>()
    {
        @Override
        public MapCodec<GatedShapedRecipe> codec() {return MAP_CODEC;}

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> streamCodec() {return STREAM_CODEC;}
    };
    //?}else{
    /*public static final RecipeSerializer<GatedShapedRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    *///?}

    //第一道门规则开关，第二道门图案平移匹配（原版实现，零自己写的匹配逻辑）
    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level)
    {
        if (!gateOpen()) return false;
        return pattern.matches(input);
    }

    private boolean gateOpen()
    {
        //? if>=26.4{
        /*if("iciclesCraftIntoIce".equals(gate))return RegistrationRules.iciclesCraftIntoIce;
        if("iciclesCraftIntoIceCrystal".equals(gate))return RegistrationRules.iciclesCraftIntoIceCrystal;
        *///?}
        return true;
    }

    //? if < 26.1{
    @Override
    public ItemStack assemble(@NonNull CraftingInput input, HolderLookup.Provider registries) {return result.copy();}

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {return result.copy();}

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= pattern.width() && height >= pattern.height();
    }

    @Override
    public @NonNull NonNullList<net.minecraft.world.item.crafting.Ingredient> getIngredients() {return pattern.ingredients();}

    @Override
    public @NonNull CraftingBookCategory category() {return category;}

    @Override
    public @NonNull String getGroup() {return group;}

    @Override
    public boolean showNotification() {return showNotification;}
    //?}else{
    /*@Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input) {return result.create();}

    //图案摆放信息：pattern.ingredients()返回List<Optional<Ingredient>>，
    //图案里空格的位置正好是Optional.empty()，直接丢给createFromOptionals
    @Override
    protected @NonNull PlacementInfo createPlacementInfo() {return PlacementInfo.createFromOptionals(pattern.ingredients());}
    *///?}

    @Override
    public @NonNull RecipeSerializer<GatedShapedRecipe> getSerializer() {return SERIALIZER;}
}
