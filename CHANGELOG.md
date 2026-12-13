# Changelog

## 3.5.0 · release
*2026-12-13 · Minecraft 1.20.1, 1.21.1 – 1.21.11, 26.1 – 26.4*

### Changes
- golden food icons now use a fixed gold color palette that matches the Nourishment effect, instead of colors sampled from an item

### Removed
- removed the Golden Palette Item client setting

---

## 3.4.3 · release
*2026-12-13 · Minecraft 1.21.2, 26.3 – 26.4*

### Fixes
- fixed a crash on startup on NeoForge 1.21.2
- fixed a crash on startup on Fabric 26.3
- fixed a crash on startup on NeoForge 26.4 with recent NeoForge versions; Architectury 23.1.2 or newer is now required

---

## 3.4.2 · release
*2026-12-11 · Minecraft 1.20.1, 1.21.1 – 1.21.11, 26.1 – 26.4*

### Fixes
- fixed food icons being invisible in some modpacks until resources were reloaded (F3+T)

---

## 3.4.1 · release
*2026-12-11 · Minecraft 1.20.1, 1.21.1 – 1.21.11, 26.1 – 26.4*

### Added
- added support for Minecraft 26.4 (Fabric and NeoForge)

---

## 3.4.0 · release
*2026-12-10 · Minecraft 1.21.3 – 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3*

### Added
- added support for Minecraft 1.21.3 through 1.21.11 (Fabric and NeoForge)
- added support for Minecraft 26.1.2, 26.2 and 26.3 (Fabric and NeoForge)
- added support for Minecraft 26.1 and 26.1.1 (Fabric only, as no Architectury build works with NeoForge on these versions)
- added splash and lingering Potions of Nourishment, brewed with gunpowder and dragon's breath (26.3)

### Fixes
- fixed the Food Presets data pack missing from the create world screen and some worlds (Fabric)
- fixed the Food Presets data pack being flagged as made for an older version
- fixed a crash when joining a world caused by food presets and item icons loading before item components were ready (26.1.2+)
- fixed the mod icon missing from the NeoForge mod list (26.2+)

---

## 3.3.0 · release
*2026-12-10 · Minecraft 1.20.1, 1.21.1, 1.21.2*

### Added
- added support for Minecraft 1.21.2 (Fabric and NeoForge)

### Changes
- reworked the Nourishment effect: it now heals 1 HP every 1s/2s/3s on easy/normal/hard until the player reaches max health, instead of speeding up regeneration and removing harmful effects
- Nourishment is now only granted when the player is hurt, and ends once they reach max health
- Nourishment is now enabled by default (`doNourishment`)

### Fixes
- fixed the game freezing on startup and when reloading resources (F3+T) while building the food icon atlas

### Removed
- removed Patchouli compatibility and the Diet Guide book

---

## 3.2.6 · beta
*2026-11-08 · Minecraft 1.20.1, 1.21.1*

**Minecraft 1.21.1**

### Changes
- toggling the Nourishment effect off now completely disables it

### Fixes
- fixed the food bar overlapping or breaking alongside other HUD mods

**Minecraft 1.20.1**

### Added
- added `doReplaceLowestFood` server config back from the previous gamerules (suggested by Judlington)
- added `doDietRestrictions` server config to restrict what players can eat for more varied gameplay (suggested by Judlington)
- added `doFoodTopUps` server config to toggle topping up an active food by eating it again
- added a View Nutrition keybind (Left Shift by default) and `holdToViewNutrition` client config to show nutrition details in food tooltips
- added Patchouli compatibility with Food Groups and Optimal Meal pages in the diet guide
- added common food item tags for vanilla foods, used by diet restrictions

### Changes
- toggling the Nourishment effect off now completely disables it
- food tooltips now show a food's groups and whether it can be eaten when diet restrictions are enabled

### Fixes
- fixed the food bar overlapping or breaking alongside other HUD mods
- fixed Farmer's Delight Refabricated drawing its Nourishment hunger icons over the food bar (Fabric)

---

## 3.2.5 · beta
*2026-10-13 · Minecraft 1.21.1*

### Added
- added `doReplaceLowestFood` server config back from the previous gamerules (suggested by Judlington)
- added `doDietRestrictions` server config to restrict what players can eat for more varied gameplay (suggested by Judlington)

---

## 3.2.4 · release
*2026-10-13 · Minecraft 1.20.1, 1.21.1*

### Changes
- added compatiblity for the Heart Crystals mod

### Fixes
- fixed yet again the invisible hunger bar

---

## 3.2.3 · release
*2026-10-11 · Minecraft 1.20.1, 1.21.1*

