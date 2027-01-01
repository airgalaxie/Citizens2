# Gradle Build

This branch is a standalone Gradle-first Citizens2 project. Maven is not a
supported build system for this branch. Gradle dependency and plugin versions
are kept in:

```text
gradle/libs.versions.toml
```

Use the Gradle wrapper for all builds.

Both profiles require the CitizensAPI sources JAR matching the binary dependency.
The `:main:patchTraitLookup` task generates a corrected `TraitLookup.java` under
`main/build/generated/sources/citizensApi`. It clears the stored trait reference
on removal so a removed trait cannot keep handling events. If the upstream
implementation changes, the task stops for review. Once CitizensAPI clears the
reference itself, remove the patch and its sources dependency from `build.gradle`.

Full verification build:

```bash
./gradlew clean build
```

Default development plugin JAR:

```bash
./gradlew -Pprofile=dev :dist:pluginJar
./gradlew -PBUILD_NUMBER=4211 -Pprofile=dev :dist:pluginJar
```

Optional release module set:

```bash
./gradlew -Pprofile=spigot-release clean build
./gradlew -Pprofile=spigot-release :dist:pluginJar
```

The release JAR includes v26_2_R1, v26_3_R1, v26_4_R1 and v26_4_1_R1.
Only Minecraft 26.4.1 selects v26_4_1_R1. Both 26.4 modules compile against
the current Spigot 26.4.1 dependency.

The release profile compiles every included NMS module and requires the
corresponding Spigot artifacts to be resolvable from the configured Gradle
repositories or the local dependency cache.

If no profile is passed, Gradle uses the `dev` profile. That builds only:

```text
main
v26_4_1_R1
```

So this command also uses the dev module set by default:

```bash
./gradlew clean build --refresh-dependencies --info
```

The build targets Java 25 bytecode and is intended to run with a Java 26 build
environment:

```bash
JAVA_HOME=/usr/lib64/jvm/java-26-openjdk-26 ./gradlew clean build --refresh-dependencies --info
```

If Gradle is run with a JRE instead of a JDK, pass a compiler explicitly:

```bash
./gradlew -PjavacExecutable=/path/to/javac -Pprofile=dev :dist:pluginJar
```

The runnable plugin JAR is written to:

```text
dist/target/Citizens-2.0.45-b<BUILD_NUMBER>-Gradle-build.jar
```

Build number priority:

```text
1. -PBUILD_NUMBER=<value>
2. BUILD_NUMBER environment variable
3. Git short commit hash, formatted as Gradle-g<hash>
4. Gradle-build fallback when Git is unavailable
```

With Git available and no explicit `BUILD_NUMBER`, the file is named like:

```text
dist/target/Citizens-2.0.45-bGradle-ged65ac7-Gradle-build.jar
```

If Git is unavailable, the fallback file is named:

```text
dist/target/Citizens-2.0.45-bGradle-build-Gradle-build.jar
```

Build details:

```text
The branch includes a Gradle 9.9.4 wrapper and uses the com.gradleup.shadow
9.6.1 plugin.

Paper API 26.4.1 is selected by default through the version catalog.

The upstream Maven build intentionally puts both the full Spigot server and
Paper API on the `main` provided compile classpath. Paper's Gradle metadata
also advertises `paper-api` as a provider of the `org.spigotmc:spigot-api`
capability, so Gradle would normally reject that combination. The Gradle build
removes only this replacement capability from Paper's component metadata to
preserve the upstream compile classpath; both dependencies remain compile-only.

The spigot-release profile requires all configured Spigot artifacts to exist
locally or remotely. The default `dev` profile only resolves the current 26.4.1
module and is the normal development build.

The Paper API version can be overridden with -PpaperVersion=<version>.
```
