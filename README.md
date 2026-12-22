# TaCZ Refined

TaCZ Refined adds configurable quality-of-life and combat adjustments for Timeless and Classics Zero (TaCZ) on NeoForge 1.21.1.

## Features

- **Custom melee:** trigger a melee attack in either of two ways while holding a gun and not aiming:
  1. Use the attack input while your crosshair is over an entity. This replaces the normal attack with the gun's custom melee. Enable or disable this route with `enableCustomMeleeOnPickEntity`.
  2. Press TaCZ's native melee key when the held gun has no native melee. If an entity is under your crosshair, the custom melee also attacks it. Enable or disable this fallback with `enableCustomMeleeOnNativeKey`.
- Configure whether melee input can also fire, whether melee is allowed during reloads, the animation clip, and a flat melee damage bonus.
- Add configurable base knockback to bullet hits, with an optional extra amount based on the shooter's attack knockback attribute.
- Start reloading by pressing fire with an empty gun.
- **Optional Beyond Dimensions integration:** when Beyond Dimensions is installed, TaCZ guns can draw matching ammunition from the player's primary network. The integration can be disabled in server configuration. Beyond Dimensions is not required to use TaCZ Refined.

TaCZ is required. Beyond Dimensions is optional.

## 自定义近战触发方式

手持枪械且没有瞄准时，可以通过两种方式触发自定义近战：

1. 准星对准实体时使用攻击键，将普通攻击替换为枪械自定义近战。可通过 `enableCustomMeleeOnPickEntity` 单独启用或关闭。
2. 枪械没有 TaCZ 原生近战能力时，按 TaCZ 原生近战键触发自定义近战；准星下有实体时会同时攻击该实体。可通过 `enableCustomMeleeOnNativeKey` 单独启用或关闭。

还可以配置近战输入是否同时开火、换弹时是否允许近战、近战动画和伤害加成。

## 可选的超越维度兼容

安装超越维度后，TaCZ 枪械可从玩家的主网络中抽取匹配弹药。该兼容功能可在服务端配置中关闭；未安装超越维度时，TaCZ Refined 仍可正常使用。
