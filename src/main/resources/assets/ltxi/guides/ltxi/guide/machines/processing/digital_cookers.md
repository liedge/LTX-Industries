---
navigation:
    title: Pyro/6U Series
    icon: digital_furnace
    parent: machines/processing/index.md
    position: 100
item_ids:
  - digital_furnace
  - digital_smoker
  - digital_blast_furnace
---

# Pyro/6U Series

<Row>
<BlockImage id="digital_furnace" scale="3" />
<BlockImage id="digital_smoker" scale="3" />
<BlockImage id="digital_blast_furnace" scale="3" />
</Row>

## About

Introducing our new and improved **Pyro/6U** product line! They are [upgradable](../../fundamentals/upgrade_system.md)
digital versions of the Furnace, Smoker, and Blast Furnace. With 6 input lanes that can run concurrently as well as
expanded output space, upgraded Pyro/6U machines can keep up with the heaviest demands from your factory.

> Don't settle for just a Pyro/6U Furnace. The Smoker and Blast Furnace are faster and more energy efficient.

## Time Multipliers

Depending on configs, Pyro/6U machines cook faster than vanilla by a given multiplier. For example: If a machine cooks recipes
at 70% baseline, 200 tick/10 second recipes (the standard Furnace time) cook in only 140 ticks/7 seconds.

- Pyro/6U Furnace: <MachineConfig key="digital_furnace.default_time_modifier" format="percentage" />
- Pyro/6U Smoker: <MachineConfig key="digital_smoker.default_time_modifier" format="percentage" />
- Pyro/6U Blast Furnace: <MachineConfig key="digital_blast_furnace.default_time_modifier" format="percentage" />

> A 100% config value means the machine isn't any faster than vanilla :(