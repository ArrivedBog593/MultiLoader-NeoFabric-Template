# MultiLoader Template

A template for Minecraft mods that ship for **NeoForge** and **Fabric** from one codebase, with **one branch per Minecraft version**. Most of the code lives in `common/`, compiled against plain Minecraft; each loader module adds only its entry point and the glue to that loader.

Based on [jaredlll08/MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template), with the build of a published multi-version mod on top: the configuration cache, minimum Mixin versions enforced at compile time, mod metadata generated as an IDE-friendly source folder, jar names that never clash across branches, and GitHub Actions that build every push and publish to CurseForge, Modrinth, GitHub Releases and Maven.

## Branches

Every branch has the same layout and the same build logic; they differ in `gradle.properties`, the Loom plugin, and whatever Minecraft itself changed.

| Branch | Minecraft | Java (mod / Gradle) | NeoForge | Fabric Loader | Loom 1.19 | Parchment |
|---|---|---|---|---|---|---|
| `NeoFabric/1.21.1` | 1.21.1 | 21 / 25 | 21.1.268 | 0.20.1 | `net.fabricmc.fabric-loom-remap` | yes |
| `NeoFabric/1.21.11` | 1.21.11 | 21 / 25 | 21.11.48 | 0.20.1 | `net.fabricmc.fabric-loom-remap` | yes |
| `NeoFabric/26.1.2` | 26.1.2 | 25 / 25 | 26.1.2.130 | 0.20.1 | `net.fabricmc.fabric-loom` | no |
| `NeoFabric/26.2` | 26.2 | 25 / 25 | 26.2.0.95 | 0.20.1 | `net.fabricmc.fabric-loom` | no |
| `NeoFabric/26.3` | 26.3 | 25 / 25 | 26.3.0.119 | 0.20.1 | `net.fabricmc.fabric-loom` | no |
| `NeoFabric/26.4` | 26.4 | 25 / 25 | 26.4.0.25-beta | 0.20.1 | `net.fabricmc.fabric-loom` | no |

Since 26.1 Minecraft ships unobfuscated: Fabric runs on Mojang's names, so the 26.x branches use the Loom that neither maps nor remaps, with no mappings, no `mod*` configurations (`modImplementation` becomes `implementation`) and no Parchment (parameter names are included). The 1.21.x branches use `net.fabricmc.fabric-loom-remap`, the same Loom under the name that remaps, as the official [Fabric example mod](https://github.com/FabricMC/fabric-example-mod) does.

Loom 1.19 runs only on Java 25, so Gradle runs on 25 on every branch (`gradle/gradle-daemon-jvm.properties`), while the mod is compiled for `java_version`: the 1.21.x jars stay Java 21.

From 1.21.11 on, `neoforge.mods.toml` has no `modLoader` and `loaderVersion`, as in the NeoForge MDK: both became optional.

## Getting started

