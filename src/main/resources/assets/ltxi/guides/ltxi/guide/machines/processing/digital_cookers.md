---
navigation:
    title: Digital Cooking
    icon: digital_furnace
    parent: machines/processing/index.md
    position: 100
item_ids:
  - digital_furnace
  - digital_smoker
  - digital_blast_furnace
---

# Digital Cooking Machines

<Row>
<BlockImage id="digital_furnace" scale="3" />
<BlockImage id="digital_smoker" scale="3" />
<BlockImage id="digital_blast_furnace" scale="3" />
</Row>

## About

The Digital Cooking Machine trio consists of the **Digital Furnace**, **Digital Smoker**, and **Digital Blast Furnace**.
As you might guess from their names, they are [upgradeable](../../fundamentals/upgrade_system.md) LTXI machine variants
of the base game's cooking blocks.

## Recipe Spec

- Inputs: 1 item
- Outputs: 1 item

## Time Multipliers

Depending on configs, LTXI machines cook faster than vanilla by a given multiplier. For example: If a machine cooks recipes
at 70% baseline, 200 tick/10 second recipes (the standard Furnace time) cook in only 140 ticks/7 seconds.

- Digital Furnace: <MachineConfig key="digital_furnace.default_time_modifier" format="percentage" />
- Digital Smoker: <MachineConfig key="digital_smoker.default_time_modifier" format="percentage" />
- Digital Blast Furnace: <MachineConfig key="digital_blast_furnace.default_time_modifier" format="percentage" />

> A 100% config value means the machine isn't any faster than vanilla :(