---
navigation:
    title: Electrokinetic Excavation Unit
    icon: electrokinetic_miner
    position: 4
    parent: machines/resource/index.md
item_ids:
  - electrokinetic_miner
  - pyroxene
  - raw_tungstite
  - raw_rheniite
---

# Electrokinetic Excavation Unit

<GameScene zoom={2} interactive={false}>
<Block id="electrokinetic_miner" />

<Block id="mesh_block" x="-1" y="-1" z="-1"/>
<Block id="mesh_block" x="-1" y="-1" z="1" />
<Block id="mesh_block" x="1" y="-1" z="-1" />
<Block id="mesh_block" x="1" y="-1" z="1" />

<Block id="mesh_block" x="1" y="1" z="1" />

<Block id="mesh_block" y="1" />

<BoxAnnotation min="0 1 0" max="1 2 1" color="#8bd1f0">
These ports receive energy and automatically output items every 40 ticks.
Unfortunately, more fine-grained IO control is not available yet.
</BoxAnnotation>
</GameScene>

The Electrokinetic Excavation Unit (AKA Electrokinetic Excavator) uses extremely high voltages to pry apart valuable
minerals from the environment far more effectively than a human miner can. So effective that one might say it is pulling
them out of thin air.

Once deployed, it will continually produce ores as long as it is supplied with energy. Thanks to our state-of-the-art
engineering, it requires no other consumables to run other than your time.

## Upgrades

### Fortune

<UpgradeEntry id="enchantment/fortune" />

[Upgrade modules](../../fundamentals/upgrade_system.md) can give the Excavator <Color id="light_purple">Fortune</Color>
enchantment levels. If you've been using one for your ε-Series drill, you may conveniently retire it and place it in your
first Excavator.

### Mining Focus

<Row>
<UpgradeEntry id="mining_focus/common_minerals" />
<UpgradeEntry id="mining_focus/common_metals" />
<UpgradeEntry id="mining_focus/precious_metals" />
<UpgradeEntry id="mining_focus/gems" />
<UpgradeEntry id="mining_focus/rare_metals" />
</Row>

A freshly deployed Excavator will produce a well-rounded assortment of ores. However, it won't have the ability
to excavate the rarer ores needed for advanced tech. Or maybe you need a lot of common minerals or metals. The
Mining Focus will boost the drop rates of certain **Groups** in the Excavator's loot table. By default, every Fortune
level adds an extra loot table roll per cycle.

## Loot Table

Every cycle, the Excavator will pick an item from its loot table. Weights are summed up and the probability of an item being
picked is its weight divided by sum of all the item weights. Notably: Pyroxene, Raw Tungstite, and Raw Rheniite will never appear
in an unupgraded Excavator.

Mining focus upgrades work by multiplying the focus weight with the **Group Quality**, then rounding the resulting value
to the nearest whole number and adding it to the base weight. Let's take Pyroxene and the Gems mining focus upgrade as
an example. The upgrade will multiply Pyroxene's group quality of 6 by 1, then add it to the base weight (which is 0).
In the resulting loot table roll, Pyroxene will have a weight of 6 which means it will begin appearing in the Excavator's drops.

> May be modified by pack. This is the default table.

| Ore               | Group           |        Base Weight        | Group Quality |
|:------------------|:----------------|:-------------------------:|:-------------:|
| Coal Ore          | Common Minerals |            12             |      15       |
| Lapis Ore         | Common Minerals |            12             |      12       |
| Redstone Ore      | Common Minerals |            12             |      12       |
| Nether Quartz Ore | Common Minerals |            10             |      12       |
| Copper Ore        | Common Metals   |            12             |      15       |
| Iron Ore          | Common Metals   |            12             |      15       |
| Titanium Ore      | Common Metals   |            12             |      15       |
| Gold Ore          | Precious Metals |             8             |      20       |
| Silver Ore        | Precious Metals |             9             |      20       |
| Niobium Ore       | Precious Metals |             6             |      20       |
| Diamond Ore       | Gems            |             8             |      10       |
| Emerald Ore       | Gems            |             8             |      10       |
| Raw Olivine       | Gems            |             6             |      10       |
| Raw Fluorite      | Gems            |            10             |      16       |
| Pyroxene          | Gems            | <Color id="red">0</Color> |       6       |
| Ancient Debris    | Rare Metals     |             2             |       8       |
| Raw Tungstite     | Rare Metals     | <Color id="red">0</Color> |       6       |
| Raw Rheniite      | Rare Metals     | <Color id="red">0</Color> |       4       |