1. Rename the folder, and `rootProject.name` in `settings.gradle` to the same name (IntelliJ shows the name in brackets when they differ).
2. Fill in the `mod_*` keys in `gradle.properties`: id, name, version, group, authors, license, description and links.
3. Rename the package `com.example.examplemod` in the three modules, and update everything that names it:
   - `Constants.MOD_ID` and `MOD_NAME`;
   - the `package` in the three `*.mixins.json` (in each module's `src/main/templates/`);
   - both entry points (`main` and `client`) in `fabric/src/main/templates/fabric.mod.json`;
   - both files in `META-INF/services/` (their name and their content).
4. Rename the files and folders named after the mod id: `examplemod.mixins.json`, `examplemod.fabric.mixins.json`, `examplemod.neoforge.mixins.json` and `common/src/main/resources/assets/examplemod/`.
5. Replace `LICENSE` (the template's own, CC0) with your mod's, and `assets/<mod_id>/icon.png` with your icon.
6. Do the same on every branch you keep. Delete the branches you don't need.
7. Push as often as you like: nothing is published until a commit message asks for it (see [Releasing](#releasing)).

## Layout

```
build-logic/   convention plugins, shared by every module
  multiloader-common.gradle   Java toolchain, repositories, jar naming,
                              manifest, sources/javadoc jars, publishing,
                              the loader attribute, and the files made from
                              src/main/templates (generateModMetadata)
  multiloader-loader.gradle   compiles common/ into each loader's jar
common/        the shared code: compiled against plain Minecraft (NeoForm)
fabric/        Fabric entry points, Fabric-only mixins, fabric.mod.json
neoforge/      NeoForge entry points, NeoForge-only mixins, neoforge.mods.toml
changelogs/    one changelog-<version>.md per release (read by the workflow)
scripts/       check-branches.sh: checks the shared files match on every branch
run/           game directories of the dev runs (not in git)
```

`common/` has no loader API on its classpath, so using one by mistake fails to compile instead of crashing on the other loader. What each loader does differently goes through an interface in `common/` with an implementation per loader, found by Java's `ServiceLoader` (see `Services` and `IPlatformHelper`).

Each loader has two entry points: one that runs on both sides (`ExampleModFabric`, `ExampleModNeoForge`), which calls `CommonClass.init()`, and one that runs on the client only (`ExampleModFabricClient`, the `client` entry point in `fabric.mod.json`; `ExampleModNeoForgeClient`, a `@Mod` with `dist = Dist.CLIENT`), which calls `CommonClientClass.init()`. Client-only classes (`Minecraft`, screens, renderers, key mappings) belong behind the client ones: a dedicated server does not have them, and crashes on loading a class that uses them.

## Building and running

- `./gradlew build` builds `fabric/build/libs/<mod_id>-fabric-<version>+mc<minecraft>.jar` and the NeoForge one, plus sources and javadoc jars.
- Both loaders run as Gradle tasks: `:fabric:runClient`/`runServer` and `:neoforge:runClient`/`runServer`/`runData`/`runGameTestServer` (in IntelliJ, from the Gradle tool window; a run started there is saved as a run configuration). NeoForge makes no IntelliJ "Application" run configurations (`disableIdeRun()`): those start Java outside Gradle and, after a clean, miss the files its `prepare*Run` tasks write. Each runs in `run/<minecraft>/<loader>/<side>/` at the root. `run/` is not in git, so all branches share it, but versions and loaders never mix mods or worlds.
- The client runs always play as `Dev`, so worlds and inventories carry over between runs.
- Every run makes its own folder when it starts, so `run/` can be deleted, and a fresh clone needs nothing before the first run.
- Both dev servers start without touching a file: NeoForge takes the EULA as agreed and turns `online-mode` off in its dev environment by itself, and Fabric's `runServer` does the same first through `prepareServerRun`. `online-mode=false` lets in the dev clients, which have no Mojang account behind them. A real server still asks for both.
- To test against other mods, drop their jars into the run's `mods/` folder. On the 1.21.x branches, Fabric Loader remaps them on the fly.
- Or declare them with `localRuntime`: in the dev runs, but never in the published metadata. On Fabric it comes with Loom (`modLocalRuntime` on 1.21.x); on NeoForge it is set up as in the MDK.
- `./gradlew :neoforge:runData` runs the data generators into `common/src/generated/resources/`, which ships in both loaders' jars: the providers are registered in `neoforge/` (on `GatherDataEvent`), but the recipes, tags, loot tables, models and lang files they generate reach Fabric players too. Keep NeoForge-only data out of them: Fabric ignores a recipe's `neoforge:conditions` and loads the recipe regardless.
- `./gradlew :neoforge:runGameTestServer` runs every registered game test and exits; it fails when the mod has none.
- Blockbench projects (`*.bbmodel`) and the data generators' `.cache` can sit among the resources: no jar includes them, and git ignores the `.cache`. The generated JSON is checked out with LF on every platform, as the generators write it, so a run that changes nothing leaves nothing to commit.

The build uses the configuration cache, parallel execution and the build cache (`gradle.properties`). The Gradle daemon runs on the Java in `gradle/gradle-daemon-jvm.properties`, which IntelliJ and `gradlew` download if missing.

## Mod metadata

`fabric.mod.json`, `neoforge.mods.toml` and the three `*.mixins.json` live in `src/main/templates/` and are generated into a source folder by the `generateModMetadata` task. That way the Mixin configs' `compatibilityLevel` is `JAVA_${java_version}`: Mixin reads it when the game loads, as the Java level the mixin classes are written for, so it must follow the Java the mod is compiled for, and now does on its own. A filter on `processResources` would work too, but IntelliJ cannot model that and warns about it. Placeholders are:

- every `mod_*` key in `gradle.properties` (add your own, such as `mod_discord_url`, and use them right away);
- `minecraft_version`, `minecraft_version_range`, `java_version`, `neo_version`, `neo_version_range`, `loader_version_range`, `fabric_loader_requirement` and `fabric_api_version`.

Anything else fails the build, so a typo never expands to an empty string. Values are escaped for a double-quoted string, which JSON and TOML escape the same way: a quote, a backslash or a `\n` in the description cannot produce a jar that won't load.

## Versions: built against vs. accepted

Each loader has two versions on purpose:

- `neo_version` and `fabric_loader_version` are what the jar is built against and the dev run uses. Keep them at the newest.
- `neo_version_range` and `fabric_loader_requirement` are what the jar accepts. Raising the build version then never shuts out players on an older loader.

`mixin_version` and `mixin_extras_version` are the **oldest** versions that the accepted loaders bundle, not the newest. `common/` compiles against them, so a Mixin feature too new for some players fails to compile instead of crashing their game. When you raise a loader minimum, raise these to match.

## Dependencies

Repositories are declared once, in `multiloader-common.gradle`. Each is exclusive to its groups, so Gradle never asks the wrong one, and Loom's locally generated artifacts are kept off Maven Central (its rate limit used to fail builds in Actions). Modrinth's Maven is already there, so any mod on Modrinth is `maven.modrinth:<slug>:<version>`.

- **In a loader module:** compile against the mod with `modCompileOnly` / `modImplementation` on 1.21.x, or with `compileOnly` / `implementation` on 26.x. Examples are in `fabric/build.gradle`.
- **In `common/`:** use the NeoForge variant of the mod's API, which has the same Mojang names, with `transitive = false` so NeoForge stays off `common/`'s classpath. An example is in `common/build.gradle`.
- **Access transformers:** `common/src/main/resources/META-INF/accesstransformer.cfg` is picked up automatically by `common/` and `neoforge/`.
- **Access wideners:** `common/src/main/resources/<mod_id>.accesswidener` is picked up by `fabric/`. Also list it in `fabric.mod.json`.

Every variant carries the `io.github.mcgradleconventions.loader` attribute (`common`, `fabric` or `neoforge`). That way Gradle never resolves another loader's variant, and a mod that depends on this one gets the right jar.

## Publishing to Maven

`maven-publish` publishes every module (`<mod_id>-common`, `<mod_id>-fabric`, `<mod_id>-neoforge`) with its sources and javadoc jars:

- `./gradlew publishToMavenLocal` puts them in `~/.m2`.
- `./gradlew publish` sends them to the repository in the `modMavenUrl` Gradle property. Add `modMavenUsername` and `modMavenPassword` if that repository needs them. Set these in `~/.gradle/gradle.properties` or as `ORG_GRADLE_PROJECT_*` environment variables, never in the repository's `gradle.properties`. A `file://` URL writes the repository into a folder.

### A Maven repository on GitHub Pages

A Maven repository is only files in folders, so a public GitHub repository served by GitHub Pages can be one, for free, and for every mod you make: each mod has its own folders, by group and artifact id. The `maven` job of the workflow fills it on each release. Once:

1. Create a public repository, for example `<you>/maven`, with a README so it is not empty.
2. In its **Settings → Pages**, deploy from the branch `main`, folder `/ (root)`. It is served at `https://<you>.github.io/maven/`.
3. Create a fine-grained personal access token with **Contents: Read and write** on that repository alone, with the longest expiration offered.

Then, in each mod's repository, under **Settings → Secrets and variables → Actions**: the secret `MAVEN_PAGES_TOKEN` (that token) and the variable `MAVEN_PAGES_REPO` (`<you>/maven`). Mods depending on yours declare `maven { url = "https://<you>.github.io/maven" }` and ask for `<mod_group_id>:<mod_id>-<loader>:<mod_version>+mc<minecraft_version>`.

When the token expires, the `maven` job fails, with the GitHub Release already made: create a new one, replace the secret in each mod and re-run the failed job.

## GitHub Actions

All actions are pinned by commit SHA. Dependabot keeps them, the Gradle wrapper, ModDevGradle and Loom current on every branch listed in `.github/dependabot.yml` (the two plugins in one pull request, never a major version; its comments say why, and what to test before merging one).

One workflow, **`build.yml`** (Build and release), does everything, in separate jobs that share one build: the jars that were built are the ones that go to every site. Only the jobs that publish can write to the repository; Gradle never runs next to a token that can.

It builds every push, whatever the branch is called, and every pull request from a fork (one from a branch of this repository was already built by its push, and shows that run), and uploads the jars as an artifact. It reads the jar names, the loaders and both Java versions from the branch itself (it installs the JDK the mod is compiled for and the one Gradle runs on), so it is the same file on every branch, and it runs on x64 and ARM runners alike.

### Releasing

A push is only built. To release, set `mod_version`, write `changelogs/changelog-<version>.md` and put `[release]` in the message of the last commit you push, on a `NeoFabric/`, `NeoForge/` or `Fabric/` branch (or use **Actions → Build and release → Run workflow**). There is no tag to make by hand. If that `mod_version` has no GitHub Release yet, the workflow:

1. Checks, before building, that the changelog exists and that no other commit has the tag.
2. Builds the jars, once. If the `MAVEN_URL` variable is set, it also publishes to that Maven repository, with the `MAVEN_USERNAME` and `MAVEN_PASSWORD` secrets if it needs them.
3. Creates the tag `v<mod_version>+mc<minecraft_version>` (`v1.0.0+mc1.21.1`) and a GitHub Release with the jars, using the changelog as its text. A hyphen in the version (`1.0.0-beta.1`) marks a prerelease.
4. If the `MAVEN_PAGES_REPO` variable is set, publishes to that Maven repository on GitHub Pages (see above). A version already there is left as it was. Releases pushing there at the same moment (other mods, or this one on every branch at once) never lose each other's versions.

The words count anywhere in the message, so do not write them in one that should not publish. A commit that only changes documentation, or nothing, does not start the workflow; one that changes a changelog does.

These release in the same way, and also upload the released jars:

| To | When | Needs |
|---|---|---|
| CurseForge | `[curseforge]`, `[curseforge beta]` or `[curseforge alpha]` in the commit message, or a manual run | secret `CURSEFORGE_TOKEN`, variable `CURSEFORGE_PROJECT_ID` |
| Modrinth | `[modrinth]`, `[modrinth beta]` or `[modrinth alpha]` in the commit message, or a manual run | secret `MODRINTH_TOKEN`, variable `MODRINTH_PROJECT_ID` |

- They wait for the release, and upload its jars: a version without a GitHub Release is not uploaded.
- Each loader is uploaded separately, with its own dependencies. Fabric API is required on Fabric; edit `RELATIONS` / `DEPENDENCIES` in the workflow for more.
- The changelog is the part of `changelogs/changelog-<version>.md` above the first `---`.
- A `curseforge-<loader>-<mc>-<version>` or `modrinth-...` tag marks each upload, so a re-run never uploads the same file twice.
- CurseForge files are tagged Client and Server by default (`CURSEFORGE_SIDES`).

Nothing already published is published again, so any run can be repeated.

The issue templates and `dependabot.yml` only take effect on the repository's default branch.

## Porting to a new Minecraft version

1. Branch off the newest branch: `NeoFabric/<new version>`.
2. In `gradle.properties`, update `minecraft_version`, `minecraft_version_range`, `neo_form_version`, `neo_version`, `neo_version_range` and `fabric_api_version`, plus Parchment where it applies. Then update the minimum loader and Mixin versions as described above. The NeoForge MDK generator (neoforged.net/mod-generator) and the Fabric example mod's branch for that version are good references for what changed.
3. If the Java version changes, update `java_version`: the jar, the dev runs, the Mixin configs' `compatibilityLevel`, `fabric.mod.json` and the workflows all follow it. If it ever goes past the daemon's, also update `gradle/gradle-daemon-jvm.properties` (`./gradlew updateDaemonJvm --jvm-version=<n>`).
4. Bump Loom and ModDevGradle in the root `build.gradle` if the new version needs them.
5. Add the branch to `.github/dependabot.yml` and to the version dropdown in `.github/ISSUE_TEMPLATE/bug_report.yml`. GitHub reads both from the default branch only, but keep them the same on every branch, like every shared file (see below).

## Keeping the branches in sync

Everything but what a Minecraft version changes is the same on every branch: the workflows, `build-logic/`, this README, the git rules, the Gradle wrapper, the changelogs. Make a change to those on one branch, commit it, and `git cherry-pick` it onto the others. Then, from any branch:

```
scripts/check-branches.sh          # each branch in .github/dependabot.yml
scripts/check-branches.sh --diff   # with the differences themselves
```

It lists every shared file that differs between the branch checked out and the others, and exits with an error if one does. What each branch may change for its version (`gradle.properties`, the build scripts of the modules, and their `src/`) is listed at the top of the script. On Windows, run it in Git Bash.
