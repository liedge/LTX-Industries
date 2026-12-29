---
navigation:
    title: Tools
    icon: epsilon_drill
    position: 31
---

# ε-Series tools

The ε (epsilon) series is our standard tool product line. All tools are unbreakable, run on <Color id="energy">Energy</Color>,
and are [upgradable](fundamentals/upgrade_system.md).

## Modular Mining Tools

<ItemGrid>
<ItemIcon id="epsilon_drill" />
<ItemIcon id="epsilon_shovel" />
<ItemIcon id="epsilon_axe" />
<ItemIcon id="epsilon_hoe" />
</ItemGrid>

### Default upgrades

<Row>
<UpgradeEntry id="default/epsilon_shovel" />
<UpgradeEntry id="tree_vein_mine" />
</Row>

The Drill, Shovel, Axe, and Hoe are modular mining tools. As such, their mining speeds can be adjusted on the fly.

**Controls**:

- **<KeyBind id="key.ltxi.mode_forward" />**: Cycle speed forward, if applicable
- **<KeyBind id="key.ltxi.mode_reverse" />**: Cycle speed backward, if applicable
- **SHIFT + Scroll Wheel up/down**: Cycle speed backward/forward, if applicable. Direction can be inverted in client config.

**Available mining speeds**:

- **Off**: Block breaking disabled, including in creative mode.
- **Slow**: 3.0
- **Normal**: 9.0
- **Fast**: 20.0
- **Turbo**: 75.0

The upgrade system can raise the mining level (limit) and expand the set of blocks the tool is effective on. The Shovel,
Axe, and Hoe are effective on their respective materials. The Drill is effective on both *pickaxe* and *shovel*
harvestable materials for mining convenience.

> ε-Series Shovel's default upgrade module grants Silk Touch.

## Other Mining Tools

<ItemGrid>
<ItemIcon id="epsilon_shears" />
<ItemIcon id="epsilon_wrench" />
</ItemGrid>

### Default upgrades

<Row>
<UpgradeEntry id="default/epsilon_shears" />
<UpgradeEntry id="default/epsilon_wrench" />
</Row>

The Wrench and Shears do not have the variable speed or the ability to change effective blocks via the upgrade system.
They still support the enchantment upgrade modules.

## Melee weapons

<ItemGrid>
<ItemIcon id="epsilon_sword" />
<ItemIcon id="epsilon_axe" />
</ItemGrid>

### Default upgrades

<UpgradeEntry id="default/epsilon_melee" />

The Sword and Axe are designated *melee weapons*. They share certain upgrade modules with the [signature series weapons](weapons/index.md)
including enchantment modules (Razor and Looting) and target filters.

> The [Equipment Damage Modifier](fundamentals/damage_modifiers.md) system applies to all ε-Series melee weapons.

## Miscellaneous tools

<ItemGrid>
<ItemIcon id="epsilon_fishing_rod" />
<ItemIcon id="epsilon_brush" />
<ItemIcon id="epsilon_lighter" />
</ItemGrid>

These tools do not currently provide extra capabilities beyond their baseline. It is still recommended to obtain them,
given their cheaper Fabrication cost.