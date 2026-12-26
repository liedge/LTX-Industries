---
navigation:
    title: "Fabrication"
    icon: fabricator
    parent: machines/processing/index.md
    position: 110
item_ids:
    - fabricator
    - auto_fabricator
    - empty_fabrication_blueprint
    - fabrication_blueprint
---

# Tech Fabrication

Some of the upgrades and gear are too complex to be made in general processing machines or a crafting table.
For that, you'll need to make a Fabricator. Fabricating recipes are unique amongst all the LTXI recipe types, consult
the recipe data spec below.

## Recipe Spec
- Inputs: 1-16 items
- Output: 1 item
- Energy cost: varies per recipe, **used in place of crafting time**

Due to the lack of crafting time, the Fabricator speed is a much simpler function of the recipe energy cost and the
**Energy Usage** machine stat. You may consider it a positive-sentiment stat for this machine.

## Fabricator

<GameScene zoom={3} interactive={false}>
<Block id="fabricator" y="-1" x="0" />
<Block id="mesh_block" y="-1" x="-1" />
<Block id="mesh_block" y="0" x="0" />
<Block id="mesh_block" y="0" x="-1" />
<BlockAnnotation x="0" y="-1" z="0" color="#8bd1f0">
Energy can only be connected to the front, left, rear, and bottom of this block!
</BlockAnnotation>
</GameScene>

> The Fabricator pulls ingredients from your inventory!

This is your first Fabrication machine. You don't have to supply it with anything other than power once it begins crafting,
but it *can't be automated*. Browse or search through the recipe grid to find what you're looking for. Left click to select
that recipe, then left click again to craft or right click to encode that recipe onto an **Empty Fabrication Blueprint**.
As mentioned above, the Fabricator has no input inventory and no item connection capabilities. You must take out the item yourself
once it's ready. If you need automation capabilities, read about the Auto Fabricator below.

## Fabrication Blueprint

<ItemGrid>
<ItemIcon id="empty_fabrication_blueprint" />
<ItemIcon id="fabrication_blueprint" />
</ItemGrid>

Encoded **Fabrication Blueprints** hold a Fabrication recipe for use in the Auto Fabricator or AE2 Pattern Providers.
Hold Shift when viewing the tooltip to display the recipe's information. Shift + Right click to clear the encoded recipe.

## Auto Fabricator

<BlockImage id="auto_fabricator" scale="2" />

The Auto Fabricator is a specialized version of the Fabricator. You cannot browse recipes on it nor can it access your
inventory. It requires encoded **Fabrication Blueprints** to work. But in turn, it has a dedicated input inventory and
item automation capabilities unlike its manual brother. If Applied Energistics 2 is installed, a special on-demand
automation compatibility is available. See below.

### Single blueprint-based operation

Place an encoded Fabrication Blueprint in the blueprint slot to operate in this mode. You must supply the correct ingredient
amounts via your preferred item transport method. As long as it has enough ingredients and energy, it will continuously
craft the blueprint recipe.

### AE2 Pattern Provider operation

AE2's **Pattern Providers** have native compatibility with the Auto Fabricator and encoded Fabrication Blueprints.

> The blueprint slot must be empty! Otherwise, the Pattern Provider will not recognize the Auto Fabricator as valid.

- Blueprints are patterns. Insert these directly into the Pattern Provider's pattern slots, no need for Processing patterns.
- Compound ingredient/tag/substitution support by default.
- Blocking mode is not necessary, item and blueprint feeding is managed automatically.
- Item IO Configuration is re-configured on every pattern push. It will auto-output on the pattern provider side and disable the rest.