# CurseForge einrichten (einmalig)

## Projekt anlegen
https://authors.curseforge.com/ → Create a project → Minecraft → Mods

| Feld | Wert |
|---|---|
| Name | Create Bugfixes |
| Summary | Fixes known bugs in Create 6.0.10 for Minecraft 1.21.1 (NeoForge). Made with AI assistance. |
| Beschreibung | Inhalt von `docs/CURSEFORGE.md` |
| Hauptkategorie | Miscellaneous (Neben: Technology, Utility & QoL) |
| Lizenz | MIT |
| Source-Link | https://github.com/Blaublue1303/Create_Bugfixes |
| Issues-Link | https://github.com/Blaublue1303/Create_Bugfixes/issues |
| Abhängigkeit | Create (Required) |

CurseForge prüft neue Projekte manuell, das dauert meist ein bis zwei Tage.

## Automatischen Upload einschalten
1. Projekt-ID von der CurseForge-Projektseite (rechte Spalte, „Project ID“) kopieren.
2. API-Token erstellen: https://legacy.curseforge.com/account/api-tokens
3. Im GitHub-Repo unter Settings → Secrets and variables → Actions:
   - Secret `CURSEFORGE_TOKEN` = API-Token
   - Variable `CURSEFORGE_PROJECT_ID` = Projekt-ID

## Release veröffentlichen
`mod_version` in `gradle.properties` erhöhen, `CHANGELOG.md` ergänzen, dann einen Tag pushen:

```bash
git tag v0.1.0 && git push origin v0.1.0
```

Der Workflow `release.yml` baut das Jar, legt ein GitHub-Release an und lädt es auf CurseForge hoch.
Ohne Secret wird nur das GitHub-Release erstellt.
