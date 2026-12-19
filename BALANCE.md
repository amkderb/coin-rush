# Coin Rush 2.3 - Balance pass (by code review)

All numbers below are read straight from the 2.3 source (`Content.kt`, `Enemies.kt`, `Engine.kt`,
`Swords.kt`, `MapContent.kt`, `Meta.kt`). No device playtest was run; this is a code-level audit
plus the one rule change in 2.3 (daily stage modifiers).

## 1. Enemy base stats (per kind)

| World | Enemy | HP | DMG | Coins | AI |
|---|---|---|---|---|---|
| I Ashen Gate | Slime | 27 | 8 | 4 | hopper |
| | Bone | 44 | 11 | 6 | walker |
| | Wraith | 24 | 8 | 6 | flyer |
| | Gate Warden (mini) | 140 | 12 | 45 | brute |
| | Twin Fang (mini) | 180 | 14 | 60 | twin |
| | **Gate Colossus (boss)** | **320** | **16** | **120** | pattern |
| II Sunken Forest | Vine | 34 | 10 | 5 | walker |
| | Bog | 30 | 9 | 6 | flyer |
| | Beast | 70 | 13 | 8 | charger |
| | Root Warden (mini) | 210 | 14 | 55 | brute |
| | Marsh Hydra (mini) | 240 | 15 | 65 | hydra |
| | **Drowned Overlord (boss)** | **460** | **18** | **150** | pattern |
| III Flame Crags | Imp | 30 | 10 | 5 | hopper |
| | Magma Hound | 68 | 13 | 8 | charger |
| | Ash Archer | 40 | 9 | 7 | archer |
| | Ember Golem (mini) | 250 | 15 | 60 | golem |
| | Twin Blades of Ash (mini) | 230 | 15 | 65 | twin |
| | **Magma Tyrant (boss)** | **520** | **19** | **170** | pattern |
| IV Frozen Ruins | Frost | 32 | 11 | 6 | flyer |
| | Ice Golem | 115 | 13 | 8 | walker |
| | Snow Stalker | 66 | 12 | 8 | charger |
| | Glacial Sentinel (mini) | 230 | 14 | 55 | brute |
| | Frozen Twin (mini) | 240 | 15 | 65 | twin |
| | **Winter Sovereign (boss)** | **540** | **19** | **175** | pattern |
| V Shadow Citadel | Shadow Knight | 82 | 14 | 9 | walker |
| | Void Caster | 48 | 12 | 8 | caster |
| | Night Hound | 76 | 14 | 9 | charger |
| | Shadow Champion (mini) | 250 | 16 | 70 | twin |
| | Citadel Keeper (mini) | 270 | 16 | 65 | golem |
| | **Shadow Warlord (boss)** | **580** | **20** | **190** | pattern |
| Final Gate | Vesper (rogue) | 620 | 21 | 240 | pattern |
| | First Hunter (final) | 900 | 22 | 400 | final |

## 2. Stage scaling curve (50 story stages)

Every level has `hpMul = 1 + 0.15*(n-1) + 0.32*w` and `dmg = 8 + n + 2*w`
(n = stage number 1..10, w = world index 0..4). That gives:

| World | n=1 hpMul/dmg | n=4 | n=8 (mini 1) | n=9 (mini 2) | n=10 (boss) |
|---|---|---|---|---|---|
| I | 1.00 / 9 | 1.45 / 12 | 2.05 / 16 | 2.20 / 17 | 2.35 / 18 |
| II | 1.32 / 11 | 1.77 / 14 | 2.37 / 18 | 2.52 / 19 | 2.67 / 20 |
| III | 1.64 / 13 | 2.09 / 16 | 2.69 / 20 | 2.84 / 21 | 2.99 / 22 |
| IV | 1.96 / 15 | 2.41 / 18 | 3.01 / 22 | 3.16 / 23 | 3.31 / 24 |
| V | 2.28 / 17 | 2.73 / 20 | 3.33 / 24 | 3.48 / 25 | 3.63 / 26 |

- Normal foes: `hp = base * hpMul`, `dmg = stage dmg`, `coins = fixed spawn coins * rarity.coinMul`.
- Mini bosses (n=8, 9): `hp = base * (1 + 0.12*(n-8))` -> x1.00 at n=8, x1.12 at n=9;
  `dmg = base.dmg + (n-8)*2 + w`.
- World boss (n=10): `hp = base * 1.00`; `dmg = base.dmg + 4 + w`.
- Coins per kill carry the stage rarity multiplier: COMMON x1.0, UNCOMMON x1.2, RARE x1.5,
  EPIC x1.8, LEGENDARY x2.6, MYTHIC x3.6 (`rarityFor(id)`: id%5 -> LEGENDARY, %4 -> EPIC,
  %3 -> RARE, %2 -> UNCOMMON, else COMMON).
- Normal stage enemy count = `5 + n/2` (5 at n=1 up to 10 at n=10); mini boss arena adds 2 normal
  foes; boss arena has the boss only.
- Endless Trial (depth d): `hpMul = 1.2 + 0.14*d`, `dmg = 18 + 2*d`, world = d % 5, world boss
  of that world; milestone bonus every 3 depths: `100*d + 100` coins.
