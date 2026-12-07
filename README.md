# Etched

**English** · [Русский](#russian)

---

<a id="english"></a>

## English

Etched lets you make your own music discs. Etch a track from a link onto a disc, pick a label, dye it
any colour you like, name it — and then play it in the world on a boombox, an album jukebox, a radio or
a jukebox minecart.

Works in single player, on LAN and on multiplayer servers (install it on both the client and the server).

### Requirements

| | |
|---|---|
| Minecraft | **26.1.2** |
| Fabric Loader | **0.20.1 or newer** |
| Fabric API | **0.155.4+26.1.2 or newer** |

### Installation

1. Install Fabric Loader for Minecraft 26.1.2.
2. Put `Fabric API` and `Etched` into your `mods` folder.
3. On a server, put the same two files into the server's `mods` folder.

### Blocks and items

| | |
|---|---|
| **Etching Table** | writes a track from a link onto a blank disc |
| **Album Jukebox** | plays up to 9 discs in a row |
| **Radio** | plays a link on repeat, with a URL field |
| **Portal Radio** | a radio that appears when a normal radio ends up in the Nether |
| **Music Label** | the paper label of a disc: title, artist and colour |
| **Blank Music Disc** | an empty disc ready for etching |
| **Etched Music Disc** | a finished recording |
| **Boombox** | a portable player that holds one disc |
| **Album Cover** | cover art for a disc or album |
| **Jukebox Minecart** | a record player on rails |

Everything is also available in the **Etched** creative tab.

### Getting started

1. Craft an **Etching Table**, a **Music Label** and a **Blank Music Disc**.
2. Put the blank disc and the label into the table.
3. Paste a link to the track and choose a label style.
4. Take the finished disc from the result slot.

Then right-click a **Boombox** with the disc to play it, or drop discs into an **Album Jukebox** or a
**Jukebox Minecart**.

### Music links

- Direct links to `.mp3`, `.wav` and `.ogg` files.
- Track pages on **SoundCloud** and **Bandcamp**.
- Vanilla Minecraft discs already work as records for the boombox, album jukebox and minecart.

Long links are fine; if a link cannot be used, the game tells you why.

### Editing a disc

Right-click an **etched disc** in your hand:

- **Name** — rename the track.
- **Disc / Label 1 / Label 2** — drop a dye into each slot to recolour the disc and both parts of its label.
- **Preview** — the slot on the right shows exactly what the disc will look like.

Dyes are only used up when you press **Done**. If you close the window instead, they stay in your
inventory. Shift+left-click moves a dye into the first free slot.

Only the player who made a disc can rename or recolour it.

### Boombox controls

| Action | Result |
|---|---|
| Right-click with a disc | insert the disc |
| **Shift + right-click** | pause / resume |
| Right-click without a disc | open the boombox menu (if enabled) |

Pausing keeps the position: resuming continues the same track from the same place.

### Options

Both files are read from the `config` folder:

| File | Option | Default | Effect |
|---|---|---|---|
| `etched-client.json` | `forceStereo` | `false` | always play music in stereo |
| | `smoothParrotAnimation` | `true` | smooth parrot dancing animation |
| `etched-server.json` | `useBoomboxMenu` | `false` | open a menu instead of inserting a disc directly |
| | `useAlbumCoverMenu` | `false` | enable the album cover menu |

### Known limitations

- **Album covers** are shown as a flat picture, not as a rendered model.
- **Bard villagers** exist, but they do not trade yet.
- A **boombox dropped on the ground** does not play.
- Disc and label colours come **only from dyes** — there is no colour picker in the window.

### Credits

Original mod by **Moonflower Team** — Ocelot, Jackson, Farcr (art), AstraZoey (sound design).
Licensed under **GPLv3**. Links: [Modrinth](https://modrinth.com/mod/etched) · [GitHub](https://github.com/MoonflowerTeam/etched).

---

<a id="russian"></a>

## Русский

Etched позволяет делать собственные музыкальные пластинки. Запишите трек по ссылке на пластинку,
выберите ярлык, покрасьте его в любой цвет, дайте треку название — и слушайте его в мире через
бумбокс, альбом-джукбокс, радио или вагонетку-проигрыватель.

Работает в одиночной игре, по локальной сети и на многопользовательских серверах (мод нужен и
клиенту, и серверу).

### Требования

| | |
|---|---|
| Minecraft | **26.1.2** |
| Fabric Loader | **0.20.1 или новее** |
| Fabric API | **0.155.4+26.1.2 или новее** |

### Установка

1. Установите Fabric Loader для Minecraft 26.1.2.
2. Положите `Fabric API` и `Etched` в папку `mods`.
3. На сервере положите те же два файла в папку `mods` сервера.

### Блоки и предметы

| | |
|---|---|
| **Гравировальный стол** | записывает трек по ссылке на пустую пластинку |
| **Альбом-джукбокс** | проигрывает до 9 пластинок подряд |
| **Радио** | проигрывает ссылку по кругу, есть поле для URL |
| **Портал-радио** | радио, которое появляется, если обычное радио попало в Нижний мир |
| **Музыкальный ярлык** | бумажный ярлык пластинки: название, исполнитель, цвет |
| **Пустая пластинка** | заготовка под гравировку |
| **Гравированная пластинка** | готовая запись |
| **Бумбокс** | переносной проигрыватель на одну пластинку |
| **Обложка альбома** | обложка для пластинки или альбома |
| **Вагонетка-джукбокс** | проигрыватель на рельсах |

Всё это также лежит во вкладке **Etched** в творческом режиме.

### С чего начать

1. Скрафтите **гравировальный стол**, **музыкальный ярлык** и **пустую пластинку**.
2. Положите пластинку и ярлык в стол.
3. Вставьте ссылку на трек и выберите вид ярлыка.
4. Заберите готовую пластинку из слота результата.

Дальше нажмите ПКМ пластинкой по **бумбоксу**, чтобы включить музыку, или положите пластинки в
**альбом-джукбокс** / **вагонетку-джукбокс**.

### Ссылки на музыку

- Прямые ссылки на файлы `.mp3`, `.wav` и `.ogg`.
- Страницы треков в **SoundCloud** и **Bandcamp**.
- Обычные пластинки Minecraft тоже подходят для бумбокса, альбом-джукбокса и вагонетки.

Длинные ссылки подходят; если ссылку использовать нельзя, игра объяснит причину.

### Редактирование пластинки

Нажмите ПКМ по **гравированной пластинке** в руке:

- **Название** — переименовать трек.
- **Диск / Ярлык 1 / Ярлык 2** — положите краситель в слот, чтобы перекрасить сам диск и обе части ярлыка.
- **Предпросмотр** — слот справа показывает, как пластинка будет выглядеть.

Красители расходуются только после нажатия **«Готово»**. Если просто закрыть окно, они останутся в
инвентаре. Shift+ЛКМ переносит краситель в первый свободный слот.

Переименовать и перекрасить пластинку может только тот, кто её сделал.

### Управление бумбоксом

| Действие | Результат |
|---|---|
| ПКМ с пластинкой | вставить пластинку |
| **Shift + ПКМ** | пауза / продолжить |
| ПКМ без пластинки | открыть меню бумбокса (если включено) |

Пауза сохраняет место: при возобновлении трек играет с того же момента.

### Настройки

Оба файла лежат в папке `config`:

| Файл | Параметр | По умолчанию | Что делает |
|---|---|---|---|
| `etched-client.json` | `forceStereo` | `false` | всегда играть музыку в стерео |
| | `smoothParrotAnimation` | `true` | плавная анимация танцующего попугая |
| `etched-server.json` | `useBoomboxMenu` | `false` | открывать меню вместо прямой вставки пластинки |
| | `useAlbumCoverMenu` | `false` | включить меню обложки альбома |

### Известные ограничения

- **Обложки альбомов** показываются плоской картинкой, а не объёмной моделью.
- **Житель-бард** есть, но пока не торгует.
- **Бумбокс, лежащий на земле**, не играет.
- Цвет пластинки и ярлыков задаётся **только красителями** — палитры в окне нет.

### Благодарности

Оригинальный мод — **Moonflower Team**: Ocelot, Jackson, Farcr (арт), AstraZoey (звуковой дизайн).
Лицензия — **GPLv3**. Ссылки: [Modrinth](https://modrinth.com/mod/etched) · [GitHub](https://github.com/MoonflowerTeam/etched).
