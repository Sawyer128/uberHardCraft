package place.uberhard.client.DataGenProviders;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import place.uberhard.UberHardCraft;
import place.uberhard.data.UberToolParts;
import place.uberhard.recipes.UberToolRecipeBuilder;
import place.uberhard.reg.UberBlocks;
import place.uberhard.reg.UberItemIds;
import place.uberhard.reg.UberItems;

public class UberRecipeProvider extends FabricRecipeProvider {



    public UberRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registryLookup, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                HolderLookup.RegistryLookup<Item> itemLookup = registryLookup.lookupOrThrow(Registries.ITEM);

                Collection<ResourceKey<Item>> TOOL_HEADS = UberToolParts.TOOL_HEAD_QUALITIES.keySet();
                for (ResourceKey<Item> toolHeadId : TOOL_HEADS) {
                    Item toolHeadItem = BuiltInRegistries.ITEM.getValue(toolHeadId);
                    if (toolHeadItem == null) return;
                    UberToolRecipeBuilder.toolqual(itemLookup, RecipeCategory.TOOLS, UberToolParts.getTool(toolHeadItem))
                            .requires(UberItemTagProvider.ATTACHERS)
                            .requires(UberItemTagProvider.HANDLES)
                            .requires(toolHeadItem)
                            .unlockedBy(getHasName(toolHeadItem), has(toolHeadItem))
                            .save(output);

                    //shapeless(RecipeCategory.TOOLS, UberToolParts.getTool(toolHeadItem))
                }

                shaped(RecipeCategory.TOOLS, UberItems.COPPER_ROD)
                        .pattern("n")
                        .pattern("n")
                        .pattern("n")
                        .define('n', Items.COPPER_NUGGET)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Items.COPPER_NUGGET), has(Items.COPPER_NUGGET))
                        .save(output);
                shaped(RecipeCategory.TOOLS, UberItems.GOLD_ROD)
                        .pattern("n")
                        .pattern("n")
                        .pattern("n")
                        .define('n', Items.GOLD_NUGGET)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                        .save(output);
                shaped(RecipeCategory.TOOLS, UberItems.IRON_ROD)
                        .pattern("n")
                        .pattern("n")
                        .pattern("n")
                        .define('n', Items.IRON_NUGGET)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Items.IRON_NUGGET), has(Items.IRON_NUGGET))
                        .save(output);

                shaped(RecipeCategory.MISC, UberBlocks.ADOBE)
                        .pattern("aa")
                        .pattern("aa")
                        .define('a', UberItems.ADOBE_BALL)
                        .group("multi_bench")
                        .unlockedBy(getHasName(UberItems.ADOBE_BALL), has(UberItems.ADOBE_BALL))
                        .save(output);

                shapeless(RecipeCategory.MISC, UberItems.ADOBE_BALL, 3)
                        .requires(Items.CLAY_BALL, 3)
                        .requires(Items.WHEAT)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(output);

                shapeless(RecipeCategory.MISC, UberItems.ADOBE_BALL, 4)
                        .requires(UberBlocks.ADOBE)
                        .unlockedBy(getHasName(UberBlocks.ADOBE), has(UberBlocks.ADOBE))
                        .save(output, "adobe_balls_from_block");

                shaped(RecipeCategory.MISC, UberItems.ADOBE_KILN)
                        .pattern(" a ")
                        .pattern("a a")
                        .pattern(" a ")
                        .define('a', UberBlocks.ADOBE)
                        .group("multi_bench")
                        .unlockedBy(getHasName(UberBlocks.ADOBE), has(UberBlocks.ADOBE))
                        .save(output);

                shaped(RecipeCategory.MISC, UberItems.CLAY_CRUCIBLE)
                        .pattern("c ")
                        .pattern("cc")
                        .define('c', Items.CLAY_BALL)
                        .group("multi_bench")
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(output);

                smeltingResultFromBase(UberBlocks.CERAMIC_CRUCIBLE, UberItems.CLAY_CRUCIBLE);

                shaped(RecipeCategory.MISC, UberBlocks.ADOBE_CRUCIBLE)
                        .pattern("a ")
                        .pattern("aa")
                        .define('a', UberItems.ADOBE_BALL)
                        .group("multi_bench")
                        .unlockedBy(getHasName(UberItems.ADOBE_BALL), has(UberItems.ADOBE_BALL))
                        .save(output);



            }
        };
    }

    @Override
    public String getName() {
        return "UberRecipeProvider";
    }

}
