# Etched — Fabric 26.1.2

**English** · [Русский](#russian)

---

<a id="english"></a>

## English

A port of **Etched 5.1.0** by the [Moonflower Team](https://github.com/MoonflowerTeam/etched) from NeoForge 1.21.1 to **Fabric for Minecraft 26.1.2**.

Etched adds an etching table, boomboxes, album jukeboxes, radios and jukebox minecarts: record music onto discs from a URL (MP3 / WAV / OGG, SoundCloud, Bandcamp), dye labels and discs, rename tracks and play vinyl in the world.

### Requirements

| Component | Version |
|---|---|
| Minecraft | **26.1.2** |
| Fabric Loader | **0.20.1+** |
| Fabric API | **0.155.4+26.1.2** |
| Java | **25** |

### Installation

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.1.2.
2. Put these files into your `mods/` folder:
   - `fabric-api-0.155.4+26.1.2.jar` (or a compatible version);
   - `etched-5.1.0.jar`.
3. Launch the game.

> The mod is declared **client-side** (`"environment": "client"`): single player and the integrated server work, while a dedicated server will refuse to load it. Dedicated server support is a separate task (see "Limitations").

### Building

```bash
./gradlew build
```

- The Gradle JVM must be **JDK 25** (Loom 1.19 requires JVM 25).
- Output: `build/libs/etched-5.1.0.jar`.

A prebuilt jar is already present in `build/libs`. It was produced from these same sources against Minecraft 26.1.2 and Fabric API 0.155.4+26.1.2 (`javac --release 25`) with the jlayer library shaded into the archive. The `build.gradle` is a standard Fabric Loom script intended for a regular machine (in a restricted environment Loom may fail while downloading/preparing Minecraft).

### What the mod adds

#### Blocks

| Block | Purpose |
|---|---|
| **Etching Table** | writes music from a URL onto a blank disc |
| **Album Jukebox** | 9-slot record player, plays discs in order |
| **Radio** | streaming playback of a URL with an in-game URL field |
| **Portal Radio** | radio variant created when a regular radio enters the Nether |

#### Items

| Item | Purpose |
|---|---|
| **Music Label** | stores artist/title and colour; dyed with dyes |
| **Blank Music Disc** | craftable blank, dyed with dyes |
| **Etched Music Disc** | a finished recording; right-click opens the editor |
| **Boombox** | portable player that holds one disc |
| **Album Cover** | cover art for a disc/album |
| **Jukebox Minecart** | record player on rails |

#### Playback

- Direct links to **MP3 / WAV / OGG**; the URL check tries HEAD first and falls back to a GET with `Range: 0-0` when the server rejects HEAD.
- **SoundCloud** and **Bandcamp** tracks are resolved through their APIs.
- Minecraft's own sounds (vanilla music discs) are streamed as well.
- Boombox pause/resume works on the OpenAL channel: audio freezes and continues from the same sample, with no restart and no crackle.

#### Screens

- **Etching Table**: blank disc slot, label slot, URL field, label type selector (flat / cross / eye / parallel / star / gold) and a result slot.
- **Disc editor** (right-click an etched disc): track name, three dye slots — "Disc", "Label 1", "Label 2" — a crafting-table style arrow and a preview slot (the preview cannot be taken). Dyes are consumed **only** when you press "Done"; otherwise they are returned to your inventory. Shift+left-click moves a dye into the first free slot.
- **Album Jukebox**: 9 disc slots, track switching and a "now playing" line.
- **Radio**: URL field and an apply button.

#### Misc

- A dedicated **Etched** creative tab with every item and block.
- The **Bard** villager profession with a note-block workstation (trades are not populated yet, see limitations).
- Disc ownership: only the player who crafted a disc can rename or recolour it.

### Usage

#### Etch a disc
1. Craft an **Etching Table** and a **Music Label**.
2. Put a blank disc and the label into the table.
3. Enter a track URL and pick a label type.
4. Take the finished disc from the result slot.

#### Recolour a disc
1. Hold an etched disc and right-click.
2. Put dyes into the "Disc", "Label 1" and "Label 2" slots (Shift+left-click works).
3. Check the preview and press **"Done"** — only then are the dyes consumed.

#### Boombox
- Right-click the boombox with a disc to insert it.
- **Shift + right-click** the boombox to pause/resume.
- Right-click the boombox without a disc to open its menu (if `useBoomboxMenu` is enabled).

### Configuration

Files are read from (and created in) `config/`:

| File | Option | Default | Description |
|---|---|---|---|
| `etched-client.json` | `forceStereo` | `false` | always play stereo |
| | `smoothParrotAnimation` | `true` | smooth parrot animation |
| `etched-server.json` | `useBoomboxMenu` | `false` | use a menu instead of direct disc insertion |
| | `useAlbumCoverMenu` | `false` | enable the album cover menu |

### Limitations of this port

Details are in [PORTING.md](PORTING.md).

- **Client-side mod**: shared classes still reference client-only types, so dedicated servers are not supported.
- **Album cover** renders as a flat texture: `BlockEntityWithoutLevelRenderer` was removed in 26.1 and a `SpecialModelRenderer` is required.
- **Bard trades** are not populated: 26.1 defines trades through datapacks (`trade_set`); the profession and POI already exist.
- **Some mixins were not ported** (note blocks, particles, GUI hooks); ported ones are the village structure, item tint and sound channel accessors.
- **Datagen** was removed; generated resources live in `src/generated/resources`.
- **Sophisticated Core** compatibility is dropped (NeoForge-only API).
- Disc and label colours come **only from dyes** (no colour pickers in the UI).

### Project layout

```
src/main/java/gg/moonflower/etched/
  api/        — public API: records, sound, sources, utilities
  client/     — screens, renderers, caches, client sound
  common/     — blocks, block entities, items, menus, networking, recipes, components
  core/       — initializers, registries, config, mixins
src/main/resources/      — fabric.mod.json, mixins, assets and data
src/generated/resources/ — generated recipes, models, tags, loot
```

### License and credits

- License: **GPLv3** (same as the original mod).
- Original mod: **Moonflower Team** — Ocelot, Jackson, Farcr (art), AstraZoey (sound design).
- Links: [Modrinth](https://modrinth.com/mod/etched), [GitHub](https://github.com/MoonflowerTeam/etched).

This repository is an unofficial Fabric 26.1.2 port; please do not report port-specific bugs to the original authors without checking the NeoForge version first.

---

<a id="russian"></a>

## Русский

Порт мода **Etched 5.1.0** ([Moonflower Team](https://github.com/MoonflowerTeam/etched)) с NeoForge 1.21.1 на **Fabric для Minecraft 26.1.2**.

Мод добавляет гравировальный стол, бумбоксы, альбом-джукбоксы, радио и вагонетки-проигрыватели: можно записывать музыку на пластинки по ссылке (MP3 / WAV / OGG, SoundCloud, Bandcamp), красить ярлыки и диски красителями, переименовывать треки и слушать «винил» в мире.

### Требования

| Компонент | Версия |
|---|---|
| Minecraft | **26.1.2** |
| Fabric Loader | **0.20.1+** |
| Fabric API | **0.155.4+26.1.2** |
| Java | **25** |

### Установка

1. Установите Fabric Loader 0.20.1 или новее для Minecraft 26.1.2.
2. Положите в папку `mods/`:
   - `fabric-api-0.155.4+26.1.2.jar` (или совместимую версию);
   - `etched-5.1.0.jar`.
3. Запустите игру.

> Мод объявлен как **клиентский** (`"environment": "client"`): в одиночной игре и на встроенном сервере всё работает, а на выделенном сервере мод не загружается. Поддержка dedicated-серверов — отдельная задача (см. «Ограничения»).

### Сборка

```bash
./gradlew build
```

- Gradle JVM должен быть **JDK 25** (Loom 1.19 требует JVM 25).
- Результат: `build/libs/etched-5.1.0.jar`.

Готовый jar уже лежит в `build/libs`. Он собран из этих же исходников против Minecraft 26.1.2 и Fabric API 0.155.4+26.1.2 (`javac --release 25`), библиотека jlayer вшита в архив. Скрипт `build.gradle` — стандартный Fabric Loom; он предназначен для обычной машины (в ограниченной среде разработки подготовка Minecraft у Loom может падать).

### Что добавлено в игру

#### Блоки

| Блок | Назначение |
|---|---|
| **Гравировальный стол** (Etching Table) | запись музыки по ссылке на пустую пластинку |
| **Альбом-джукбокс** (Album Jukebox) | проигрыватель на 9 пластинок, играет по порядку |
| **Радио** (Radio) | потоковое воспроизведение ссылки, интерфейс для ввода URL |
| **Портал-радио** (Portal Radio) | радио, которое появляется при попадании обычного радио в Нижний мир |

#### Предметы

| Предмет | Назначение |
|---|---|
| **Музыкальный ярлык** | хранит исполнителя/название и цвет; красится красителями |
| **Пустая пластинка** | заготовка, красится красителями |
| **Гравированная пластинка** | готовая запись; ПКМ открывает редактор |
| **Бумбокс** | переносной проигрыватель, вставляется пластинка |
| **Обложка альбома** | обложка для пластинки/альбома |
| **Вагонетка-джукбокс** | проигрыватель на рельсах |

#### Воспроизведение

- Прямые ссылки на **MP3 / WAV / OGG**; при проверке ссылки мод сначала пробует HEAD, а если сервер его не поддерживает — обычный GET с `Range: 0-0`.
- **SoundCloud** и **Bandcamp** — разрешение треков через их API.
- Локальные звуки Minecraft (ванильные пластинки) играются потоково.
- Пауза и возобновление бумбокса работают через канал OpenAL: звук замирает и продолжается с того же места, без перезапуска и шума.

#### Интерфейсы

- **Гравировальный стол**: слот пустой пластинки, слот ярлыка, поле URL, выбор типа ярлыка (flat / cross / eye / parallel / star / gold), слот результата.
- **Редактор пластинки** (ПКМ по гравированной пластинке): название трека, три слота под красители — «Диск», «Ярлык 1», «Ярлык 2», стрелка как на верстаке и слот предпросмотра (из него нельзя взять предмет). Красители расходуются **только** по кнопке «Готово», иначе возвращаются в инвентарь. Shift+ЛКМ переносит краситель в первый свободный слот.
- **Альбом-джукбокс**: 9 слотов для пластинок, переключение треков, «сейчас играет».
- **Радио**: поле URL и кнопка применения.

#### Прочее

- Отдельная вкладка **Etched** в творческом режиме (все предметы и блоки мода).
- Профессия жителя **Бард** с рабочим местом — нотным блоком (торговля пока не заполнена, см. ограничения).
- Владелец пластинки: переименовать и перекрасить предмет может только игрок, который его изготовил.

### Как пользоваться

#### Записать пластинку
1. Скрафтите **гравировальный стол** и **музыкальный ярлык**.
2. Положите в стол пустую пластинку и ярлык.
3. Введите ссылку на трек и выберите тип ярлыка.
4. Заберите готовую пластинку из слота результата.

#### Перекрасить пластинку
1. Возьмите гравированную пластинку в руку и нажмите ПКМ.
2. Положите красители в слоты «Диск», «Ярлык 1», «Ярлык 2» (можно Shift+ЛКМ).
3. Посмотрите на предпросмотр и нажмите **«Готово»** — только тогда красители будут израсходованы.

#### Бумбокс
- ПКМ пластинкой по бумбоксу — вставить запись.
- **Shift + ПКМ** по бумбоксу — пауза/продолжить.
- ПКМ по бумбоксу без пластинки — открыть меню (если включена опция `useBoomboxMenu`).

### Конфигурация

Файлы создаются/читаются в `config/`:

| Файл | Параметр | По умолчанию | Описание |
|---|---|---|---|
| `etched-client.json` | `forceStereo` | `false` | всегда играть стерео |
| | `smoothParrotAnimation` | `true` | плавная анимация попугая |
| `etched-server.json` | `useBoomboxMenu` | `false` | включать меню бумбокса вместо вставки пластинки |
| | `useAlbumCoverMenu` | `false` | включать меню обложки альбома |

### Ограничения текущего порта

Подробности — в [PORTING.md](PORTING.md).

- **Клиентский мод**: общие классы ещё ссылаются на клиентские типы, поэтому dedicated-сервер не поддерживается.
- **Обложка альбома** рисуется плоской текстурой: `BlockEntityWithoutLevelRenderer` в 26.1 удалён, нужен `SpecialModelRenderer`.
- **Торговля барда** не заполнена: в 26.1 трейды задаются датапаком (`trade_set`), профессия и POI уже есть.
- **Часть миксинов не портирована** (нотные блоки, партиклы, GUI-хуки); портированы аксессоры структуры деревень, тинтов предметов и звуковых каналов.
- **Датаген** убран; готовые ресурсы лежат в `src/generated/resources`.
- **Sophisticated Core** не поддерживается (это API NeoForge).
- Цвета пластинки и ярлыков задаются **только красителями** (никаких палитр в интерфейсе).

### Структура проекта

```
src/main/java/gg/moonflower/etched/
  api/        — публичное API: записи, звук, источники, утилиты
  client/     — экраны, рендеры, кэши, звук (только клиент)
  common/     — блоки, блок-энтити, предметы, меню, сеть, рецепты, компоненты
  core/       — инициализаторы, реестры, конфиг, миксины
src/main/resources/      — fabric.mod.json, миксины, ассеты и данные мода
src/generated/resources/ — сгенерированные рецепты, модели, теги, лут
```

### Лицензия и благодарности

- Лицензия: **GPLv3** (как у оригинального мода).
- Оригинальный мод: **Moonflower Team** — Ocelot, Jackson, Farcr (арт), AstraZoey (звуковой дизайн).
- Ссылки: [Modrinth](https://modrinth.com/mod/etched), [GitHub](https://github.com/MoonflowerTeam/etched).

Этот репозиторий — неофициальный порт на Fabric 26.1.2; сообщения об ошибках порта не следует отправлять авторам оригинала без проверки на NeoForge-версии.
