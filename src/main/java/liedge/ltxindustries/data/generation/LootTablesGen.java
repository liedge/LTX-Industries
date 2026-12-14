package liedge.ltxindustries.data.generation;

import liedge.limacore.data.generation.loot.LimaBlockLootSubProvider;
import liedge.limacore.data.generation.loot.LimaLootSubProvider;
import liedge.limacore.data.generation.loot.LimaLootTableProvider;
import liedge.limacore.util.LimaLootUtil;
import liedge.limacore.world.loot.level.DispatchLevelBasedValue;
import liedge.limacore.world.loot.number.ToolEnchantmentLevel;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.advancements.criterion.GrenadeElementSubPredicate;
import liedge.ltxindustries.lib.upgrades.effect.MiningWeight;
import liedge.ltxindustries.lib.weapons.GrenadeType;
import liedge.ltxindustries.registry.bootstrap.LTXIEnchantments;
import liedge.ltxindustries.registry.game.LTXIBlocks;
import liedge.ltxindustries.registry.game.LTXIItems;
import liedge.ltxindustries.registry.game.LTXIMobEffects;
import liedge.ltxindustries.world.loot.ElectroMinerLootEntry;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.MobEffectsPredicate;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.FillPlayerHead;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.loot.CanItemPerformAbility;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static liedge.limacore.util.LimaLootUtil.needsEntityTag;
import static liedge.limacore.util.LimaLootUtil.needsEntityType;
import static liedge.ltxindustries.registry.LTXILootTables.*;
import static liedge.ltxindustries.registry.game.LTXIBlocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_2;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES;

