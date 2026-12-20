package Carpet29Addition.recipes;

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
import net.minecraft.world.item.crafting.Ingredient;
//? if >= 26.1{
/*import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
*///?}
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

//一条"被规则把门的合成表"：gate写哪个规则名，就归哪条规则管
//26.x 继承 NormalCraftingRecipe；1.21.1 直接实现 CraftingRecipe
public class GatedShapelessRecipe
//? if < 26.1{
        implements CraftingRecipe
//?}else{
        /*extends NormalCraftingRecipe
        *///?}
{
    private final String gate;                  //JSON的"gate"字段：存规则名，空串 = 不受控
    //? if < 26.1{
    //1.21.1 没有 CommonInfo / CraftingBookInfo，这些字段自己存
    private final boolean showNotification;
    private final CraftingBookCategory category;
    private final String group;
    private final ItemStack result;             //产物
    //?}else{
    /*private final ItemStackTemplate result;     //产物模板（26.x产物都是模板，合成时才create()成真物品）
    *///?}
    private final List<Ingredient> ingredients; //材料列表

    // ========== 构造器 ==========
    //? if < 26.1{
    //给 JSON codec 和网络通道共用：字段散着进来，直接存下
    public GatedShapelessRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ItemStack result, List<Ingredient> ingredients)
    {
        this.gate = gate;
        this.showNotification = showNotification;
        this.category = category;
        this.group = group;
        this.result = result;
        this.ingredients = ingredients;
    }
    //?}else{
    /*//给JSON codec用的构造器：字段还是散的，进来先组装成基类要的两个"信息盒"
    public GatedShapelessRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ItemStackTemplate result, List<Ingredient> ingredients)
    {
        //CommonInfo装"要不要在配方书弹通知"；CraftingBookInfo装"分栏 + 分组"
        this(gate, new Recipe.CommonInfo(showNotification), new CraftingRecipe.CraftingBookInfo(category, group), result, ingredients);
    }

    //给网络通道用的构造器：信息盒已组装好，直接递给基类
    public GatedShapelessRecipe(String gate, Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result, List<Ingredient> ingredients)
    {
        super(commonInfo, bookInfo);
        this.gate = gate;
        this.result = result;
        this.ingredients = ingredients;
    }
    *///?}

    // ========== 通道一：JSON -> Java ==========
    public static final MapCodec<GatedShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    //可以不写，默认空串 = 永远放行的普通配方
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    //? if < 26.1{
                    //可以不写，默认true
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(GatedShapelessRecipe::showNotification),
                    //必填："building"/"redstone"/"equipment"/"misc"
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(GatedShapelessRecipe::category),
                    //可以不写，默认空串
                    Codec.STRING.optionalFieldOf("group", "").forGetter(GatedShapelessRecipe::getGroup),
                    //产物 {"id": "...", "count": 9}
                    ItemStack.CODEC.fieldOf("result").forGetter(r -> r.result),
                    //材料列表
                    Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
                    //?}else{
                    /*Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.commonInfo.showNotification()),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(NormalCraftingRecipe::category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(NormalCraftingRecipe::group),
                    ItemStackTemplate.MAP_CODEC.fieldOf("result").forGetter(r -> r.result),
                    Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
                    *///?}
            ).apply(instance, GatedShapelessRecipe::new)
    );

    // ========== 通道二：网络包 <-> Java 对象（同步给客户端配方书用） ==========
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapelessRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapelessRecipe::write,
            GatedShapelessRecipe::read
    );

    //? if < 26.1{
    private static void write(RegistryFriendlyByteBuf buf, GatedShapelessRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        buf.writeBoolean(recipe.showNotification);
        buf.writeEnum(recipe.category);
        buf.writeUtf(recipe.group);
        ItemStack.STREAM_CODEC.encode(buf, recipe.result);
        buf.writeVarInt(recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients)
        {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    private static GatedShapelessRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        boolean showNotification = buf.readBoolean();
        CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
        String group = buf.readUtf();
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        int count = buf.readVarInt();
        List<Ingredient> ingredients = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return new GatedShapelessRecipe(gate, showNotification, category, group, result, ingredients);
    }
    //?}else{
    /*private static void write(RegistryFriendlyByteBuf buf, GatedShapelessRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        Recipe.CommonInfo.STREAM_CODEC.encode(buf, recipe.commonInfo);
        CraftingRecipe.CraftingBookInfo.STREAM_CODEC.encode(buf, recipe.bookInfo);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
        buf.writeVarInt(recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients)
        {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    private static GatedShapelessRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        Recipe.CommonInfo commonInfo = Recipe.CommonInfo.STREAM_CODEC.decode(buf);
        CraftingRecipe.CraftingBookInfo bookInfo = CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        int count = buf.readVarInt();
        List<Ingredient> ingredients = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return new GatedShapelessRecipe(gate, commonInfo, bookInfo, result, ingredients);
    }
    *///?}

    //翻译官打包盒
    //? if < 26.1{
    public static final RecipeSerializer<GatedShapelessRecipe> SERIALIZER = new RecipeSerializer<GatedShapelessRecipe>()
    {
        @Override
        public MapCodec<GatedShapelessRecipe> codec() {return MAP_CODEC;}

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GatedShapelessRecipe> streamCodec() {return STREAM_CODEC;}
    };
    //?}else{
    /*public static final RecipeSerializer<GatedShapelessRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    *///?}

    //服务端每次合成格变动都调这里：先查规则开关，再配材料
    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level)
    {
        if (!gateOpen()) return false;
        return matchesIngredients(input);
    }

    //把 JSON 里的规则名翻译成 RegistrationRules 的静态字段值，以后加配方就加一行
    private boolean gateOpen()
    {
        //想让无序配方归别的规则管，这里加 if 就行
        if("usefulResinClump".equals(gate))return RegistrationRules.usefulResinClump;
        if("iceBreakdown".equals(gate))return RegistrationRules.iceBreakdown;
        return true;
    }

    //无序合成匹配：格子里的物品和配方材料两两配对
    private boolean matchesIngredients(CraftingInput input)
    {
        List<ItemStack> placed = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++)
        {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) placed.add(stack);
        }
        if (placed.size() != ingredients.size()) return false;
        boolean[] claimed = new boolean[placed.size()];
        for (Ingredient ingredient : ingredients)
        {
            boolean found = false;
            for (int i = 0; i < placed.size(); i++)
            {
                if (!claimed[i] && ingredient.test(placed.get(i)))
                {
                    claimed[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    //? if < 26.1{
    //拿走产物时生成物品
    @Override
    public ItemStack assemble(@NonNull CraftingInput input, HolderLookup.Provider registries){return result.copy();}

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries){return result.copy();}

    @Override
    public boolean canCraftInDimensions(int width, int height){return width * height >= ingredients.size();}

    @Override
    public @NonNull NonNullList<Ingredient> getIngredients()
    {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return list;
    }

    @Override
    public @NonNull CraftingBookCategory category(){return category;}

    @Override
    public @NonNull String getGroup(){return group;}

    @Override
    public boolean showNotification(){return showNotification;}
    //?}else{
    /*//拿走产物时生成物品：模板.create() 每次生成全新的栈（26.x 单参数！）
    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input){return result.create();}

    //26.x 新增的抽象方法：告诉配方书"材料该怎么摆进格子"，无序配方直接把材料列表丢给它
    @Override
    protected @NonNull PlacementInfo createPlacementInfo(){return PlacementInfo.create(ingredients);}
    *///?}

    //告诉框架"翻译官"是谁（返回类型必须带泛型约束，这是之前冲突报错的原因）
    @Override
    public @NonNull RecipeSerializer<GatedShapelessRecipe> getSerializer(){return SERIALIZER;}
}
