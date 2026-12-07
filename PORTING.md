# Etched — Fabric 26.1.2 port

This branch/checkout contains **Etched 5.1.0 ported from NeoForge 1.21.1 to Fabric for Minecraft 26.1.2**.

## Target stack

| Component   | Version |
|-------------|---------|
| Minecraft   | 26.1.2 (unobfuscated, Mojang official names) |
| Fabric Loader | 0.20.1 |
| Fabric API  | 0.155.4+26.1.2 |
| Loom        | 1.19-SNAPSHOT |
| Java        | 25 |

Minecraft 26.1 no longer ships obfuscated, so the project needs **no mappings** configuration and the mod jar needs **no remapping** — Loom's `remapJar` is a no-op for production jars.

## Building

```
./gradlew build      # requires a JDK 25 as the Gradle JVM (Loom 1.19 requires JVM 25)
```

Output: `build/libs/etched-5.1.0.jar`.

The prebuilt artifact in `build/libs` was produced from these same sources and classpath
(Minecraft 26.1.2 + Fabric API 0.155.4+26.1.2, `javac --release 25`), with the jlayer library
nested under `META-INF/jars/`.

## What was done

* **Build system** — NeoForge ModDevGradle replaced with Fabric Loom (26.1 style build script,
  `fabric.mod.json`, `pack.mcmeta` for resource format 84 / data format 101).
* **Registration** — NeoForge `DeferredRegister`/`DeferredHolder` replaced with a small
  `RegistryEntry<T>` helper over `Registry.register`; all nine registries (items, blocks, block
  entities, data components, entity types, menus, recipe serializers, sounds, villager POI/profession,
  tags) were ported.
* **Mod lifecycle** — `ModInitializer`/`ClientModInitializer` entry points; NeoForge event bus
  replaced with Fabric API events; NeoForge config specs replaced with a small JSON config
  (`config/etched-client.json`, `config/etched-server.json`).
* **Networking** — NeoForge payload handlers rewritten on Fabric `CustomPacketPayload` +
  `PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`.
* **API drift 1.21.1 → 26.1.2** — `ResourceLocation` → `Identifier`, `GuiGraphics` →
  `GuiGraphicsExtractor` with the new extract-render-state screen model, `ItemInteractionResult` →
  `InteractionResult`, the `RecipeSerializer` record rework (map/stream codecs), `ValueInput`/
  `ValueOutput` block-entity serialization, the new `MenuType`/menu-data system, entity
  renderer/state split, `Minecart` package moves, `ItemStack` tooltip signature
  (`TooltipDisplay`), etc.
* **Client** — all six container screens (`EtchingScreen`, `AlbumJukeboxScreen`, `BoomboxScreen`,
  `AlbumCoverScreen`, `RadioScreen`, `EditMusicLabelScreen`), the jukebox minecart renderer,
  album cover cache, sound cache and GUI hooks were ported to the 26.1 rendering API.

## 26.1 item models

Minecraft 1.21.4+ (and 26.1) split item visuals into two layers that the old generated resources did not have:

* `assets/<ns>/items/<id>.json` — item model *definitions* (`{"model": {"type": "minecraft:model", "model": "etched:item/<name>"}}`);
* `assets/<ns>/models/item/<name>.json` — the baked model.

Ten definitions were added for the mod items (music label, blank/etched disc, boombox, album cover,
jukebox minecart, portal radio, etching table, album jukebox, radio). The old NeoForge-only bits were
removed from the models as well: `neoforge:separate_transforms` loaders (boombox), the removed
`overrides` predicates (boombox / etched disc) and the removed `minecraft:builtin/entity` parent
(album cover, now a flat generated model).

**Not yet done:** tint colours. 26.1 item tints are data driven (`tints` in the item definition using
`minecraft:dye` / `minecraft:constant`), so the component-driven label/disc colours
(`MusicLabelComponent`, `DiscAppearanceComponent`) still need a custom `ItemTintSource` type or a
dye component, and the etched-disc label patterns need `minecraft:range_dispatch` cases.

## Known gaps / not yet ported

These are documented in-code with `TODO(fabric):` markers:

1. **Album cover item rendering** — `BlockEntityWithoutLevelRenderer` no longer exists. Faithful
   rendering needs an `items/*.json` item-model definition plus a `SpecialModelRenderer` registered
   through a `ModelLoadingPlugin`, and corresponding resources. `AlbumCoverItemRenderer` currently
   only loads the overlay texture (the cache still composites downloaded covers).
2. **Item tint colours** — 26.1 removed the Java colour-provider API in favour of item-model JSON
   tint sources. Music labels/discs render un-tinted until the item models gain `tints`.
3. **Mixins** — only `StructureTemplatePoolAccessor` (village houses) survives. The note-block,
   jukebox-song, parrot/villager model, GUI, level-renderer and sound-engine mixins targeted
   internals that were removed or restructured in 26.1; they need to be re-implemented.
   Consequently: boomboxes on the ground do not play, note-block particles use Etched's own sound map,
   and the "hide playing text" GUI hook is a no-op.
4. **Villager trades** — 26.1 made villager trades data-driven (`TradeSet` registry). The Bard
   profession and POI exist, trades are not yet supplied (a `trade_set` data pack entry is required).
5. **Grindstone album-cover removal** and the **nether portal-radio conversion** — relied on NeoForge
   events; need dedicated mixins.
6. **Data generation** — the NeoForge `GatherDataEvent` providers were removed; the previously
   generated resources in `src/generated/resources` are still shipped. Datagen should be reintroduced
   with Fabric's `fabric-data-generation-api-v1` when the JSON formats are refreshed for 26.1.
7. **Sophisticated Core compatibility** was dropped (NeoForge-only mod API).
8. **Environment** — `fabric.mod.json` declares `"environment": "client"` because several shared
   classes still reference client-only types (boombox item, block sounds, playable records). Dedicated
   server support needs those references extracted behind client-only helpers.

## Notes for the next maintainer

* Recipe JSONs, item models, loot tables and tags in `src/generated/resources` still use the
  1.21.1-era formats. They load, but 1.21.4+ item-model definitions (`items/*.json`) will be needed
  for the special album-cover models.
* `EtchedMessages.init()` is called from `Etched#onInitialize`, and
  `EtchedMessages.registerClientReceivers()` from `EtchedClient#onInitializeClient`.