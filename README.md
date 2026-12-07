# jmix-aiskillsi

A [Jmix](https://www.jmix.io) 3 add-on that tells the users of an application how to give their
AI coding agents the Jmix skills: it shows the install commands of the
[Jmix agent toolkit](https://github.com/jmix-framework/jmix-agent-toolkit) — skills for entities,
views, security, data access and tests, project guidelines (`AGENTS.md` / `CLAUDE.md`) and MCP
server registration for Claude Code, Codex, OpenCode, Junie and Cline.

For each Jmix version (toolkit branch `v3`, `v2`) the user gets a bash one-liner (Linux, macOS)
and a PowerShell one-liner (Windows, works from cmd too), each with a copy button that also works
on plain-http intranet sites. The installers come from GitHub, or from your own mirror when the
users have no internet access.

It contributes:

- **`AgentSkillsDialog`** — a Spring bean; `agentSkillsDialog.open()` shows the instructions as a
  dialog, e.g. from a user menu or a "Learn more" menu.
- **The view *Skills for AI agents*** (`aiskillsi_AgentSkillsView`, route
  `/aiskillsi/agent-skills`) with a menu item.
- **`AgentSkillsPanel`** — the content itself, a Vaadin component to embed in your own layouts.
- **`AgentSkillsInstallers`** — the URLs and commands, for use in your own UI or emails.
- **The role `aiskillsi-user`** (*AI skills: agent toolkit page*) opening the view and its menu
  item, with an empty row-level companion of the same code so identity providers can send it in
  role claims. The dialog needs no role.
- English and Russian messages.

## Installation

Requirements: Jmix 3.1 (Spring Boot 4, Java 21).

Add the repository and the starter to `build.gradle`:

```groovy
repositories {
    // ...
    maven {
        url = 'https://jmix-framework.github.io/jmix-aiskillsi/maven'
        content { includeGroup 'io.jmix.aiskillsi' }
    }
}

dependencies {
    // ...
    implementation 'io.jmix.aiskillsi:jmix-aiskillsi-starter:0.1.0'
}
```

The add-on has no tables, so there is no Liquibase changelog to include.

Grant `aiskillsi-user` to the users who should see the page (or compose it into your default
role), or open the dialog from your own UI:

```java
@Autowired
private AgentSkillsDialog agentSkillsDialog;

@Subscribe("agentSkillsButton")
public void onAgentSkillsButtonClick(final ClickEvent<JmixButton> event) {
    agentSkillsDialog.open();
}
```

If your application sets `jmix.ui.composite-menu=false`, add the item to your `menu.xml` yourself:
`<item view="aiskillsi_AgentSkillsView" title="msg://io.jmix.aiskillsi.view/agentSkillsView.title"/>`.

## Configuration

| Property | Default | Meaning |
|---|---|---|
| `jmix.aiskillsi.installers-url` | empty | Your mirror of the installers, serving `<url>/<version>/install.sh` and `install.ps1` with the toolkit archives next to them. Empty, or not an `http(s)://` address: GitHub. With a mirror the dialog says no internet is needed and hides the GitHub documentation link. |
| `jmix.aiskillsi.toolkit-raw-url` | `https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/` | Raw-file base of the toolkit repository (a fork, for example). |
| `jmix.aiskillsi.toolkit-tree-url` | `https://github.com/jmix-framework/jmix-agent-toolkit/tree/` | Browsable base of the toolkit repository, for the documentation link. |
| `jmix.aiskillsi.versions` | `v3,v2` | Toolkit branches offered, newest first; the branch name is the Jmix major version. |

An offline mirror is a static web server (nginx, for example) serving the toolkit's
`install.sh`, `install.ps1` and archives per branch; the
[toolkit's README](https://github.com/jmix-framework/jmix-agent-toolkit) describes the layout
its installers expect.

## Styling

The add-on imports `aiskillsi/aiskillsi.css` (classes `aiskillsi-panel`, `aiskillsi-command`,
`aiskillsi-command-text`, `aiskillsi-dialog`). It uses the Aura/Lumo `--vaadin-*` custom
properties with fallbacks; override the classes in your theme to restyle.

## Building and publishing

```bash
./gradlew build                                  # compile and test
./gradlew publishToMavenLocal                    # use a local build in your project (mavenLocal())
./gradlew publishAllPublicationsToPagesRepository  # build/pages-repo, copied to maven/ on gh-pages
```

Bump the version for every release: Gradle caches a published version and never fetches it again.

## License

Apache License 2.0, see [LICENSE](LICENSE).
