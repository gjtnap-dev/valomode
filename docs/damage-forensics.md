# TACZ 伤害链路取证报告

**目的**：证明「直接使用原 Valorant 枪包（不改 json、不加 Mixin）在 100 血制下不可行」，并为每一步结论提供反编译证据。

**取证对象**
- TACZ：`tacz-1.20.1-1.1.8-hotfix.jar`
- 枪包：`Valorant_gunpack_v0.1.4_beta3_fix1.zip`
- 反编译工具：`javap -p -c`
- 运行日志：`logs/latest.log`（2026-12-19 09:52~09:53）

---

## 结论摘要

| 障碍 | 后果 | 证据位置 |
|---|---|---|
| 原枪包数值按 MC 20 血制设计 | 100 血玩家需要 12 枪才死（官方 3 枪） | §1 |
| 多弹丸伤害被按数量均分 | 霰弹枪改单颗值会导致总伤害塌陷 | §2 |
| 单次射击被拆成两笔 `hurt` | 「一枪两个伤害」是设计行为，不是 bug | §3 |
| 爆头倍率在子弹创建时固化 | 运行时改字段无效 | §4 |
| 两笔之和才等于一个完整伤害 | 去重会吃掉一半伤害 | §5 |

---

## §1 原枪包数值是 20 血制

### 数据证据

原始枪包 `data/valorant/data/guns/vandal_data.json`：

```json
{
  "bullet": {
    "damage": 9,
    "extra_damage": {
      "head_shot_multiplier": 4,
      "damage_adjust": [
        { "distance": 50, "damage": 9 },
        { "distance": "infinite", "damage": 9 }
      ]
    }
  }
}
```

### 换算

| 项 | 原枪包 | Valorant 官方 | 差距 |
|---|---|---|---|
| Vandal 身体伤害 | 9 | 40 | 4.4 倍 |
| 打死 100 血所需枪数 | **12 枪** | **3 枪** | 4 倍 |

**若玩家血量是原版 20**：9 × 3 = 27 > 20，3 枪致死——这才是原枪包的设计目标。
**血量提升到 100 后不改数值**，同一把枪要打 12 枪。

### 结论

原枪包的任何数值都不能直接用于 100 血制。这不需要 Mixin，改 json 即可修正——但仅此一步**远远不够**，见 §2~§4。

---

## §2 多弹丸伤害被按数量均分

### 字节码证据

`EntityKineticBullet.applyShotgunDamageSpread(int)`：

```
572: Code:
573:  0: iload_1
574:  1: iconst_1
575:  2: if_icmple     13          // if (count <= 1) 跳过
576:  5: aload_0
577:  6: fconst_1
578:  7: iload_1
579:  8: i2f
580:  9: fdiv                       // 1f / (float) count
581: 10: putfield #185  // Field damageModifier:F
582: 13: return
```

翻译：

```java
public void applyShotgunDamageSpread(int count) {
    if (count > 1) {
        this.damageModifier = 1.0f / (float) count;
    }
}
```

`damageModifier` 的默认值在构造函数里设为 `1.0f`（offset 101-103）：

```
131: 101: aload_0
132: 102: fconst_1
133: 103: putfield #185  // Field damageModifier:F
```

### 在伤害公式中的作用

`getDamage(Vec3)` offset 94-105：

```
1611: 94: fload 8                       // damageAdjust[i].damage
1613: 96: aload_0
1614: 97: getfield #185  // damageModifier
1615: 100: fmul                          // × damageModifier
1617: 102: Math.max(0, ...)
1618: 105: fstore_2
```

### 后果

判官原配置 `damage: 40`、`bullet_amount: 10`：

```
damageModifier = 1/10 = 0.1
每颗实际伤害 = 40 × 0.1 = 4
一枪总伤害 = 4 × 10 = 40
```

**若按「每颗 12」的思路把 `damage` 改成 12**：

```
damageModifier = 1/12
每颗实际伤害 = 12 × 1/12 = 1
一枪总伤害 = 12          ← 远低于官方 144
```

### 结论

`bullet.damage` 必须是**一次射击的总伤害**，不是单颗伤害。改枪包时必须遵守这条，否则霰弹枪会塌陷。

---

## §3 单次射击被拆成两笔 hurt

### 字节码证据

`EntityKineticBullet.tacAttackEntity(MaybeMultipartEntity, float, Pair)`：

