# Offering the changes to the original project

Plan for contributing changes of this fork to [oliexdev/openCook](https://github.com/oliexdev/openCook).
**No pull request has been opened.** State: fork 0.5.3.1, upstream `main` at `e4616fa`.

## How to do it

A pull request is the right place: it goes from a branch of this fork to `main` of the original.
This only works while this repository stays a GitHub fork, so do not use "Leave fork network".

1. Test the app first.
2. Open one issue in the original project that lists the packages below, and ask which are wanted.
3. Open one pull request per wanted package, small ones first.

Every description should say that the code was written with Claude (Anthropic's AI) and what was
tested.

## Ready: branches on top of the original

Each is one commit on upstream `main`, independent of the others.

| Branch | Pull request title | Content |
|---|---|---|
| `pr/step-numbers` | Keep decimal amounts at the start of a step on import | A step "1.5 l water …" was imported as "5 l water …". Regex fix and test. |
| `pr/ingredient-bullet` | Center the ingredient bullet on its text | The text bullet sat above or below the line. It is now drawn and placed from the text baseline. |
| `pr/more-navigation` | Keep the navigation bar on the pages under More | The bar stays, "More" stays highlighted and leads back to the menu. |

## Planned: cut after testing

These share files (recipe editor, detail screen, database, sync, strings), so they build on each
other. They are cut once testing is done, so that fixes do not have to be repeated in several
branches. "Needs" names the packages that must be merged before.

| # | Package | Needs | Main parts |
|---|---|---|---|
| A | Recipe fields: editable servings unit, decimal portions | – | `servingsUnit`, `servingsExact`, `Portions`, `ServingsUnit`, database migration, sync, backup, editor, detail view |
| B | Ingredient subheadings | A | `ingredients.section`, `SubheadingCard`, database migration, sync, backup |
| C | Oven setting and typed times | A | `ovenTemperature`, `ovenMode`, `Oven`, `TimeAndOvenFields`, `CookTimeKind` (baking/grilling time) |
| D | Source as free text or link | – | `SourceLink`, `openCookSource` in exports |
| E | Complete round trip of backup and Markdown; share selected recipes as ZIP | A, B, C, D | `RecipeDtoEncoder`, parser, `MarkdownRecipeData`, `RecipeArchive`, `SelectionShareButton`, `ForkFileProvider` |
| F | PDF export and printing | E | `RecipePdf`, `PdfLinks`, `IngredientColumns`, `PrintPdf` |
| G | Collections as folders, with symbols | E (sharing a folder) | `RecipeFolders`, `RecipeFolderCard`, `FolderActions`, `FolderIcons`, `FolderIconStore` |
| H | Share to / open with openCook, choose recipes | E | `ForkImportActivity`, `ForkIncomingImport`, `RecipeChoice` |
| I | Import from "Mein Kochbuch" (experimental) | A, C, D | `MeinKochbuchImport`, settings section |
| J | Light/dark/system theme | – | `ThemeMode`, appearance rows |
| K | Server setup with back and current choice | – | `ForkConnect`, onboarding |

The database version has to be agreed with the author: the fork uses 9 to 11 (`FORK.md`).
Names starting with `Fork` should be renamed when a package is cut.

## Not offered

Specific to this fork: update check and update channel, Wi-Fi warning for updates, "This fork"
entry, app id and icon colour, release workflow, README, `FORK.md`, changelog, and the changed
defaults (automatic planning off, Material You on, sorting A–Z). The defaults are a matter of
taste and can be asked about in the issue.
