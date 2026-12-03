package place.uberhard.client.DataGenProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import place.uberhard.reg.UberBlocks;
import place.uberhard.reg.UberItems;

import java.util.concurrent.CompletableFuture;

public class UberBlockLootTableProvider extends FabricBlockLootSubProvider {
    public UberBlockLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(dataOutput, registriesFuture);
    }

    @Override
    public void generate() {

        dropSelf(UberBlocks.ADOBE);

        add(UberBlocks.KILN_CAMPFIRE, LootTable.lootTable().withPool(applyExplosionCondition(Items.CHARCOAL, LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(2))
                        .add(LootItem.lootTableItem(Items.CHARCOAL)))
                ).withPool(
                applyExplosionCondition(UberItems.ADOBE_BALL, LootPool.lootPool()
                        .setRolls(ContextIntProviders.between(9, 13)))
                        .add(LootItem.lootTableItem(UberItems.ADOBE_BALL))
                )
        );


        add(UberBlocks.ADOBE_CRUCIBLE, LootTable.lootTable().withPool(applyExplosionCondition(UberItems.ADOBE_BALL, LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(3))
                        .add(LootItem.lootTableItem(UberItems.ADOBE_BALL)))
                )
        );

        add(UberBlocks.CERAMIC_CRUCIBLE, LootTable.lootTable().withPool(applyExplosionCondition(Items.BRICK, LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(3))
                        .add(LootItem.lootTableItem(Items.BRICK)))
                )
        );

    }
}