```
1771:  0: aload_3
1772:  1: Pair.getLeft()  → DamageSource   (astore 4)
1776: 10: Pair.getRight() → DamageSource   (astore 5)

1779: 18: aload_0
1780: 19: getfield #297  // armorIgnore
1783: 24: Mth.clamp(armorIgnore, 0f, 1f)   (fstore 6)
1785: 29: fconst_1
1786: 30: fload 6
1787: 32: fsub                              // 1f - clamp(...)   (fstore 7)

// ── 第 1 笔 ──
1790: 36: multipart.core()
1792: 40: putfield Entity.invulnerableTime = 0
1794: 44: multipart.hitPart()
1795: 47: aload 4                            // DamageSource left
1796: 49: fload_2                            // damage 参数
1798: 52: fload 7 -> fmul                    // damage × (1 - armorIgnore)
1799: 53: Entity.hurt(source, value)

// ── 第 2 笔 ──
1802: 58: multipart.core()
1804: 62: putfield Entity.invulnerableTime = 0
1806: 66: multipart.hitPart()
1807: 69: aload 5                            // DamageSource right
1808: 71: fload_2                            // damage 参数
1810: 74: fload 6 -> fmul                    // damage × armorIgnore
1811: 75: Entity.hurt(source, value)
```

翻译成 Java：

```java
private void tacAttackEntity(MaybeMultipartEntity multipart, float damage,
                             Pair<DamageSource, DamageSource> sources) {
    DamageSource left  = sources.getLeft();
    DamageSource right = sources.getRight();

    float armorIgnore = Mth.clamp(this.armorIgnore, 0.0f, 1.0f);
    float passThrough = 1.0f - armorIgnore;

    multipart.core().invulnerableTime = 0;
    multipart.hitPart().hurt(left,  damage * passThrough);   // 第 1 笔

    multipart.core().invulnerableTime = 0;
    multipart.hitPart().hurt(right, damage * armorIgnore);   // 第 2 笔
}
```

### 与运行日志对照

2026-12-19 09:53:06 实测：

```
[ValoDmg] GJTnap[classic] -> enemy1 amount=26.00 ...
[ValoDmg] GJTnap[classic] -> enemy1 amount=26.00 ...
```

更早一版（未接管时）的原始值：

```
amount=41.60   ← 104 × 0.4
amount=62.40   ← 104 × 0.6
```

`41.6 + 62.4 = 104`，其中 `0.4 + 0.6 = 1.0`。

### 推论

**「一枪两个伤害」是 TACZ 的护甲穿透机制**：把一次伤害按 `armorIgnore` 拆成「可被护甲吸收」与「无视护甲」两部分，分别走两条 `DamageSource` 通道。

**两笔之和 = 一个完整伤害。** 这不是重复结算。

---

## §4 爆头倍率在子弹创建时固化

### 写入位置（构造函数）

`EntityKineticBullet` 构造函数 offset 137-156：

```
246: 137: aload_0
247: 138: fload 12
248: 140: fconst_0
249: 141: fconst_1
250: 142: Mth.clamp(f12, 0f, 1f)
251: 145: putfield #297  // armorIgnore

252: 148: aload_0
253: 149: fload 13
254: 151: fconst_0
255: 152: Math.max(f13, 0f)
256: 155: putfield #305  // headShot
```

`f13` 的来源在 offset 108-132 附近，通过 `AttachmentCacheProperty.getCache(...)` 取得。

**即：`headShot` 在子弹对象构造时一次性写入，之后不再变化。**

### 读取位置（命中处理）

`getDamage` 被调用的方法（offset 108-121）：

```
1139: 108: getDamage(Vec3)                    → fstore 9   (damage)
1141: 113: aload_0
1142: 114: getfield #305  // headShot
1144: 118: Math.max(..., 0f)                  → fstore 10  (headMultiplier)

1146: 123: new EntityHurtByGunEvent$Pre
1155: 140: fload 9   ← damage
1158: 148: fload 10  ← headMultiplier
1164: 161: EVENT_BUS.post(event)
```

**`headShot` 被作为独立参数传入 `EntityHurtByGunEvent.Pre`，而不是直接乘到 `damage` 上。**

### 与实际观测的矛盾解释

2026-12-19 09:52:52 日志：

```
[ValoBullet] tacAttackEntity hooked. gun=classic headShot(before)=3.0 target=3.0
[ValoBullet] hurt gun=classic amount=41.60 base=104.00 ratio=0.400
```

- `headShot(before)=3.0`：注入成功，字段值确实是 3.0
- 但 `tacAttackEntity` 收到的 `damage = 104`

`104 = 26 × 4`，其中 `4` 是**原始 json 的 `head_shot_multiplier`**。

**因为 `damage` 参数在调用 `tacAttackEntity` 之前就已经算好并乘上了倍率，在 `tacAttackEntity` HEAD 处改 `this.headShot` 对已经算好的参数无效。**

---

## §5 综合：为什么 without mixin 不可行

### 若完全不改（原枪包 + 原 TACZ）

