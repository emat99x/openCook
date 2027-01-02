# This fork

Modified version of [openCook](https://github.com/oliexdev/openCook) (GPL v3). See `CHANGELOG.md`.

## Taking over upstream updates

    git remote add upstream https://github.com/oliexdev/openCook.git
    git fetch upstream
    git merge upstream/main

Merge, do not rebase. To keep conflicts small, put new code into new files and new strings
into `strings_fork.xml`; touch upstream files only where a call or a field has to be added.

### Check these by hand

- **Database version.** The fork is at Room version 13 (8→9 `servingsUnit`, 9→10
  `ingredients.section`, 10→11 `servingsExact`, `ovenTemperature`, `ovenMode`, 11→12 `ingredients.linkedRecipeId`,
  12→13 `ingredients.quantityMax`). If upstream adds
  its own version 9 or later, keep the fork's steps as they are (installed apps have them) and
  renumber the upstream migration to 14 or later. This applies even if Git reports no conflict.
- **Ingredient headings.** The original's colon lines ("Dough:", commit da15a33) are only read
  (`ForkHeadings.kt`); the fork keeps its own `ingredients.section`. Do not take over the
  original's way of storing them.
- **Sync and backup fields** `servingsUnit`, `section`, `servingsExact`, the oven fields, `linkedRecipeId` and `quantityMax`, if upstream changes the formats.
- **Removed on purpose:** the dev launcher icon in `app/src/debug/res`, the recipe language
  row in the household settings (now under Appearance).
- **What's new.** Update `whats_new_text` in every `strings_fork.xml` with each build (rule in `CLAUDE.md`).
- **Version.** Raise `baseVersionName` for every normal release; pre-releases then count from 1 again.
- **Updater.** `ForkUpdate.kt` reads the releases of `ematlabs/openCook`; tags must stay
  `<release>` or `<release>-dev(<n>)`, and pre-releases must stay marked as such.
- **Source field.** `recipes.sourceUrl` holds free text or a web address (`openCookSource` in
  exports for text).
- **Donation links.** Removed on the maintainer's wish (`.github/FUNDING.yml`, the "Support" row under
  About, the README section). Do not bring them back with an update.
- **Base version.** After merging upstream, update `UPSTREAM_BASE` in `AboutScreen.kt`.
- **Application id** `com.food.opencook.emat99x`, so the fork installs next to the original.
