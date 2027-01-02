# Design rules

Binding for every change to the app. When a change or a wish of the maintainer alters one of
these rules, update this file in the same commit.

## Shapes
Two roundings, no others for controls:

| What | Shape | How |
|---|---|---|
| Every button (filled, tonal, outlined, text, floating, segmented, step −/+) | pill / circle | Material default; floating buttons set `shape = CircleShape` |
| Every field text is typed into, including search, add and "Collection" fields | 8 dp | `CompactTextField`, or `OutlinedTextField` with its default shape |

Chips (8 dp), cards, sheets, dialogs, pictures and badges are not controls of these two kinds and
keep their shape (`ui/theme/Shape.kt`).

## Text fields
- `CompactTextField` (`ui/review/CompactTextField.kt`) for editor, search and add fields.
- Selection fields with a drop-down ("Collection") stay standard `OutlinedTextField`s.
- Outlined, never filled or borderless.
- The name of a field is its floating label inside the frame, not a heading above it.
  Search and add fields show a hint instead.

## Headings
- Section heading: `titleMedium`, normal text colour (as in the recipe view).
- Sub-group inside a section (ingredient subheading, category in a list): `titleSmall`.

## Colours
- The accent colour chosen under Appearance tints the app.
- Confirming a deletion: strong red `ForkDangerFill` (`ForkDangerButton`), whatever the accent.
- Warnings that delete nothing (favourite heart, sync warning): the theme's error colour.

## Controls
- Number steps: round outlined `ForkStepButton` (−/+).
- Time buttons (−15 … +15): outlined buttons.
- Settings subpages: `SettingsSubScreen` with `SettingsRow`.
- Spacing: the tokens in `ui/theme/Spacing.kt`; screen edge 16 dp.

## Numbers
Amounts and servings use the decimal separator of the app language (German "1,5", English "1.5").
Typing accepts both. Stored and exported values are not affected.

## Home screen widget
Same accent, same background and text colours as the app; light, dark or system; adjustable
transparency.
