# jmix-aiskillsi

A [Jmix](https://www.jmix.io) 3 add-on that tells the users of an application how to give their
AI coding agents the Jmix skills: it shows the install commands of the
[Jmix agent toolkit](https://github.com/jmix-framework/jmix-agent-toolkit) — skills for entities,
views, security, data access and tests, project guidelines (`AGENTS.md` / `CLAUDE.md`) and MCP
server registration for Claude Code, Codex, OpenCode, Junie and Cline.

For each Jmix version (toolkit branch `v3`, `v2`) the user gets a bash one-liner (Linux, macOS)
and a PowerShell one-liner (Windows, works from cmd too), each with a copy button that also works
on plain-http intranet sites.

**The application serves the toolkit itself** (by default): the add-on carries a copy of the
toolkit and serves the installers and archives at `<application>/aiskillsi/toolkit/`, so the
commands it shows download from your application, not from GitHub. Developers need access to the
application only — an intranet installation works without internet. You can also point the
commands at GitHub, or at a mirror of your own.

![The "Skills for AI agents" dialog: the bash and PowerShell commands download from the application, which also shows the served toolkit commit and its archives](docs/images/agent-skills-dialog.png)

It contributes:

- **`AgentSkillsDialog`** — a Spring bean; `agentSkillsDialog.open()` shows the instructions as a
  dialog, e.g. from a user menu or a "Learn more" menu.
- **The view *Skills for AI agents*** (`aiskillsi_AgentSkillsView`, route
  `/aiskillsi/agent-skills`) with a menu item.
- **`AgentSkillsPanel`** — the content itself, a Vaadin component to embed in your own layouts.
- **`AgentSkillsInstallers`** — the URLs and commands, for use in your own UI or emails.
- **The toolkit endpoint** `/aiskillsi/toolkit/<version>/install.sh|install.ps1|jmix-agent-toolkit-<version>.tar.gz|zip`,
  open without a login (the commands run in a terminal); `/aiskillsi/toolkit/` lists what is served.
- **The role `aiskillsi-user`** (*AI skills: agent toolkit page*) opening the view and its menu
  item, with an empty row-level companion of the same code so identity providers can send it in
  role claims. The dialog needs no role.
- Messages in English and in every locale of [jmix-translations](https://github.com/jmix-framework/jmix-translations):
  Arabic, Central Kurdish, Chinese (simplified and traditional), Czech, Danish, Dutch, French, German, Greek,
  Italian, Portuguese (Brazil), Romanian, Russian, Spanish and Turkish. Your application shows them for the locales
  it lists in `jmix.core.available-locales`.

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
    implementation 'io.jmix.aiskillsi:jmix-aiskillsi-starter:0.3.0'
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
| `jmix.aiskillsi.source` | `APP` | `APP`: the application serves the toolkit and the commands download from it. `GITHUB`: the commands download from GitHub and nothing is served. |
| `jmix.aiskillsi.public-url` | empty | The application's address as developers reach it, e.g. `https://jmix.corp.local`. Empty: taken from the browser's request. Set it when the application runs behind a reverse proxy that does not pass `X-Forwarded-*` headers (or set `server.forward-headers-strategy`). |
| `jmix.aiskillsi.local-mcp-only` | `false` | The served installers offer only the MCP servers that run on the developer's machine (IntelliJ IDEA, Playwright), not Context7 and the Jmix documentation MCP, which are internet services. For networks without internet access. |
| `jmix.aiskillsi.toolkit-dir` | empty | A directory with a newer or customized toolkit, in the layout `tools/update-toolkit.sh` writes (below). Versions found there replace the bundled ones; restart the application after changing it. |
| `jmix.aiskillsi.installers-url` | empty | Your own mirror of the installers, serving `<url>/<version>/install.sh` and `install.ps1` with the toolkit archives next to them. When set, it overrides `source`. Empty, or not an `http(s)://` address: not used. |
| `jmix.aiskillsi.toolkit-raw-url` | `https://raw.githubusercontent.com/jmix-framework/jmix-agent-toolkit/` | Raw-file base of the toolkit repository (a fork, for example). |
| `jmix.aiskillsi.toolkit-tree-url` | `https://github.com/jmix-framework/jmix-agent-toolkit/tree/` | Browsable base of the toolkit repository, for the documentation link. |
| `jmix.aiskillsi.versions` | `v3,v2` | Toolkit branches offered, newest first; the branch name is the Jmix major version. |

### How the application serves the toolkit

The add-on jar contains, per toolkit branch, the archive as GitHub serves it (`.tar.gz` for bash,
`.zip` for PowerShell) and the branch's two installers, unchanged. When serving an installer, the
add-on replaces its one download line (`https://codeload.github.com/...`) with the application's
address, so the installer fetches the archive from `<application>/aiskillsi/toolkit/<version>/`.
Everything else in the installer — the wizard, the agents it sets up, its options — is the
toolkit's own. A version whose installer no longer has that download line is not served (and
logged as an error), rather than silently sending developers to GitHub.

The page shows which toolkit commit is served and links the archives for a manual installation.

The toolkit endpoint is public on purpose — the toolkit itself is public on GitHub — and is the
only part of the application reachable without a login; it has its own Spring Security chain
matching `/aiskillsi/toolkit/**` only.

### Updating the toolkit

Each add-on release bundles the toolkit as of its build. To serve a newer one without a new add-on
release, write it into a directory and point `jmix.aiskillsi.toolkit-dir` at it:

```bash
TOOLKIT_OUT=/srv/jmix-toolkit tools/update-toolkit.sh     # needs internet; v3 and v2 by default
```

```properties
jmix.aiskillsi.toolkit-dir=/srv/jmix-toolkit
```

The directory holds `toolkit.properties` (commits, shown on the page) and per version
`install.sh`, `install.ps1`, `jmix-agent-toolkit-<version>.tar.gz` and `.zip`. A customized
toolkit (a fork, extra skills) works the same way.

The archives must have one top folder named `jmix-agent-toolkit-<version>`: the installers look
for `jmix-agent-toolkit-*` after unpacking.

## Styling

The add-on imports `aiskillsi/aiskillsi.css` (classes `aiskillsi-panel`, `aiskillsi-command`,
`aiskillsi-command-text`, `aiskillsi-served`, `aiskillsi-archive`, `aiskillsi-dialog`). It uses the Aura/Lumo `--vaadin-*` custom
properties with fallbacks; override the classes in your theme to restyle.

## Building and publishing

```bash
tools/update-toolkit.sh                          # before a release: bundle the current toolkit branches
./gradlew build                                  # compile and test (fails if an installer can no longer be rewritten)
./gradlew publishToMavenLocal                    # use a local build in your project (mavenLocal())
./gradlew publishAllPublicationsToPagesRepository  # build/pages-repo, copied to maven/ on gh-pages
```

Bump the version for every release: Gradle caches a published version and never fetches it again.

## License

Apache License 2.0, see [LICENSE](LICENSE).
