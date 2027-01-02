# Instructions for AI assistants working on this fork

Read this file, `FORK.md` and the top of `CHANGELOG.md` before changing anything.
The maintainer writes in German and works from a phone: answer in German, do the Git and
GitHub steps yourself.

## Rules

- **Ask first** when something is unclear.
- **Before merging upstream (oliexdev/openCook)**, check whether it now has a feature or fix that
  this fork already implements itself. Never just build in both: show the maintainer both versions
  and let them decide which one is used.
- **Stay a fork.** Never leave GitHub's fork network, and never delete or re-create the repository
  (the signing key and the releases would be at risk). Do not suggest it either.
- **Nothing new on your own.** New categories, fields, menu entries, settings or similar may be
  proposed, but are added only after they were discussed and approved.
- **One look.** New features must fit the app's overall design: same field, button, spacing and
  menu patterns as what is already there.
  The binding rules are in `docs/DESIGN.md`; update it with every change or new wish about the look.
- **Licence and copyright.** Before adding or changing an icon (and any other third-party
  material such as images, fonts or code), make sure and state that it breaks no licence or
  copyright. The app is GPL v3.
- **Test every change** (features, fixes, texts that affect the app) and say what was and was not tested.
- **README:** everything below "The original openCook" (text, logo `docs/original-icon.png`,
  screenshots) is the original project's. Change it only when an update from the original source is
  merged into this fork. The fork's own part above it must stay complete then, and all features
  of the fork must keep working. Exception: the donation links were removed and stay out.
- **Save intermediate work.** Commit and push every finished item to its own working branch, so
  nothing is lost when a session is interrupted. Such a push publishes nothing.
- **Screenshots only when the maintainer explicitly asks for them.** Tests run without them.
- Document every change in `CHANGELOG.md`. Documentation and naming are in English.
- Keep upstream updates easy to merge: new code in new files, new texts in `strings_fork.xml`
  (`values`, `-de`, `-fr`, `-es`, `-ar`). See `FORK.md`.
- New recipe fields start empty and are not shown while empty.
- Recipes of the original app must stay readable. Breaking data of older fork versions is only
  acceptable if the release notes say so.
- Test recipes and backups given by the maintainer are private: neither the files nor recipe
  names go into this repository.

## Compatibility between versions

Recipes move between phones and app versions (sync, shared files, backups, web pages).

- Never rename or reuse a stored or exported field, or change what it means. Only add fields.
- An import ignores fields it does not know.
- A field missing in older data stays empty; do not invent a value.
- Phone-to-phone sync needs the same `RECIPE_FORMAT` (`data/peer/RecipeFormat.kt`). Set it to the
  new app version whenever the recipe structure changes, and say so in the release notes.
- Importing shared files has no version check; it is at the user's own risk.

## Build and release

- There is no local Android SDK. Workflow `CI` builds, runs the tests and publishes on every
  push to `main`; wait for it and check the result.
- A push creates the pre-release `<release>-dev(<n>)`; `n` starts at 1 after each release.
- A normal release only when the maintainer asks (`[release]` in the commit message).
- Text-only commits carry `[skip ci]`.
- **After every pre-release and release:** give the maintainer a list of what to check by hand on
  the phone.
- **After a normal release only:** read the issues of the original (oliexdev/openCook) and of this
  fork, record the reported bugs (bugs only, no feature requests) in `docs/BUGS.md` and list them
  in the answer. Say which issues could not be read.
- Releases cannot be edited or deleted. The signing key is the secret `DEBUG_KEYSTORE_BASE64`.
- `whats_new_text` (every `strings_fork.xml`) lists the changes since the last stable release,
  split by pre-release: a heading line `dev(<n>)` followed by lines starting with `•`, newest
  first. Every pre-release adds its block; a normal release keeps all blocks. The first
  pre-release after a normal release starts the list anew and sets `whats_new_since`
  (`values/strings_fork.xml`) to that release.
- The APK is about 98 MB: give the download link.
- To try something without publishing, use a temporary branch with its own workflow that
  builds and tests (with emulator screenshots only when asked for); keep that workflow out of `main`.
