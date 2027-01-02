# Changelog

This is a modified version of [openCook](https://github.com/oliexdev/openCook) by olie.xdev,
maintained at [ematlabs/openCook](https://github.com/ematlabs/openCook). Like the original it is
licensed under the GNU GPL v3 (see `LICENSE`). Changes made in this fork are listed below.

## 0.5.4-dev(5) – 2027-01-02

### Added
- Shopping list widget for the home screen: sorted by aisle like in the app, items can be ticked
  off; long press for transparency and light, dark or system.
- More > Debug: view, copy or share the log, including the last crash.
- Update log under About, as a timeline of all versions; the list after an update looks the same.
- About names the version of openCook this fork is based on.

### Changed
- All buttons are pill-shaped and all text fields have the same slight rounding, also the search
  and add fields. "Notes" and "Tags" are named inside their field, headings look alike everywhere.
  The rules are written down in `docs/DESIGN.md`.
- Amounts use the same decimal separator as the servings: the one of the app language.
- German: "Garzeit" instead of "Kochzeit".

### Removed
- The donation links (About, README, GitHub's sponsor button).

## 0.5.4-dev(4) – 2027-01-02

**The recipe structure changed** (recipe format 0.5.4-dev(4), database version 13): phones only
sync when both run this build or a newer one with the same format.

### Added
- Amounts can be a range such as "4-6": typed in the editor, imported, scaled on both ends,
  shared, printed and summed on the shopping list.
- More > Experimental features > "Check ingredients": finds amounts and units written into the
  wrong field and corrects the ones you select.
- A recipe can be copied: select it in the list, tap the pencil, "Copy recipe".
- Files from a newer app version show a warning before import or restore. Single recipe files
  (JSON, Markdown) now name the version that wrote them.

### Changed
- Recipe view: "Ingredients for [number] [unit]" in one line.
- The confirm button of every delete dialog is a strong red; deleting a step asks first.
- The link symbol moved into the ingredient's name field. It links an existing line, which keeps
  its amount and unit; a second tap removes only the link. A linked line counts in the linked
  recipe's unit if it names that unit, as whole recipes if it has no unit, and otherwise (for
  example "200 g") as that recipe once.

### Fixed
- Importing a recipe file no longer loses the links to other recipes.

## 0.5.4-dev(3) – 2027-01-02

### Changed
- What you enter when creating a household (name, invite code, number of persons) and "Leave
  household" are now on More > Sync only, no longer under More > General.
- Leaving a household (with a home server or phone to phone) keeps the recipes and their
  photos on the phone. A household joined later receives them. Shopping list, pantry, meal
  plan and learned corrections are still removed.

## 0.5.4-dev(2) – 2027-01-02

**The recipe structure changed** (recipe format 0.5.4): phones only sync when both run this build
or a newer one with the same format.

### Added
- A recipe can be an ingredient of another one (link button in the editor, with search). In the
  recipe view it is a link that opens it with the needed portions. The shopping list takes its
  ingredients instead of the recipe itself, and print and PDF append it, through any number of
  levels. Sharing or exporting a single recipe as file does not include the linked recipes yet.

### Changed
- Dialog confirm buttons look like "Next" in the editor; the other buttons stay text buttons.
- Larger folder symbols in tile views (tile size unchanged).

### Fixed
- The update message showed the download size cut off instead of rounded.

## 0.5.4-dev(1) – 2027-01-01

### Changed
- The message after an update is titled "Changes since the last stable release" and lists the
  changes per pre-release.
- Dialog buttons are text buttons everywhere; only "OK" in "Planned meals" is filled.
- Planned meals: ticks use the accent colour, also for the locked last meal.
- Recipe editor: all section headings look like "Tags".
- All −/+ buttons (editor, recipe view, persons) are round and outlined.
- Framed text fields are as compact as the editor's. Selection fields (collection) are unchanged.
- "Leave household" and swipe-to-delete are a strong red.
- "Material You" has its own symbol (Material icon "Wallpaper", Apache 2.0).

## 0.5.4 – 2026-12-31

Everything from 0.5.3.1-dev(1) to dev(12), listed below, plus the following. The recipe format is
unchanged since 0.5.3.1-dev(3).

### Added
- Importing a recipe from a web page asks which of the page's tags to take over; none is selected
  to begin with. The question can be switched off under More > General, then no tags are imported.
  Imports sent by the browser extension have no dialog and never take tags.

### Changed
- Backup: the "Mein Kochbuch" import moved to its own page, "Import from other apps", and is no
  longer marked experimental.
- Recipe editor: the servings unit field has a floating label like the source field.
- Recipe editor: an empty preparation time shows only the "Not specified" button, no extra line
  above it (as the temperature does).

### Fixed
- Recipe editor: the message after pasting a list ("Undo") was partly hidden behind the system
  navigation bar; it now appears above the Back and Next buttons instead of covering them.

## 0.5.3.1-dev(12) – 2026-12-31

### Changed
- Recipe view: the portions field and its buttons are as compact as the editor's fields.
- Recipe editor: more space between a step's number and its delete button.

### Fixed
- Recipe editor: pasting a list that starts with a heading line ("Dough:") could leave the new
  subheading empty.

## 0.5.3.1-dev(11) – 2026-12-31

### Added
- Ingredient headings written the original's way (a line without amount ending in a colon, e.g.
  "For the dough:") are read as subheadings when a recipe is imported or a list is pasted into the
  editor. The fork's own subheadings are stored and exported as before. Recipes already in the
  app are not changed.

## 0.5.3.1-dev(10) – 2026-12-31

### Changed
- Recipe editor: more compact text fields with rounder corners; the text size is unchanged and the
  collection field (which is also a selection) stays as it was.
- Recipe editor: ingredient and step cards take less room; number and delete button of a step sit
  together on the left.
- Recipe editor: tags moved to the first page, below the categories.
- Recipe editor: page 4 is now called "Preparation details".
- Recipe editor: the empty source field shows the example right away instead of its name again.

## 0.5.3.1-dev(9) – 2026-12-30

### Added
- Folder symbols for snacks and dips (own drawings).

### Changed
- More > General: the choice between this phone only, a server and phone-to-phone sync has its own
  "Sync" page.
- README: the screenshots of this version all use the blue accent colour.

## 0.5.3.1-dev(8) – 2026-12-30

### Added
- Folder symbols for side dishes (fries), sauces and dough (own drawings).

### Changed
- The confirm buttons for deleting recipes and folders use the accent colour instead of red.

## 0.5.3.1-dev(7) – 2026-12-30

### Changed
- The fork's GitHub account is now `ematlabs` (formerly `emat99x`): links, update check, issues,
  README and APK file name. The application id stays `com.food.opencook.emat99x`.
- "Connect to a server" moved from More into More > General.

## 0.5.3.1-dev(6) – 2026-12-30

### Added
- Recipe category "Dough" (editor, filter, editing several recipes, web and file import, server).

### Changed
- Folders and recipes each keep their own tile size / list view.
- All colours follow the accent colour: the former green and gold, and the swipe colour of "keep".
  Red stays for deleting and errors.
- Phones sync with each other only if both know the new category (recipe format 0.5.3.1).

### Fixed
- The pre-release switch was reset when an update download started, so no newer pre-release was found.
- The update download could stop for good. The app now downloads itself, shows a notification, and
  continues where it stopped after an interruption.
- README: the original project's part shows the original logo again.

## 0.5.3.1-dev(5) – 2026-12-30

### Changed
- The accent colour also tints backgrounds, cards, borders and switches; the lightness stays.
- The accent colour row is always shown, greyed out while Material You is on.
- Selected recipes: "Cooked" / "Not cooked" moved from the top bar into the pencil.

## 0.5.3.1-dev(4) – 2026-12-30

### Added
- Appearance: choose an accent colour (hidden while Material You is on).
- Marked folders can be set to cooked or not cooked through the pencil.

### Changed
- The splash screen has its own colours in dark mode (it follows the system's setting).
- "Check for update" shows when it last checked instead of the installed version.
- README rewritten with logo, background, feature list and new screenshots.

## 0.5.3.1-dev(3) – 2026-12-30

### Added
- Importing a recipe from the web or a shared link asks for the collection.
- Web imports fill oven temperature and mode from the steps when stated clearly.
- More → Report a bug or suggest a change.

### Changed
- New app icon, made by the maintainer with ChatGPT from their own description.
- Phone-to-phone sync only between apps with the same recipe format. Both phones need this version.
- About: the source code link leads to this repository; the original openCook stays credited.

### Fixed
- Servings given as a list (e.g. motioncooking) are imported; broken times are left empty.
- The update download continues while the app is in the background or the screen is locked.

## 0.5.3.1-dev(2) – 2026-12-29

### Added
- Discover (German): tiles for Backen mit Christina and motioncooking. Importing from these two
  sites has not yet been tested with real recipes.

## 0.5.3.1-dev(1) – 2026-12-29

### Added
- Mark several selected recipes as cooked or not cooked. The meal plan and pantry stay as they are.
- After an update, a short list of the changes; can be switched off under More → General.
- Folder symbol "Bitten cookie".

### Changed
- Recipes never cooked carry a "NEW" banner, also on the cards; the "Cooked" banner is gone.
- More → Household is now More → General.

### Documentation
- `CLAUDE.md`: working rules for AI assistants.

## 0.5.3.1 – 2026-12-29

### Added
- Check for update: without Wi-Fi, the download first asks for confirmation.
- README describes this version, with its own screenshots.
- `docs/upstream-pull-requests.md`: how the changes can be offered to the original project.
- Tests that read export files written by the original app's code.

### Changed
- Internal names that no longer fitted: the collection folders setting is no longer called
  "experimental" (the choice already made is kept), and the folder dialog is now "edit folder".
  Recipe data, backups and sync are unchanged.

### Fixed
- Android 11 and 12: sharing a file to openCook crashed the app.
- Texts: the time summary before saving is translated, household size reads correctly for one
  person, and a few Spanish, Arabic and German wordings.

## 0.5.3 – 2026-12-29

Normal release with everything from 0.5.2-dev(1) to 0.5.2-dev(5) below.

## 0.5.2-dev(5) – 2026-12-29

### Added
- Folder symbol "Grill".
- "No collection" can be marked like a folder: share, delete, choose a symbol.
- "Mein Kochbuch" import: "Quelle: …" in the steps becomes the recipe's source.

### Changed
- The cooking time is called baking time when the oven is set, grilling time with the grill
  (recipe view, editor, PDF, print, Markdown).
- The pages under "More" keep the navigation bar; its "More" tab leads back to the menu.
  (The server/device setup wizard stays full screen.)

### Fixed
- The ingredient bullets sit in the middle of their text.
- A step starting with a decimal number ("1.5 l") no longer loses the digits before the point.

## 0.5.2-dev(4) – 2026-12-28

### Added
- Share or open JSON, Markdown and ZIP files with openCook to import their recipes. Opening a
  file asks first.
- A file with several recipes shows a list to choose which to import, or all.
- More → Check for update: looks for a newer version on GitHub, downloads and installs it. Only
  on a tap, and never an older version.
- More → Experimental features: update to pre-releases (off by default: stable releases only).

### Changed
- Collection folders: the symbol is now chosen in the dialog that the pencil opens.
- "Connect to a server" is a page with a back arrow that shows the current choice. The setup
  steps opened from there have a way back too.
- The experimental "Mein Kochbuch" import moved to Backup & restore.

## 0.5.2-dev(3) – 2026-12-28

### Added
- Collection folders: mark one or several (long press, then tap) to share all their recipes as
  one ZIP, or to delete the folders with every recipe in them (with a confirmation).
- Collection folders: with one folder marked, choose a symbol for it (bread, croissant, cake,
  pot, pan, pasta, waffle, ice cream, oven and more). Symbols are kept per device and are part
  of a full backup.

### Changed
- PDF and printing: the photo is at most 7 cm wide and 10 cm high, in its own proportions.
- PDF and printing: ingredients with subheadings are set in two columns.
- Inside a folder, recipe cards no longer repeat the collection name.

### Fixed
- PDF and printing: the number of portions appears only once, at the ingredients.
- "Persons" and "portions" were mixed: a recipe's yield is now worded as portions everywhere.

## 0.5.2-dev(2) – 2026-12-28

### Fixed
- "Mein Kochbuch" import: a recipe that is in several folders there now gets no collection
  (the folder names stay as tags). The outdated single-folder field of that app is no longer
  preferred, which had put some recipes into the wrong collection.

## 0.5.2-dev(1) – 2026-12-28

### Added
- More → Experimental features: import a backup (.bckp) or a single recipe (.rcp) of the app
  "Mein Kochbuch". Its total time becomes the cooking time.

## 0.5.2 – 2026-12-28

### Changed
- "Link to recipe" is now "Source": free text such as "Grandma", or a web address, which is
  shown as a link (also clickable in the PDF).
- Pre-release numbers start at 1 again after every normal release.

## 0.5.1-dev(14) – 2026-12-28

### Added
- PDF export of a recipe: ingredients and details on the left, the photo on the right, steps
  below. It uses the portions chosen on screen.
- Print button in the recipe view (same layout).
- "Not specified" choice for the oven temperature.

### Changed
- The typed fields for time and temperature now come before the preset choices.

## 0.5.1-dev(13) – 2026-12-28

### Fixed
- Ingredient subheadings were lost when restoring a backup or importing a recipe file.
- A recipe with neither ingredients nor steps was silently dropped on restore.
- A deleted and then restored recipe could be removed again by the next sync.
- The restore result now also reports skipped recipes; importing a file without a recipe says so
  instead of "0 imported".

### Added
- Exported Markdown files can be imported again (the recipe data is stored invisibly in the file).
  Files exported by earlier builds do not contain it.
- Share button for selected recipes: a ZIP in the backup format with just those recipes.
- CI runs the unit tests before publishing.

## 0.5.1-dev(11) – 2026-12-27

**New package name: this build installs as a separate, empty app.** To move your data, make a
backup in the old app (More → Backup) and restore it in the new one.

### Added
- Hour and minute fields for preparation and cooking time.
- Oven setting: temperature (150/180/200 °C or typed) and mode (fan, top/bottom, top, bottom,
  grill). Unset by default and then not shown.
- Portions can be typed, in the recipe view and the editor, including decimals.

### Changed
- Application id `com.food.opencook.emat99x` (was `.dev`).
- Database schema version 11 (`recipes.servingsExact`, `ovenTemperature`, `ovenMode`). Recipes
  without these values read as not set.

## 0.5.1-dev(10) – 2026-12-27

### Added
- Theme setting under Appearance: follow system (default), light or dark.
- `FORK.md` with notes on taking over upstream updates.

### Changed
- "Collections as folders" and the recipe language moved to Appearance; the experimental
  features menu is gone.
- "Add subheading" looks like "Add ingredient".
- Launcher icon and splash background are petrol (#356D6A) to tell the fork apart.
- The app is called "openCook"; the DEV badge on the icon and the "DEV BUILD" strip are gone.
- Fork code and strings moved into separate files to ease upstream merges.

## 0.5.1 – 2026-12-27

Normal release with all changes listed below.

## 0.5-dev(8) – 2026-12-27

### Added
- About openCook: a row naming this fork and linking to it; the original credits stay.
- Collection folders can be marked with a long press and renamed, which renames the collection
  of all recipes in it. Renaming to an existing name merges both after a notice.
- Ingredient cards in the editor have the same grip icon as subheadings.

### Changed
- Pre-releases are versioned `<release>-dev(<CI run number>)`, shown alike in the app, the
  Android app info and the GitHub release. The version code is the CI run number.
- APK files are named `openCook-emat99x-<version>.apk` (parentheses written as a hyphen).
- A commit message containing `[release]` makes CI publish a normal release.

## Earlier changes – 2026-12-27

### Added
- Subheadings in the ingredient list (e.g. "Dough", "Topping"): "Add subheading" in the recipe
  editor, drag ingredients or subheadings to move lines between sections. Shown in the recipe
  view, shared text and Markdown export, and included in sync and backup.
- A button in the recipe search field clears the typed text.
- Tapping the Recipes tab returns to the start: no search, no filters, no open folder.
- The word behind the servings number can be edited in the recipe editor (e.g. "pieces"
  instead of "servings"). It is shown in the editor summary, the recipe view, shared text and
  the Markdown export. The number itself scales as before.
- New optional field `servingsUnit`, included in sync, backup and import.
- Unit tests in `ServingsUnitTest`.
- Experimental, off by default (More → Experimental features): collections as folders. The
  recipe tab then shows one folder per cookbook/collection, plus one for recipes without any.
  The view button applies to folders too, filters narrow the folders, and the
  cookbook filter is hidden. The meal-plan recipe picker is unchanged.
- CI signs every build with a fixed key (repository secret `DEBUG_KEYSTORE_BASE64`), so new
  builds install as updates. The build fails if the secret is missing.
- CI keeps earlier builds: each run publishes its own `dev-build-<run>` prerelease.

### Changed
- Collection folders: searching on the folder level now lists the matching recipes from all
  folders instead of narrowing the folders. Inside a folder the search stays in that folder.
  Filters without a search text still narrow the folders and apply inside them.
- New defaults, used where no choice has been stored: automatic meal planning is off,
  Material You colors are on, recipes are sorted A-Z instead of newest first.
- Database schema version 8 → 10 (adds the columns `recipes.servingsUnit` and
  `ingredients.section`).

### Known limitations
- Meal plan and shopping list still treat the servings number as people, whatever the word.
