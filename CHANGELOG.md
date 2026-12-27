# Changelog

This is a modified version of [openCook](https://github.com/oliexdev/openCook) by olie.xdev,
maintained at [emat99x/openCook](https://github.com/emat99x/openCook). Like the original it is
licensed under the GNU GPL v3 (see `LICENSE`). Changes made in this fork are listed below.

## 2026-12-27

### Added
- The word behind the servings number can be edited in the recipe editor (e.g. "pieces"
  instead of "servings"). It is shown in the editor summary, the recipe view, shared text and
  the Markdown export. The number itself scales as before.
- New optional field `servingsUnit`, included in sync, backup and import.
- Unit tests in `ServingsUnitTest`.
- Experimental, off by default (More → Experimental features): collections as folders. The
  recipe tab then shows one folder per cookbook/collection, plus one for recipes without any.
  The view button applies to folders too, search and filters narrow the folders, and the
  cookbook filter is hidden. The meal-plan recipe picker is unchanged.
- CI signs every build with a fixed key (repository secret `DEBUG_KEYSTORE_BASE64`), so new
  builds install as updates. The build fails if the secret is missing.
- CI keeps earlier builds: each run publishes its own `dev-build-<run>` prerelease.

### Changed
- Database schema version 8 → 9 (adds the column `recipes.servingsUnit`).

### Known limitations
- Meal plan and shopping list still treat the servings number as people, whatever the word.
