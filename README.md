# KeyCombat (Fabric 1.21.11)

Mod Fabric doc lap, port tu 2 module Meteor Client addon `KeyCrystal` va `KeyAnchor`
sang dang standalone client mod, khong con phu thuoc framework `cc.silk.*`.
Da co san Gradle Wrapper (lay tu nhanh `1.21.11` chinh thuc cua fabric-example-mod)
nen chi can co JDK 21 + mang la build duoc, khong can cai Gradle rieng.

## Tinh nang
- **Auto Crystal PvP** (phim `C` mac dinh) - giu phim: tu dong dat/no crystal,
  co anti-suicide (chi hoat dong khi dang dung tren dat), anti-weakness (rut
  kiem khi dinh Weakness truoc khi danh), % chance dat/pha, delay ngau nhien.
- **Auto Anchor PvP** (phim `X` mac dinh) - giu phim: tu dong nap charge/kich no
  respawn anchor, tu dong dat anchor moi neu chua co.

Doi phim trong `Options > Controls > KeyCombat` sau khi cai mod.

## Build

Can co: JDK 21, mang internet (lan dau se tai Minecraft 1.21.11 + Yarn +
Fabric Loader/API tu maven.fabricmc.net va piston-meta.mojang.com).

```bash
cd keycombat
./gradlew build          # Linux/macOS
gradlew.bat build        # Windows
```

File jar ket qua: `build/libs/keycombat-1.0.0.jar` (lay ban khong co hau to
`-sources`/`-dev`). Bo vao thu muc `mods` cua:
- Fabric Loader `0.19.3` tro len
- Fabric API `0.141.4+1.21.11`
- Minecraft `1.21.11`

## Cac thong so da xac minh (thang 7/2026)

1.21.11 la ban Java Edition cuoi cung con obfuscated (build.gradle dung Loom
plugin **`net.fabricmc.fabric-loom-remap`** thay vi `fabric-loom` cu, vi Fabric
da tach rieng 2 plugin cho ban obfuscated/khong-obfuscated). Cac so trong
`gradle.properties`:
- `yarn_mappings=1.21.11+build.4` - build Yarn moi nhat da tim thay tren
  maven.fabricmc.net cho 1.21.11.
- `loader_version=0.19.3`, `fabric_version=0.141.4+1.21.11` - lay tu nhanh
  `1.21.11` cua repo mau `FabricMC/fabric-example-mod`.
- Neu luc ban build co ban Yarn/Loader/Fabric API moi hon, cu vao
  https://fabricmc.net/develop/ chon Minecraft `1.21.11` de cap nhat lai cho
  chac (khong bat buoc, ban dang dung da la ban on dinh).

## Nhung cho van nen tu kiem tra lai (rieng cua logic mod, khong lien quan Loom)

1. **`MinecraftClientAccessor`** (`src/main/java/.../mixin/`): mixin nay goi
   2 method private `doAttack()` / `doItemUse()` cua `MinecraftClient` - ten
   nay dung cho nhieu ban Yarn 1.21.x truoc do; neu build bao loi khong tim
   thay target method, mo `MinecraftClient` qua `genSourcesWithVineflower`
   trong IDE roi tim lai 2 method private khong tham so duoc goi tu vong lap
   xu ly input chuot.
2. **Item "an toan" de kich no Respawn Anchor** (`AnchorPvP.swapToSword`):
   ban goc dung 1 item khong doc duoc ten that (chi con dang `class_XXXX`
   trong file decompile ban dua) truoc, roi moi fallback sang kiem. Minh don
   gian hoa lai chi dung kiem (sword) trong hotbar de right-click - vi kiem
   khong co hanh dong "use" nen se kich hoat dung tuong tac cua block (kich no
   anchor) ma khong bi tieu hao/dat nham item. Neu hotbar khong co kiem thi
   nhanh nay se khong lam gi, sua lai trong `swapToSword` neu muon dung item
   khac (vi du: khien).
