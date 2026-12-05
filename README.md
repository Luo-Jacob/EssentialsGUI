# EssentialsGUI (Paper 26.2)

[![Paper](https://img.shields.io/badge/Paper-26.2-blue?style=flat-square)](https://papermc.io/)
[![Java](https://img.shields.io/badge/Java-25+-orange?style=flat-square)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-GPL--3.0-green?style=flat-square)](LICENSE)

**EssentialsGUI** is a Paper 26.2 adaptation of [EssentialsX](https://github.com/EssentialsX/Essentials) featuring a **minimalist, aesthetic GUI**, a complete **`coin` economy**, **Daily Check-in**, **Taxed Transfers**, **Server Market (Buy & Sell)**, **Player Auction House (Buy-Now + Escrow Bidding)**, **Titles Shop**, **Dimension + Title Chat Formatting**, and a **Flicker-Free Sidebar Scoreboard** — with **English (default)** and **Simplified Chinese (`zh_CN`)** support out of the box.

> **简体中文简介**：基于 EssentialsX 源码适配 **Paper 26.2** 的增强开源分支，改名为 **EssentialsGUI**。主打**美观 + 简约**的图形化菜单，内置 `coin` 货币系统、每日签到、带税率转账、服务器购买/收购商店、玩家拍卖行（一口价 + 预付托管竞拍 + 被顶自动退款 + 待领取仓库）、称号商店、维度+称号聊天格式、无闪烁侧边栏计分板，并支持中英双语一键切换。

---

## Features / 功能特性

- **Paper 26.2 Native Support**：Compiled against `io.papermc.paper:paper-api:26.2.build.135-stable` (Java 25), all 9 modules (`EssentialsGUI`, `Spawn`, `Chat`, `Protect`, `AntiBuild`, `Discord`, `DiscordLink`, `GeoIP`, `XMPP`) updated and verified.
- **Minimalist Main Menu (`/essgui` / `/menu`)**：Clean glass-framed dashboard for Homes, Warps, Kits (with live cooldown & item preview), Online Players, Help Center, and Admin Control Panel.
- **Coin Economy & Daily Check-in (`/essgui daily`)**：Unified `coin` currency across Essentials, Vault, GUIs, and Scoreboard; configurable daily reward + streak bonus.
- **Free Utilities for Non-OP Players**：Non-OP players can freely toggle `/fly` and use `/heal` & `/feed` via GUI or commands (configurable in `gui.yml`).
- **Taxed Transfers (`/essgui pay <player> [amount]`)**：Command or preset GUI transfer with OP-configurable tax rate (default `5%`).
- **Server Market (`/essgui servermarket`)**：Buy from server & Sell to server tabs, Shift-click bulk buy / Sell-All, fully customizable in `servermarket.yml` or in-game with `/essgui marketadmin`.
- **Auction House (`/essgui auction`)**：
  - List **any item** (full NBT/enchantment/custom metadata preserved) as **Buy-Now** (`/essgui auction sell <price>`) or **Auction/Bid** (`/essgui auction bid <startPrice>`).
  - Default **7-day** listing duration and **10** active listings per player (OP configurable).
  - **Prepaid Escrow & Auto-Refund**：Bids are held in escrow; outbid players are immediately refunded (even if offline!).
  - **Claim Box (`/essgui auction claim`)**：Won, expired, or cancelled items are safely delivered to the player's Claim Box — zero item loss even when offline or inventory is full.
- **Titles Shop & Chat Format (`/essgui titles`)**：Buy & equip chat titles with `coin` (`titles.yml` / `/essgui titleadmin`); chat automatically displays `[Dimension] [Title] Player » message`.
- **Flicker-Free Scoreboard**：Displays **Player Name**, **Coins (`coin`)**, **Ping (`ms`)**, and **Dimension (Overworld / Nether / The End)** in real time.
- **Bilingual (EN / 简体中文)**：Default English, switchable per-player via `/essgui lang` or the Main Menu button, or server-wide in `gui.yml` (`en` / `zh_CN` / `auto`).

---

## Installation / 安装方法

1. Download `EssentialsGUI-2.22.1-26.2.jar` (and any companion modules you need, such as `EssentialsXSpawn`, `EssentialsXChat`, etc.) from [Releases](https://github.com/Luo-Jacob/EssentialsGUI/releases).
2. Drop the JARs into your Paper 26.2 server's `plugins/` folder.
3. Start the server. Default configuration files will be generated in `plugins/EssentialsGUI/`:
   - `gui.yml` — Language, daily check-in, pay tax, auction rules, scoreboard, chat format, free utilities
   - `servermarket.yml` — Server buy & sell item catalog
   - `titles.yml` — Purchasable chat titles

---

## Commands & Permissions / 指令与权限

| Command | Description | Permission | Default |
|---|---|---|---|
| `/essgui` (`/menu`) | Open the minimalist Main Menu | `essentials.essgui` | `true` |
| `/essgui daily` | Claim daily `coin` check-in reward | `essentials.essgui` | `true` |
| `/essgui pay <player> [amount]` | Send `coin` (with tax) or open Pay GUI | `essentials.essgui` | `true` |
| `/essgui servermarket` | Open Server Market (Buy / Sell) | `essentials.essgui` | `true` |
| `/essgui auction` | Open Auction House (Browse / My / Claim) | `essentials.essgui` | `true` |
| `/essgui auction sell <price>` | List held item as Buy-Now | `essentials.essgui` | `true` |
| `/essgui auction bid <price>` | List held item as Auction | `essentials.essgui` | `true` |
| `/essgui auction offer <id> <amount>` | Place custom bid on an auction | `essentials.essgui` | `true` |
| `/essgui titles` | Open Titles Shop | `essentials.essgui` | `true` |
| `/essgui lang [en\|zh_CN]` | Switch GUI & Scoreboard language | `essentials.essgui` | `true` |
| `/essgui admin` | Open Admin Control Panel | `essentials.gui.admin` | `op` |
| `/essgui config <daily\|tax\|auctiondays\|auctionmax\|auctiontax> <value>` | Edit economy/auction settings live | `essentials.gui.admin` | `op` |
| `/essgui marketadmin <addbuy\|addsell\|delbuy\|delsell> <id> [price]` | Manage Server Market items from hand | `essentials.gui.admin` | `op` |
| `/essgui titleadmin <add\|del> <id> [price] [display...]` | Manage purchasable titles | `essentials.gui.admin` | `op` |
| `/essgui reload` | Reload all GUI, Market & Title configs | `essentials.gui.admin` | `op` |

---

## Building from Source / 源码编译

Requires **JDK 25**:

```bash
./gradlew assemble
./gradlew :EssentialsX:test
```

Compiled plugin JARs are output to each module's `build/libs/` directory (e.g. `Essentials/build/libs/EssentialsGUI-2.22.1-26.2.jar`).

---

## License / 开源协议

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**, following upstream [EssentialsX](https://github.com/EssentialsX/Essentials). See [LICENSE](LICENSE) for full details.