| 环节 | 实际结果 | 官方期望 |
|---|---|---|
| Vandal 身体 | 9 | 40 |
| Vandal 爆头 | 36（9×4） | 160 |
| 100 血致死枪数 | 12 枪 | 3 枪 |
| 判官 | 40（10 颗 × 4） | 144（12 颗 × 12） |

**手感完全不成立。**

### 若只改 json（无 Mixin）

可以修正 `damage` 与 `head_shot_multiplier`，但会遇到：

1. **两次 `hurt` 无法区分「这是拆分的第二笔」还是「真的多部位命中」**
   日志证明第二笔不是重复（§3），但没有代码去合并或按官方规则处理时，事件层看到的就是两个独立伤害事件。

2. **护甲吸收被应用两次**
   两笔都走 `LivingHurtEvent` → 我方 `applyArmor` 会各自扣一次护甲，等效护甲消耗翻倍。

3. **无法在数值层面统一**
   `damage`、`damageModifier`、`modifyProperty(DAMAGE)`、`shotDamageMultiplier`、距离档位、`armorIgnore` 拆分六层叠加，靠改 json 只能控制其中两层。

### 若改 json + 事件层（无 Mixin）

事件层能拿到 `LivingHurtEvent`，但：

- 拿不到「这是第几笔」（除非自行用 tick+次数推断，已被证明会误判）
- 拿不到 `headShot` 是否真的应用
- 拿不到 `damage` 参数的原值（事件里的 `amount` 已经是乘完倍率又拆完的值）

**实测反例**：试图用 `amount / 官方身体值` 的比值判断部位。

| 枪 | 观测 amount | 比值（÷官方身体值） | 判定结果 |
|---|---|---|---|
| Classic 头部 | 41.6 | 41.6 / 26 = **1.6** | 落在身体区间 → **误判** |
| Classic 头部 | 62.4 | 62.4 / 26 = **2.4** | 命中头部区间 → 正确 |
| Ghost 头部 | 60.0 | 60.0 / 30 = **2.0** | **落在盲区 → 误判** |

比值随距离档位、`armorIgnore` 拆分比变化，没有一个固定的阈值能覆盖全部情况。

### 结论

**必须在 TACZ 计算伤害之前或施加伤害的那一刻接管**，也就是必须使用 Mixin。原因：

1. 唯一能可靠获得「真实倍率」的位置是 `getDamage()` 的返回值与其调用点
2. 唯一能可靠区分「拆分第二笔」与「多部位命中」的位置是 `tacAttackEntity` 内部
3. `headShot` 字段在构造时固化，只有 Mixin 能在构造期或使用期介入

---

## §6 当前实现的已知缺陷（基于本报告修正）

| 缺陷 | 现状 | 正确做法 |
|---|---|---|
| **把拆分的第二笔当成重复伤害取消** | `dedupSameTick` 会把 `damage×armorIgnore` 那笔的 delta 设为 0 | 两笔都应保留，或先在 `tacAttackEntity` 里合并为一次 `hurt` |
| `tacAttackEntity` HEAD 改 `headShot` 无效 | 字段已固化，参数已算好 | 改为在调 `tacAttackEntity` 之前（`EntityHurtByGunEvent.Pre` 阶段）或 `getDamage` 内部处理 |
| 用 `baseDamage` 判断部位失败 | 实测 `base=104`，不是单颗基础值 | 应改为读取 `headShot` 字段与 `damage` 的比值关系，或直接拦截 `EntityKineticBullet` 的倍率乘法点 |

---

## 附录：证据复现方法

```powershell
# 1. 解出 TACZ 的 class
Expand-Archive "mods\[永恒枪械工坊：零] tacz-1.20.1-1.1.8-hotfix.jar" -DestinationPath D:\dsh\cache\tmp\taczjar

# 2. 反编译目标方法
javap -p -c -classpath D:\dsh\cache\tmp\taczjar `
  com.tacz.guns.entity.EntityKineticBullet > bullet.txt

# 3. 关键字段/方法
#    applyShotgunDamageSpread  → damageModifier = 1f / count
#    getDamage(Vec3)           → pair.damage × damageModifier × modifyProperty × shotDamageMultiplier
#    tacAttackEntity           → 两次 hurt：damage×(1-ai) 与 damage×ai
#    构造函数 offset 137-156    → this.headShot = max(f13, 0)

# 4. 枪包原始数值
Expand-Archive "tacz\Valorant_gunpack_v0.1.4_beta3_fix1.zip.orig.bak" -DestinationPath D:\dsh\cache\tmp\gp_orig
Get-Content D:\dsh\cache\tmp\gp_orig\data\valorant\data\guns\vandal_data.json
```