### Fixes
- updated how atlas textures are generated to prevent black hungerbars for large modpacks

---

## 3.2.2 · release
*2026-10-10 · Minecraft 1.20.1*

### Fixes
- fixed server-side crash on Forge

---

## 3.2.2 · alpha
*2026-10-10 · Minecraft 1.20.1, 1.21.1*

**Minecraft 1.21.1**

### Changes
- updated the config screen layout
- replaced the old gamerules with new server configs (thanks Succubyte)
- misc code changes

### Fixes
- fixed resource reloading event (thanks Succubyte)

### Removed
- removed old gamerules in favor of server configs

**Minecraft 1.20.1**

### Changes
- complete backport of 1.21.1, supporting both Forge and Fabric

---

## 3.2.1 · release
*2026-09-20 · Minecraft 1.21.1*

### Changes
- changed how the `Nourishment` effect is given to a player
- changed the food duration boxes in the inventory to be displayed on the left side instead of the right

### Fixes
- fixed the nourishment effect icon texture

---

## 3.2.0 · release
*2026-09-19 · Minecraft 1.21.1*

### New
- simplified the diet queuing systems; with new visuals on the hunger bar
- added Nutrition Decay, togglable via game rule `doNutritionDecay`
- added a new command to clear food level on players/entities
- added a new command to control nutrition decay on players/entities
- added a new client config to make the player's health bar compact in one line instead of multiple
- added starvation config when the player is out of food (requested by Eldog02)
- added preset configs for the `Neapolitan` mod (thank you notdonte)

### Fixes
- reworked how configs are loaded and synced
- fixed missing tooltips on consumable blocks like cakes
- fixed the nourishment effect not replacing the Farmer's Delight counterpart effect
- fixed textures not rendering when loading on a world without manually reloading resource packs (thanks to eilamg)
- fixed max health attribute given to player despite explicitly removing it in the config
- fixed crash that occured when having the nourishment effect when loading a saved world
- misc code changes

### Removed
- removed redundant gamerules

Many thanks to anyone posting issues on Github; any request/suggestion is also welcomed.

---

## 3.1.2 · beta
*2026-09-17 · Minecraft 1.21.1*

### Fixes
- fixed missing tooltips on consumable blocks like cakes

---

## 3.1.0 · beta
*2026-09-07 · Minecraft 1.21.1*

### New
- added a new command to clear food level on players/entities
- added a new client config to make the player's health bar compact

### Fixes
- misc code changes

---

## 3.0.0 · alpha
*2026-09-04 · Minecraft 1.21.1*

### Fixes
- fixed crash that occured when having the nourishment effect when loading a saved world
- fixed max health attribute given to player despite explicitly removing it in the config
- fixed textures not rendering when loading on a world without manually reloading resource packs
- fixed the nourishment effect not replacing the Farmer's Delight counterpart effect
- misc code changes

### Removed
- removed broken/redundant gamerules

> NOTE: Revert to a previous release if you encounter any bug; many changes were made to the codebase and it is likely to break existing/new worlds.

---

## 2.4.0 · beta
*2026-08-04 · Minecraft 1.21.1*

### New
- added starvation config when the player is out of food (requested by Eldog02)

---

## 2.3.7 · alpha
*2026-08-03 · Minecraft 1.21.1*

### Fixes
- various bugs revolving around the _Nourishment_ effect
- clients not syncing configs
- misc code changes

---

## 2.3.6 · release
*2026-07-26 · Minecraft 1.21.1*

### Fixes
- fixed occasional crash when players joined a server caused by a networking error (thanks to _Eldog02_ and _yemouu_)

---

## 2.3.5 · release
*2026-07-22 · Minecraft 1.21.1*

### New
- added new multipler config for attributes
- added new config to fix half-heart rendering

### Fixes
- fixed an issue where icons would be invisible if resource packs wern't loaded yet
- misc code changes

---

## 2.3.5 · alpha
*2026-07-21 · Minecraft 1.21.1*

### Changes
- Dev/changelogs ([#27](https://github.com/iamthenoah/RenourishedDelightMod/pull/27))
- Dev/removing caching ([#29](https://github.com/iamthenoah/RenourishedDelightMod/pull/29))

---

## 2.3.3 · alpha
*2026-07-19 · Minecraft 1.21.1*

### New
- added `nourishmentRegenTickInterval` gamerule for the Nourishment Effect regen interval
- added changelogs in CI pipeline

### Old
- removed atlas caching (had no effect anyways)

### Fixes
- fixed some food items not working from other mods
- misc code changes
