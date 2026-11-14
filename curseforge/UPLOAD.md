# CurseForge Upload Guide — Thinity Alpha 0.1

I cannot publish to CurseForge without access to your CurseForge account or an
author API token. The files below are ready for a manual upload.

## Project settings

| Field | Value |
|---|---|
| Project name | Thinity |
| Slug | thinity |
| Summary | Snake-themed survival mod with bosses, a Snake Realm, and a captured-serpent skill system. |
| Game | Minecraft |
| Game version | 1.21.1 |
| Mod loader | Fabric |
| Environment | Client + Server |
| License | GPL-3.0-only (code), CC BY-SA 4.0 (original art) |
| Source | https://github.com/1291428379-afk/thinity |
| Issues | https://github.com/1291428379-afk/thinity/issues |
| Category | Adventure and RPG / Equipment / World Gen / Mobs |

## Files to upload

| Purpose | File |
|---|---|
| Mod JAR | `thinity-0.1.0-alpha.jar` |
| Project avatar | `icon.png` (or `icon-512.png` if the site asks for a larger image) |
| Description | `DESCRIPTION.md` |
| Changelog | `CHANGELOG.md` |
| Screenshot 1 | `screenshots/serpent-phantom.png` |
| Screenshot 2 | `screenshots/serpent-domain.png` |

## File upload fields

| Field | Value |
|---|---|
| Display name | Thinity Alpha 0.1 |
| Release type | Alpha |
| Minecraft version | 1.21.1 |
| Loader | Fabric |
| Changelog | Paste `CHANGELOG.md` |
| Dependencies | Fabric API (required) |

GeckoLib is bundled as Jar-in-Jar, so do **not** add a separate GeckoLib
dependency unless CurseForge asks for it.

## Before clicking Publish

- [ ] Confirm you own or have permission for every model, texture, sound and structure file.
- [ ] Confirm the GPL-3.0 / CC BY-SA 4.0 license files are in the repository.
- [ ] Upload the built JAR, not the sources JAR.
- [ ] Select **Alpha**, not Release.
- [ ] Paste the Known Issues section from `DESCRIPTION.md`.
- [ ] Add the source and issue links.
- [ ] Check the file downloads and starts on a clean Fabric 1.21.1 instance with Fabric API only.
- [ ] Do not claim five bosses or a finished 3D helmet in the description.

## After publishing

- Watch the issue tracker and comments.
- Ask testers for `latest.log` and exact steps.
- Do not promise dates for the remaining bosses.
- Publish Alpha 0.2 only after the full survival loop and structure boss spawning are verified.