- Daily Challenge (2.3): hand-built layout (one of 7 by date), `hpMul = 1.10 + 0.05*(day % 15)`,
  `dmg = 12 + (day % 5)`, EPIC rarity (coins x1.8), plus one rotating modifier:
  LOW GRAVITY (jump x1.22), GOLD RUSH (coins x2), GLASS HEARTS (damage taken x1.5),
  IRON FOES (enemy HP x1.25, coins x1.25), FRENZY (damage taken x1.3, coins x1.5).
  Clear reward = `150 + 25 * min(streak, 10)` coins. Weekly hunt: 60 kills -> 300 coins.

## 3. Boss HP and element matchups

| Boss | Element (immune) | Weak to | HP | DMG | Arena dmg at n=10 |
|---|---|---|---|---|---|
| Gate Colossus | GROUND | LIGHTNING | 320 | 16 | 20 |
| Drowned Overlord | WATER | NATURE | 460 | 18 | 23 |
| Magma Tyrant | FIRE | WATER | 520 | 19 | 25 |
| Winter Sovereign | WATER | FIRE | 540 | 19 | 25 |
| Shadow Warlord | LIGHTNING | GROUND | 580 | 20 | 27 |
| Vesper | WATER | LIGHTNING | 620 | 21 | n/a (final gate, dmg 26+world) |
| First Hunter | NONE | NONE | 900 | 22 | n/a |

Element multiplier in `Engine.doSwordHit`: x2 on a weakness, x0.45 on the boss's own element,
another x2 while its core is exposed (`vuln`). Enrage at 50% HP: damage x1.2.
True final boss (2.3, NG+ on Expert or Impossible): First Hunter gets HP x1.45 and +5 damage.

## 4. Player damage and upgrades

- Blade base damage: Ashen 10, Forest 13, Flame 16, Frost 19, Shadow 22, Master 34 (52 enchanted),
  each x `EDGE_MUL[tier]` = 1.00 / 1.20 / 1.44 / 1.728 / 2.0736 / 2.48832.
- Full hit = base * hero dmg (0.72..1.15) * (1 + bonusDmg) * favoured world x1.15 *
  Ember Core x1.2 * NG+ x1.25 * crit (x2 with chance 0..0.75) * element (x2 / x0.45) * core x2.
- Swing cooldown = hero atkCd (0.24..0.55 s) * `DRAW_CD[tier]` (x0.88^tier) * Frost Crown x0.85.
- Reach = 66 * hero reachMul * (sword world * 2 bonus) * `REACH_MUL[tier]` (x1.12^tier) * Master x1.18.
- Upgrade costs (5 tiers): edge 30/60/110/180/280, draw 25/50/90/150/230, reach 25/50/90/150/230,
  crit 40/75/130/200/300, leech 45/85/140/210/320, knock 35/65/120/190/280 coins.
- Master Sword: forged by MERGE once all five blades are held; enchanted (+52 base, +10% damage to
  other blades) only if every track of all five blades was maxed before the merge.

## 5. NG+ scaling (chosen in Settings or at the NG+ sheet)

| Tier | Enemy HP | Enemy DMG | Kill coins |
|---|---|---|---|
| Easy | x1.2 | x1.1 | x1.2 |
| Normal | x1.5 | x1.3 | x1.5 |
| Hard | x2.0 | x1.6 | x2.0 |
| Expert | x2.6 | x2.0 | x2.6 |
| Impossible | x3.5 | x2.5 | x3.5 |

Player sword damage gets x1.25 while NG+ is active. Expert and Impossible unlock the First
Hunter's TRUE FORM in the final gate.

## 6. Star thresholds

`MapContent.stars(attempts)`: 3 stars if the level was cleared on its first launch, 2 stars if on
attempts 2-3, 1 star at 4+ launches; 0 if never launched. Attempts count every launch (including
quits) and never reset. This is unchanged in 2.3 and was flagged to Ace - if he wants stars tied to
score/time instead, that is a one-function change.

## 7. Opened issues from the review (not changed in 2.3)

- Drowned Overlord and Winter Sovereign both carry `Elem.WATER` bodies (weak to NATURE and FIRE
  respectively). The 2.3 art draws them as distinct water-tide and ice-monarch sprites, but the
  data still gives two WATER worlds; left as-is so boss weaknesses/immunities and lore ("no two
  share a weakness") stay identical to 2.2 saves and bestiary entries.
- Vesper is tagged WATER/LIGHTNING and the First Hunter NONE/NONE; unchanged.
- Mini boss HP multiplier is x1.00 at stage 8 and x1.12 at stage 9 (so the second mini boss has
  more HP but the same base stats are reused across worlds); no defect found.
- Coin economy: a full world-5 clear pays roughly 190 (boss) + early kills at x2.6 rarity, about
  900-1,100 coins per world, against 800-1,480 coins to max one blade's three tracks. That is
  deliberate: maxing every track of all five blades for the enchanted Master Sword is a 2-3 NG+
  grind, which matches how the Master route reads in-game.
