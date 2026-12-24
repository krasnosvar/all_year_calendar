# All Year Calendar

Full-Year Calendar view for Android - bringing the flagship
Apple/Samsung full-year calendar overview experience to Sony,
Ulefone, Pixel, and all other Android devices.

*Tap a day -> schedule by the hour -> get notified.*

## Features

- **Year view** - all 12 months on one scrollable screen, dark theme,
  today circled, and days with items marked with a dot.
- **Day view** - a 24-hour timeline to add events with 5-minute steps
  and optional reminders.
- **Reminders** - exact notifications via `AlarmManager`, rescheduled
  automatically after device reboot.
- **Home-screen widgets** - Month Calendar, Today, Two Months, and
  Upcoming Events widgets with theme and accent color support.
- **Settings** - choose Monday or Sunday as the first day of the week,
  toggle weekday header labels, pick theme mode, accent colors, and
  sync with device calendars.
- **Privacy** - all data is stored locally on your device.

## Screenshots

### 1. Full-Year Overview & Month View

<img src="sceens/photo_1_2026-11-18_19-22-44.jpg" width="260"
  alt="Full-Year Overview" />
<img src="sceens/photo_2_2026-11-18_19-22-44.jpg" width="260"
  alt="Month View" />

### 2. Day Schedule & Settings

<img src="sceens/photo_3_2026-11-18_19-22-44.jpg" width="260"
  alt="Day View" />
<img src="sceens/photo_2_2026-11-18_19-22-28.jpg" width="260"
  alt="Settings" />

### 3. Home-Screen Widget & Launcher Icon

<img src="sceens/photo_4_2026-11-18_19-22-44.jpg" width="260"
  alt="Home-Screen Widget" />
<img src="sceens/photo_5_2026-11-18_19-22-44.jpg" width="260"
  alt="Launcher Icon" />

## Download

[![Google Play][badge-play]][url-play]
[![F-Droid][badge-fdroid]][u-fdr]
[![GitHub Releases][badge-gh]][url-gh]

- [Google Play][url-play] (Coming Soon)
- [F-Droid][u-fdr] (Coming Soon)
- [GitHub Releases APK][url-gh]

## Flavors (`play` vs `foss`)

This project builds two product flavors:

- **`play`** - Google Play edition. 100% free with all features
  unlocked, no billing libraries, and no external donation links in
  order to comply with Google Play payment policy.
- **`foss`** - Free and Open Source edition for F-Droid and GitHub
  Releases. 100% free with all features unlocked, zero proprietary
  libraries or trackers, and voluntary external donation links.

## Support & Donations

If you find this project useful, you can support independent
open-source development:

[![Ko-fi][b-kofi]][u-kofi]
[![Patreon][b-pat]][u-pat]
[![Liberapay][b-lib]][u-lib]
[![Boosty][b-bst]][u-bst]
[![Telegram Tribute][b-trb]][u-trb]

- **International:**
  [Ko-fi][u-kofi] - [Patreon][u-pat] - [Liberapay][u-lib]
- **RU & Telegram:**
  [Boosty][u-bst] - [Tribute (Telegram)][u-trb] - [Tribute (Web)][u-trw]
- **Crypto (USDT ERC-20 / ETH):**
  `0x7e006E233bA7717488811b9181c5Efd2A11c543b`
- **Crypto (BTC Native SegWit):**
  `bc1qmkdfpv8pc3wq3skl27kzfvldcgv9k2jvegrkwn`
- Full details and all platforms: [DONATE.md](DONATE.md).

## Build Instructions

### Cloud Build (GitHub Actions)

Pushing a version tag (`v*`, e.g. `v1.0.5`) automatically builds and
signs both `foss` APK and `play` AAB in GitHub Actions:

- Signed FOSS `.apk` is published to GitHub Releases and Artifacts.
- Signed Google Play `.aab` is uploaded to GitHub Actions Artifacts.

### Local Build

Requirements: JDK 21, Android SDK (API 24+ target devices), and
`local.properties` pointing to your SDK:

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# FOSS release APK (F-Droid / GitHub)
./gradlew assembleFossRelease

# Google Play release bundle (AAB)
./gradlew bundlePlayRelease