class LootTablesGen extends LimaLootTableProvider
{
    LootTablesGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, List.of(
                new SubProviderEntry(EntityBonusDrops::new, LootContextParamSets.ENTITY),
                new SubProviderEntry(BlockDrops::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(BlockInteractDrops::new, LootContextParamSets.BLOCK_INTERACT),
                new SubProviderEntry(VoidOreTables::new, LootContextParamSets.BLOCK)
        ));
    }

    private static class EntityBonusDrops extends LimaLootSubProvider
    {
        EntityBonusDrops(HolderLookup.Provider registries)
        {
            super(registries);
        }

        @Override
        protected void generateTables()
        {
            HolderGetter<EntityType<?>> entities = registries.lookupOrThrow(Registries.ENTITY_TYPE);
            Holder<Enchantment> razorEnchantment = registries.holderOrThrow(LTXIEnchantments.RAZOR);

            LootItemCondition.Builder acidFinalBlow = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity().subPredicate(new GrenadeElementSubPredicate(GrenadeType.ACID)));
            MobEffectsPredicate.MobEffectInstancePredicate amp2 = new MobEffectsPredicate.MobEffectInstancePredicate(MinMaxBounds.Ints.atLeast(2), MinMaxBounds.Ints.ANY, Optional.empty(), Optional.empty());
            LootItemCondition.Builder corrodingCheck = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().effects(
                    MobEffectsPredicate.Builder.effects().and(LTXIMobEffects.CORROSIVE, amp2)));
            LootPool.Builder wardenDrops = LootPool.lootPool()
                    .when(needsEntityType(EntityType.WARDEN))
                    .when(AnyOfCondition.anyOf(acidFinalBlow, corrodingCheck))
                    .add(lootItem(LTXIItems.GLOOM_WEAPON_CHEMICAL));

            addTable(ENTITY_EXTRA_DROPS, LootTable.lootTable()
                    .withPool(wardenDrops));

            // Razor enchantment loot table
            LootPool.Builder razorGeneralHeads = LootPool.lootPool()
                    .when(LimaLootUtil.randomChanceLinearEnchantBonus(razorEnchantment, 0f, 0.1f))
                    .add(lootItem(Items.ZOMBIE_HEAD).when(needsEntityTag(entities, EntityTypeTags.ZOMBIES)))
                    .add(lootItem(Items.SKELETON_SKULL).when(needsEntityTag(entities, EntityTypeTags.SKELETONS)).when(needsEntityType(EntityType.WITHER_SKELETON).invert()))
                    .add(lootItem(Items.CREEPER_HEAD).when(needsEntityType(EntityType.CREEPER)))
                    .add(lootItem(Items.PIGLIN_HEAD).when(needsEntityType(EntityType.PIGLIN)))
                    .add(lootItem(Items.WITHER_SKELETON_SKULL).when(needsEntityType(EntityType.WITHER_SKELETON)))
                    .add(lootItem(Items.PLAYER_HEAD).when(needsEntityType(EntityType.PLAYER)).apply(FillPlayerHead.fillPlayerHead(LootContext.EntityTarget.THIS)));
            LootPool.Builder razorDragonHead = LootPool.lootPool()
                    .when(needsEntityType(EntityType.ENDER_DRAGON))
                    .when(LimaLootUtil.randomChanceWithEnchantBonus(razorEnchantment, 0f, DispatchLevelBasedValue.create(4, LevelBasedValue.constant(0), null, LevelBasedValue.constant(0.5f), LevelBasedValue.constant(1))))
                    .add(lootItem(Items.DRAGON_HEAD));
            LootPool.Builder razorRabbitFoot = LootPool.lootPool()
                    .when(needsEntityType(EntityType.RABBIT))
                    .when(LimaLootUtil.randomChanceLinearEnchantBonus(razorEnchantment, 0f, 0.33f))
                    .add(lootItem(Items.RABBIT_FOOT));
            addTable(RAZOR_LOOT_TABLE, LootTable.lootTable().withPool(razorGeneralHeads).withPool(razorDragonHead).withPool(razorRabbitFoot));
        }
    }

    private static class BlockDrops extends LimaBlockLootSubProvider
    {
        BlockDrops(HolderLookup.Provider provider)
        {
            super(provider, LTXIndustries.MODID);
        }

        @Override
        protected void generate()
        {
            // Enchantments
            Holder<Enchantment> fortune = registries.holderOrThrow(Enchantments.FORTUNE);

            oreDrop(TITANIUM_ORE, LTXIItems.RAW_TITANIUM);
            oreDrop(DEEPSLATE_TITANIUM_ORE, LTXIItems.RAW_TITANIUM);
            oreDrop(SILVER_ORE, LTXIItems.RAW_SILVER);
            oreDrop(DEEPSLATE_SILVER_ORE, LTXIItems.RAW_SILVER);
            oreDrop(NIOBIUM_ORE, LTXIItems.RAW_NIOBIUM);

            dropSelf(RAW_TITANIUM_BLOCK,
                    RAW_SILVER_BLOCK,
                    RAW_NIOBIUM_BLOCK,
                    TITANIUM_BLOCK,
                    SILVER_BLOCK,
                    NIOBIUM_BLOCK,
                    SLATESTEEL_BLOCK);
            oreCluster(RAW_TITANIUM_CLUSTER, LTXIItems.RAW_TITANIUM);
            oreCluster(RAW_SILVER_CLUSTER, LTXIItems.RAW_SILVER);
            oreCluster(RAW_NIOBIUM_CLUSTER, LTXIItems.RAW_NIOBIUM);

            dropSelf(PERIDOTITE, PERIDOTITE_STAIRS, PERIDOTITE_SLAB, PERIDOTITE_WALL,
                    POLISHED_PERIDOTITE, POLISHED_PERIDOTITE_STAIRS, POLISHED_PERIDOTITE_SLAB, POLISHED_PERIDOTITE_WALL);
            dropSelf(NEON_LIGHTS.values());
            dropSelf(TITANIUM_PANEL, SMOOTH_TITANIUM_PANEL, TILED_TITANIUM_PANEL, TITANIUM_GLASS, GLACIA_GLASS, SLATESTEEL_PANEL, SMOOTH_SLATESTEEL_PANEL, TILED_SLATESTEEL_PANEL);
            add(SPARK_FRUIT, block -> {
                LootItemCondition.Builder fullGrown = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(AGE_2, 2));
                return singleItemTable(applyExplosionDecay(block, lootItem(block)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(3)).when(fullGrown))
                        .apply(ApplyBonusCount.addUniformBonusCount(fortune, 2).when(fullGrown))));
            });
            berryVines(BILEVINE);
            berryVines(BILEVINE_PLANT);
            dropSelf(LTXIBlocks.GLOOM_SHROOM);
            dropSelfWithEntity(ENERGY_CELL_ARRAY);
            dropSelfWithEntity(INFINITE_ENERGY_CELL_ARRAY);
            dropSelfWithEntity(PORTABLE_TANK);
            dropSelfWithEntity(INFINITE_WATER_TANK);
            dropSelfWithEntity(INFINITE_LAVA_TANK);
            dropSelfWithEntity(DIGITAL_FURNACE);
            dropSelfWithEntity(DIGITAL_SMOKER);
            dropSelfWithEntity(DIGITAL_BLAST_FURNACE);
            dropSelfWithEntity(GRINDER);
            dropSelfWithEntity(MATERIAL_PRESS);
            dropSelfWithEntity(ARC_FURNACE);
            dropSelfWithEntity(HYDROSIEVE);
            dropSelfWithEntity(ELECTROCENTRIFUGE);
            dropSelfWithEntity(MIXER);
            dropSelfWithEntity(VOLTAIC_INJECTOR);
            dropSelfWithEntity(CHEM_LAB);
            dropSelfWithEntity(ASSEMBLER);
            dropSelfWithEntity(GEO_SYNTHESIZER);
            dropSelfWithEntity(FABRICATOR);
            dropSelfWithEntity(AUTO_FABRICATOR);
            dropSelfWithEntity(UPGRADE_STATION);
            dropSelfWithEntity(ATMOSPHERIC_SCRUBBER);
            dropSelfWithEntity(DIGITAL_GARDEN);
            dropSelfWithEntity(ELECTROKINETIC_MINER);

            dropSelfWithEntity(PORTABLE_GENERATOR);
            dropSelfWithEntity(SOLAR_PANEL);
            dropSelfWithEntity(GAS_TURBINE);

            dropSelfWithEntity(REPAIR_STATION);

            dropSelfWithEntity(ARC_TURRET);
            dropSelfWithEntity(ROCKET_TURRET);
            dropSelfWithEntity(RAILGUN_TURRET);
        }

        private void oreCluster(Holder<Block> oreCluster, ItemLike rawOre)
        {
            add(oreCluster, block -> createSilkTouchDispatchTable(block, applyExplosionDecay(block, lootItem(rawOre).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 5))))));
        }

        private void berryVines(Holder<Block> holder)
        {
            add(holder, block -> singlePoolTable(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                    .add(lootItem(LTXIItems.VITRIOL_BERRIES)
                            .when(LimaLootUtil.matchBlockProperty(block, BERRIES, true))
                            .apply(ApplyBonusCount.addUniformBonusCount(registries.getOrThrow(Enchantments.FORTUNE), 2)))
                    .add(lootItem(LTXIItems.VITRIOL_BERRIES).when(CanItemPerformAbility.canItemPerformAbility(ItemAbilities.SHEARS_DIG)))));
        }
    }

    private static class BlockInteractDrops extends LimaLootSubProvider
    {
        BlockInteractDrops(HolderLookup.Provider registries)
        {
            super(registries);
        }

        @Override
        protected void generateTables()
        {
            Holder<Enchantment> fortune = registries.getOrThrow(Enchantments.FORTUNE);

            addTable(BILEVINE_HARVEST, singleItemTable(lootItem(LTXIItems.VITRIOL_BERRIES).apply(ApplyBonusCount.addUniformBonusCount(fortune, 2))));
        }
    }

    private static class VoidOreTables extends LimaLootSubProvider
    {
        VoidOreTables(HolderLookup.Provider registries)
        {
            super(registries);
        }

        @Override
        protected void generateTables()
        {
            String commonMinerals = MiningWeight.COMMON_MINERAL_GROUP;
            String commonMetals = MiningWeight.COMMON_METAL_GROUP;
            String preciousMetals = MiningWeight.PRECIOUS_METAL_GROUP;
            String gems = MiningWeight.GEM_GROUP;
            String rareMetals = MiningWeight.RARE_METAL_GROUP;

            LevelBasedValue rollsLBV = DispatchLevelBasedValue.create(1, LevelBasedValue.constant(1), null, LevelBasedValue.perLevel(2, 1));
            LootPool.Builder allOres = LootPool.lootPool()
                    .setRolls(ToolEnchantmentLevel.get(registries.getOrThrow(Enchantments.FORTUNE), rollsLBV))
                    // common minerals
                    .add(entry(Items.COAL_ORE).setWeight(12).setGroup(commonMinerals, 15))
                    .add(entry(Items.LAPIS_ORE).setWeight(12).setGroup(commonMinerals, 12))
                    .add(entry(Items.REDSTONE_ORE).setWeight(12).setGroup(commonMinerals, 12))
                    .add(entry(Items.NETHER_QUARTZ_ORE).setWeight(10).setGroup(commonMinerals, 12))
                    // common metals
                    .add(entry(Items.COPPER_ORE).setWeight(12).setGroup(commonMetals, 15))
                    .add(entry(Items.IRON_ORE).setWeight(12).setGroup(commonMetals, 15))
                    .add(entry(TITANIUM_ORE).setWeight(12).setGroup(commonMetals, 15))
                    // precious metals
                    .add(entry(Items.GOLD_ORE).setWeight(8).setGroup(preciousMetals, 20))
                    .add(entry(SILVER_ORE).setWeight(9).setGroup(preciousMetals, 20))
                    .add(entry(NIOBIUM_ORE).setWeight(6).setGroup(preciousMetals, 20))
                    // gems
                    .add(entry(Items.DIAMOND_ORE).setWeight(8).setGroup(gems, 10))
                    .add(entry(Items.EMERALD_ORE).setWeight(8).setGroup(gems, 10))
                    .add(entry(LTXIItems.RAW_OLIVINE).setWeight(6).setGroup(gems, 10))
                    .add(entry(LTXIItems.RAW_FLUORITE).setWeight(10).setGroup(gems, 16))
                    .add(entry(LTXIItems.PYROXENE).setWeight(0).setGroup(gems, 6))
                    // rare metals
                    .add(entry(Items.ANCIENT_DEBRIS).setWeight(2).setGroup(rareMetals, 8))
                    .add(entry(LTXIItems.RAW_TUNGSTITE).setWeight(0).setGroup(rareMetals, 6))
                    .add(entry(LTXIItems.RAW_RHENIITE).setWeight(0).setGroup(rareMetals, 4));

            addTable(ELECTROKINETIC_MINER_ORES, singlePoolTable(allOres));
        }

        private ElectroMinerLootEntry.Builder entry(ItemLike item)
        {
            return ElectroMinerLootEntry.create(lootItem(item));
        }
    }
}