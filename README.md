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
- **Home-screen widget** - compact widget showing the current month
  with today circled and dotted event days.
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
[![F-Droid][badge-fdroid]][url-fdroid]
[![GitHub Releases][badge-gh]][url-gh]

- [Google Play][url-play] (Coming Soon)
- [F-Droid][url-fdroid] (Coming Soon)
- [GitHub Releases APK][url-gh]

## Flavors (`play` vs `foss`)

This project builds two product flavors:

- **`play`** - Google Play edition. Freemium model with an optional Pro
  in-app purchase to unlock Pro features and support development.
- **`foss`** - Free and Open Source edition for F-Droid and GitHub
  Releases. 100% free with all features unlocked and zero proprietary
  billing libraries or trackers.

## Support & Donations

If you enjoy All Year Calendar and want to support future updates,
any contribution is warmly appreciated!

- [Patreon][patreon] | [Boosty][boosty] | [Ko-fi][kofi]
- [Buy Me a Coffee][bmac] | [Liberapay][liberapay] | [PayPal][paypal]
- Crypto (USDT / TON / BTC) and subscription tiers: see
  [DONATE.md](DONATE.md).

## Build Instructions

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

## 🇷🇺 Русская версия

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
- **Виджет рабочего стола** - отображает текущий месяц с отметками
  сегодняшнего дня и запланированных событий.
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
[![F-Droid][badge-fdroid]][url-fdroid]
[![GitHub Releases][badge-gh]][url-gh]

- [Google Play][url-play] (скоро)
- [F-Droid][url-fdroid] (скоро)
- [GitHub Releases APK][url-gh]

### Варианты сборки (`play` и `foss`)

Проект собирается в двух вариантах (flavors):

- **`play`** - версия для Google Play. Модель freemium с опциональной
  встроенной покупкой Pro для поддержки разработки.
- **`foss`** - полностью бесплатная версия с открытым исходным кодом
  для F-Droid и GitHub Releases. Все функции разблокированы, без
  проприетарных библиотек биллинга и трекеров.

### Поддержка и донаты

Если приложение вам нравится и помогает в планировании, вы можете
добровольно поддержать автора и развитие проекта:

- [Patreon][patreon] | [Boosty][boosty] | [Ko-fi][kofi]
- [Buy Me a Coffee][bmac] | [Liberapay][liberapay] | [PayPal][paypal]
- Криптовалюта (USDT / TON / BTC) и уровни подписки: подробнее в
  [DONATE.md](DONATE.md).

### Инструкция по сборке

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
[url-play]: https://play.google.com/store/apps/details?id=YOUR_APP_ID
[url-fdroid]: https://f-droid.org/packages/YOUR_APP_ID/
[url-gh]: https://github.com/YOUR_USER/all_year_calendar/releases
[patreon]: https://patreon.com/YOUR_PATREON
[boosty]: https://boosty.to/YOUR_BOOSTY
[kofi]: https://ko-fi.com/YOUR_KOFI
[bmac]: https://buymeacoffee.com/YOUR_BMAC
[liberapay]: https://liberapay.com/YOUR_LIBERAPAY
[paypal]: https://paypal.me/YOUR_PAYPAL
