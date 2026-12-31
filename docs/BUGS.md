# Reported bugs

Bugs only, no feature requests. Updated after every normal release.

Last check: 2026-12-31, after 0.5.4. The original's issue list could only be read in part (stored
copy of 2026-10-26, search results).

## This fork (ematlabs/openCook)

No issues reported.

## Found in testing, not reported

- Recipe editor: the message after pasting a list ("Undo") was partly hidden behind the system
  navigation bar. Fixed in 0.5.4.

## Original (oliexdev/openCook)

The issue pages could only partly be read. "Fixed" comes from the original's commit history.

| Issue | Bug | State in this fork |
| --- | --- | --- |
| [68](https://github.com/oliexdev/openCook/issues/68) | Same ingredient in different units dropped from the shopping list | Fixed (original's e4616fa is included) |
| [59](https://github.com/oliexdev/openCook/issues/59) | JSON import merges ingredients | Fixed (ef81307 is included) |
| [56](https://github.com/oliexdev/openCook/issues/56) | Pantry items cannot be put back on the shopping list | Fixed (af26896 is included) |
| [62](https://github.com/oliexdev/openCook/issues/62) | Ingredients aggregated incorrectly | Closed by the author as intended, see "Maybe later" |
| [44](https://github.com/oliexdev/openCook/issues/44) | Filter view could not be scrolled | Fixed (e4a847b is included) |
| [20](https://github.com/oliexdev/openCook/issues/20) | "Recipe imported" message did not disappear | Fixed (93a9c04 is included) |
| [36](https://github.com/oliexdev/openCook/issues/36) | Image shows an icon that does not exist | Text not readable; state unknown |
| [22](https://github.com/oliexdev/openCook/issues/22) | Sync paused when using a public URL | Text not readable; state unknown |
| [39](https://github.com/oliexdev/openCook/issues/39) | Device sync issue | Fixed since the original's 0.4 (as told by the maintainer), included |
| [9](https://github.com/oliexdev/openCook/issues/9) | Shopping list issue | Text not readable; not among the open issues on 2026-10-26 |

## Maybe later

- [62](https://github.com/oliexdev/openCook/issues/62): recipes read from a photo merge ingredients
  with the same name and unit, even if they are different things (peeled and ground almonds).
  Files, backups and browser imports are kept as written; the review page lets you split them.