# Debug variants
./gradlew assembleFossDebug
./gradlew assemblePlayDebug
```

---

## Русская версия

### О проекте

Full-Year Calendar для Android - обзор всего года на одном экране в
духе флагманских календарей Apple и Samsung для смартфонов Sony,
Ulefone, Pixel и любых других устройств Android.

*Нажмите на день -> спланируйте по часам -> получите напоминание.*

### Возможности

- **Обзор года** - все 12 месяцев на одном прокручиваемом экране,
  тёмная тема, выделение сегодняшнего дня и отметки дней с делами.
- **План дня** - 24-часовая лента с шагом 5 минут и напоминаниями.
- **Напоминания** - точные уведомления через `AlarmManager` с
  автоматическим восстановлением после перезагрузки.
- **Виджеты рабочего стола** - месяц, сегодня, два месяца и список
  ближайших событий с поддержкой тем и цвета акцента.
- **Настройки** - выбор начала недели (понедельник или воскресенье),
  подписей дней недели, темы, цвета акцента и синхронизации с
  календарями устройства.
- **Приватность** - все данные хранятся локально на устройстве.

### Скриншоты

#### 1. Обзор всего года и экран месяца

<img src="sceens/photo_1_2026-11-18_19-22-44.jpg" width="260"
  alt="Обзор года" />
<img src="sceens/photo_2_2026-11-18_19-22-44.jpg" width="260"
  alt="Экран месяца" />

#### 2. Расписание дня и настройки

<img src="sceens/photo_3_2026-11-18_19-22-44.jpg" width="260"
  alt="Расписание дня" />
<img src="sceens/photo_2_2026-11-18_19-22-28.jpg" width="260"
  alt="Настройки" />

#### 3. Виджет на рабочем столе и иконка в лаунчере

<img src="sceens/photo_4_2026-11-18_19-22-44.jpg" width="260"
  alt="Виджет месяца" />
<img src="sceens/photo_5_2026-11-18_19-22-44.jpg" width="260"
  alt="Иконка приложения" />

### Скачать

[![Google Play][badge-play]][url-play]
[![F-Droid][badge-fdroid]][u-fdr]
[![GitHub Releases][badge-gh]][url-gh]

- [Google Play][url-play] (скоро)
- [F-Droid][u-fdr] (скоро)
- [GitHub Releases APK][url-gh]

### Варианты сборки (`play` и `foss`)

Проект собирается в двух вариантах (flavors):

- **`play`** - версия для Google Play. Все функции доступны бесплатно,
  без библиотек биллинга и без внешних ссылок на донаты внутри
  приложения в соответствии с правилами Google Play.
- **`foss`** - полностью бесплатная версия с открытым исходным кодом
  для F-Droid и GitHub Releases. Все функции разблокированы, без
  проприетарных библиотек и трекеров, с добровольными ссылками на
  поддержку проекта.

### Поддержка и донаты

Если проект оказался полезным, вы можете добровольно поддержать
независимую open-source разработку:

[![Ko-fi][b-kofi]][u-kofi]
[![Patreon][b-pat]][u-pat]
[![Liberapay][b-lib]][u-lib]
[![Boosty][b-bst]][u-bst]
[![Telegram Tribute][b-trb]][u-trb]

- **Международные карты и PayPal:**
  [Ko-fi][u-kofi] - [Patreon][u-pat] - [Liberapay][u-lib]
- **Карты РФ, СНГ и Telegram:**
  [Boosty][u-bst] - [Tribute (Telegram)][u-trb] - [Tribute (Web)][u-trw]
- **Криптовалюта (USDT ERC-20 / ETH):**
  `0x7e006E233bA7717488811b9181c5Efd2A11c543b`
- **Криптовалюта (BTC Native SegWit):**
  `bc1qmkdfpv8pc3wq3skl27kzfvldcgv9k2jvegrkwn`
- Все площадки и реквизиты: [DONATE.md](DONATE.md).

### Инструкция по сборке

#### Облачная сборка (GitHub Actions)

При пуше тега версии (`v*`, например `v1.0.5`) GitHub Actions
автоматически собирает и подписывает оба варианта в облаке:

- Подписанный FOSS `.apk` публикуется в GitHub Releases и Artifacts.
- Подписанный бандл `.aab` для Google Play выкладывается в Artifacts.

#### Локальная сборка

Требуются JDK 21, Android SDK (устройства с Android 7.0 / API 24+) и
файл `local.properties` с путём к SDK:

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# Релизный APK для F-Droid / GitHub (FOSS)
./gradlew assembleFossRelease

# Релизный бандл для Google Play (AAB)
./gradlew bundlePlayRelease

# Отладочные сборки (Debug)
./gradlew assembleFossDebug
./gradlew assemblePlayDebug
```

[badge-play]: https://img.shields.io/badge/Google_Play-Coming_Soon-green
[badge-fdroid]: https://img.shields.io/badge/F--Droid-Coming_Soon-blue
[badge-gh]: https://img.shields.io/badge/GitHub-Releases_APK-black
[url-play]: https://github.com/krasnosvar/all_year_calendar/releases
[u-fdr]: https://f-droid.org/packages/io.github.krasnosvar.allyearcalendar.foss
[url-gh]: https://github.com/krasnosvar/all_year_calendar/releases
[b-kofi]: https://img.shields.io/badge/Ko--fi-denkras-00E5FF?logo=ko-fi
[b-pat]: https://img.shields.io/badge/Patreon-denkras-FF2E93?logo=patreon
[b-lib]: https://img.shields.io/badge/Liberapay-denkras-FFB800?logo=liberapay
[b-bst]: https://img.shields.io/badge/Boosty-krasnosvar-FF2E93?logo=boosty
[b-trb]: https://img.shields.io/badge/Tribute-Telegram-00E5FF?logo=telegram
[u-kofi]: https://ko-fi.com/denkras
[u-pat]: https://patreon.com/denkras
[u-lib]: https://liberapay.com/denkras
[u-bst]: https://boosty.to/krasnosvar
[u-trb]: https://t.me/tribute/app?startapp=dW5Q
[u-trw]: https://web.tribute.tg/d/W5Q
