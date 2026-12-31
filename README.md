<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="160" alt="Logo: a cook writing in a notebook">
</p>

# openCook – ematlabs version

At its core this is **[openCook](https://github.com/oliexdev/openCook)** by olie.xdev, essentially unchanged:
open source, no tracking, no ads. I have extended it with my own ideas and features. It is not an official
release of the original project, so please report problems with this version
[here](https://github.com/ematlabs/openCook/issues), not to the original author.

### ⬇️ [Download the latest release](https://github.com/ematlabs/openCook/releases/latest)

[All releases, including pre-releases](https://github.com/ematlabs/openCook/releases) · [Changelog](CHANGELOG.md) · [Report a bug or suggest a change](https://github.com/ematlabs/openCook/issues)

Install the APK from the release page (Android 11 or newer; Android asks you to allow the installation).
It installs next to the original app. To move your recipes over, create a backup in the original app and
restore it in this one. This version is not on F-Droid or Google Play.

## Why this project

I could not find an app that convinced me 100 %. Then I came across openCook, which already had most of what
I was looking for: open source, no tracking, no ads. So I started to rework it until, step by step, all my
own ideas were in it. And that is how we got here.

> All code changes in this version were written **100% with [Claude](https://claude.ai)**, Anthropic's AI,
> following the wishes and tests of ematlabs. Use at your own risk.

## What this version adds

### Collections and recipes
- Collections as folders: rename, share or delete them, and give each a symbol; own tile size or list view
- Mark several recipes, or whole folders, as cooked or not cooked through the pencil; never cooked recipes carry a "NEW" banner
- Subheadings for ingredients (dough, filling, …) and a category "Dough"
- Oven temperature and mode; the time reads as cooking, baking or grilling time
- Editable servings unit, decimal portions, times typed in hours and minutes
- A recipe's source as free text ("Grandma") or a link

### Import, export, sharing
- Importing from the web or a shared link asks for the collection and fills servings and oven settings where
  the page states them; asks which of the page's tags to take over (can be switched off: then none)
- Two more German sites under Discover: Backen mit Christina and motioncooking
- PDF export and printing with a two-column layout
- Share selected recipes or folders as one ZIP
- Open or share JSON, Markdown and ZIP files with openCook and choose which recipes to import
- Import from another app ("Mein Kochbuch"), on its own page under Backup

### Look and handling
- A new logo; the splash screen also has colours for dark mode
- Light, dark or system theme, and a choice of accent colours that tint the whole app
- An Appearance page; the bottom bar stays visible in the pages under "More"
- Different defaults (for example, no automatic meal planning)

### Sync, updates, feedback
- Phones only sync with each other when their recipe format matches
- "Check for update" on request only; asks before downloading without Wi-Fi, keeps downloading in the
  background, and a short list of changes appears after an update
- Report a bug or suggest a change from the "More" page

The interface is available in English, German, French, Spanish and Arabic.

## Screenshots

<p>
  <img src="docs/screenshots/folders.png" width="250" alt="Collections shown as folders with symbols">
  <img src="docs/screenshots/recipe.png" width="250" alt="Recipe with baking time and oven setting">
  <img src="docs/screenshots/steps.png" width="250" alt="Ingredients and instructions">
</p>
<p>
  <img src="docs/screenshots/folder-cooked.png" width="250" alt="Marking a whole folder as cooked">
  <img src="docs/screenshots/import-collection.png" width="250" alt="Choosing the collection for a web import">
  <img src="docs/screenshots/more.png" width="250" alt="The More page with update check and bug report">
</p>
<p>
  <img src="docs/screenshots/appearance.png" width="250" alt="The Appearance page">
  <img src="docs/screenshots/accent-colours.png" width="250" alt="Choosing an accent colour">
  <img src="docs/screenshots/accent-blue.png" width="250" alt="Folders with a blue accent">
</p>

<sub>Screenshots of this version with made-up sample data; recipe photos are CC0 from Wikimedia Commons.</sub>

## Permissions and files

The app has **no storage permission** and does not need one. To save or open a file it shows Android's own
file picker, and gets access only to what you pick there. Files sent with "Share" or "Open with" are handed
over by the other app for that one occasion.

It may ask for the camera (scanning), notifications, access to devices on your local network (sync) and,
for updates, permission to install apps.

## Licence

GNU GPL v3 or later, like the original (see [`LICENSE`](LICENSE)). Original work © 2026 olie.xdev;
modifications 2026 by ematlabs, listed with dates in [`CHANGELOG.md`](CHANGELOG.md). The source code of
every release is available here under its version tag.

---

# The original openCook

Everything below is the README of the original project. Its download links, F-Droid badge and donation
links belong to the original app and its author.

&nbsp; <img src="docs/original-icon.png" alt="openCook logo" height="60"/> &nbsp;openCook [![CI](https://github.com/oliexdev/openCook/actions/workflows/ci.yml/badge.svg)](https://github.com/oliexdev/openCook/actions/workflows/ci.yml)
=========
Open-source recipe app that turns cookbook photos into recipes, plans your week and shares the shopping list.

<a href="https://f-droid.org/repository/browse/?fdid=com.food.opencook" target="_blank">
  <img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80"/>
</a>

openCook is an open-source Android app (with an optional server you host yourself). Take a
picture of a cookbook page and it becomes a tidy, editable recipe. Plan meals for the week,
build a shared shopping list everyone can tick off, and keep it all in sync at home — no
sign-up, no tracking.

> [!NOTE]
> For the latest development state, install the latest [openCook dev](https://github.com/oliexdev/openCook/releases/tag/dev-build) build from the [GitHub release page](https://github.com/oliexdev/openCook/releases) or build it yourself from source (see **Building & Running** below).
> Please be aware that the development version, may contain bugs, and will not receive automatic updates.

# Summary :clipboard:

A recipe and meal-planning app that:
* works **fully offline** — your recipes, plans and shopping lists are always there, no server needed,
* needs **no account** — no sign-up, no cloud, no tracking,
* turns a **photo of a recipe into a ready-to-edit recipe** for you,
* helps you **plan the week** and shop **once** for it,
* lets the **whole family share** the same recipes, plan and list,
* speaks **English, German and French**,
* is **open source** and free.

# Features :sparkles:

* **Snap a recipe** — photograph a cookbook page and openCook reads it for you: title,
  ingredients, amounts, steps, cooking time and servings. Several recipes on one page are split
  apart automatically, each with its own picture. (Nutrition is only kept when it's actually printed
  — never made up.)
* **Plan your week** — one rolling list of days that keeps filling itself: sensible suggestions
  that avoid repeats, reuse ingredients across days and turn big meals into leftover days. Swap any
  dish for another, and you can always see *why* it was picked.
* **One shared shopping list** — a weekly list the whole household can tick off
  together. It knows what's already in your pantry, and everyday staples (salt, pepper, oil…) stay
  off the list.
* **Find anything** — recipes group into cookbooks and are fully searchable.
* **Look back** — a retrospective of everything you've actually cooked, month by month.
* **Scan to add** — add pantry or shopping items by scanning a barcode (with Open
  Food Facts lookup).
* **Import from the web** — browse recipe sites (Chefkoch, Lecker, …) on the **Discover** board
  right inside the app and save what's on screen with one tap. From any other browser, **Share →
  openCook** does the same, no server needed. On the desktop a small browser extension takes over.
  See [`extension/`](extension/README.md).
* **Stay in sync** — every family member's phone stays up to date, with or without a
  server: with **phone-to-phone sync** (one switch) devices on the same Wi-Fi sync
  **directly with each other**, even while the app is closed; a self-hosted server (if
  you run one) covers everything else. Changes merge automatically, even after
  someone's been offline.

# How it works :gear:

openCook comes in two parts:

* **The app** does the whole job on its own — recipes, meal planning and shopping lists all work
  with **no server at all**. A family household can even be founded entirely on a phone: other
  phones join over the home Wi-Fi, and everyone's lists sync **phone-to-phone** (no pairing —
  the household invite code is the shared secret). The phone-to-phone switch keeps each phone
  reachable for the family even with the app closed, at the cost of a small silent notification.
* **An optional server** you host at home adds what phones can't do alone: reading recipes
  from photos (the AI runs only on *your* machine), browser import, server-side archives — and sync that
  also works while nobody has the app open. You can add it to a serverless household later
  in Settings, keeping the same invite code.

If the server is off or out of reach, the app keeps working: photo scans queue until it's back,
and the family's lists keep syncing directly between phones on the same Wi-Fi.

# Building & Running :hammer:

### Android app

Build it with Gradle. You'll need a JDK 17–21 on `JAVA_HOME` (for example the one bundled with
Android Studio).

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew testDebugUnitTest      # run unit tests
```

### Server (optional)

Needed only for reading recipes from photos and family sync. Requires Python 3.12+ and, by default,
[Ollama](https://ollama.com) running on the same machine with the vision model pulled
(`ollama pull qwen2.5vl:7b`) — the model can also run elsewhere, see
[Self-hosting](docs/wiki/developer/self-hosting.md#vision-model).

```bash
cd server
python -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]"
uvicorn app.main:app --reload    # http://localhost:8000/docs
```

Or run it with Docker (the app finds the server automatically on your home network):

```bash
cd server
docker compose up -d --build
```

> [!IMPORTANT]
> The server is meant for your home network only and is mostly unauthenticated by design.
> **Don't expose it to the internet.**

### Browser extension

A small add-on that sends a recipe from a web page to your server. Load it from
[`extension/`](extension/README.md).

# Documentation :books:

Full guides live in [`docs/wiki/`](docs/wiki/README.md) — a **user** track (how to use the app) and a
**developer** track (architecture, server, sync engine, API reference, self-hosting).

# Privacy :lock:

openCook has no ads, no tracking, and asks for no unnecessary permissions. There's no account and
nothing in the cloud. Any AI runs on **your own** server, the family sync stays on your home
network, and family members join with a simple invite code.

# Donations :heart:

If you would like to support this project's further development, the creator of this project or the continuous maintenance of this project, feel free to donate via [![PayPal Donation](https://img.shields.io/badge/PayPal-00457C?style=for-the-badge&logo=paypal&logoColor=white)](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=H5KSTQA6TKTE4&source=url) or become a [![GitHub Sponsor](https://img.shields.io/badge/sponsor-30363D?style=for-the-badge&logo=GitHub-Sponsors&logoColor=#white)](https://github.com/sponsors/oliexdev). Your donation is highly appreciated. Thank you!

# Contributing :+1:

Found a bug, have an idea, or a question? Please open an issue or comment on an existing one. To
contribute code, fork the repository and send a pull request.

# Screenshots :eyes:

<table>
  <tr>
    <th><img src='fastlane/metadata/android/en-US/images/phoneScreenshots/1_recipes.png' width='200px' alt='Recipes' /></th>
    <th><img src='fastlane/metadata/android/en-US/images/phoneScreenshots/2_recipe_detail.png' width='200px' alt='Recipe detail' /></th>
    <th><img src='fastlane/metadata/android/en-US/images/phoneScreenshots/3_meal_planner.png' width='200px' alt='Meal planner' /></th>
    <th><img src='fastlane/metadata/android/en-US/images/phoneScreenshots/4_shopping_list.png' width='200px' alt='Shopping list' /></th>
  </tr>
</table>

<table>
  <tr>
    <th><img src='fastlane/metadata/android/en-US/images/tenInchScreenshots/1_recipes.png' width='410px' alt='Recipes on a tablet' /></th>
    <th><img src='fastlane/metadata/android/en-US/images/tenInchScreenshots/2_recipe_detail.png' width='410px' alt='Recipe detail on a tablet' /></th>
  </tr>
  <tr>
    <th><img src='fastlane/metadata/android/en-US/images/tenInchScreenshots/3_meal_planner.png' width='410px' alt='Meal planner on a tablet' /></th>
    <th><img src='fastlane/metadata/android/en-US/images/tenInchScreenshots/4_shopping_list.png' width='410px' alt='Shopping list on a tablet' /></th>
  </tr>
</table>

# License :page_facing_up:

openCook is licensed under the GPL v3 (see the `LICENSE` file for the full notice).

    Copyright (C) 2026  olie.xdev <olie.xdeveloper@googlemail.com>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>
