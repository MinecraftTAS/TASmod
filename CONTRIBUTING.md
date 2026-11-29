# Setting up
## 1. Clone this repository into your workspace
```sh
git clone https://github.com/MinecraftTAS/TASmod.git
```
## 2. Import root project into your IDE
### Eclipse
1. Set your workspace folder to the parent folder of the TASmod folder, so if you have something like `workspace/TASmod`, set the workspace folder to "TASmod".
2. Click `File>Import` then search for "Existing Gradle project" and click next
3. Select the "TASmod" folder as a project root directory then click finish
### IntelliJ
Use `File>Open`, then select the `TASmod` folder
## 3. Decompile Source
Run the gradle task `genSources` either in your IDE or by running
```sh
./gradlew genSources
```
# Run Minecraft in Dev-Environment
## Eclipse
1. Run the gradle task `eclipse`
2. Select the project, right click, then gradle>Refresh Gradle Project
3. Select the TASmod_client.launch file then click the run button or press Ctrl+F11
## IntelliJ
Run the gradle task `runClient`

# Building
1. Run the gradle task `build`
```sh
./gradlew build
```
2. The generated jar is in `build/libs`

# Formatting
The formatting configuration can be found in the [formatting directory](https://github.com/MinecraftTAS/TASmod/tree/develop/formatter) and can be imported into your IDE

Alternatively you can run the task
```sh
./gradlew spotlessCheck
```
To see if it fails and
```sh
./gradlew spotlessApply
```
to fix any formatting issues.

# Integration testing
This project has a custom integration testing "framework". Tests can be found in `src/main/java/com/minecrafttas/tasmod/test`

## Runnin tests
1. Create a new launch config and point the working directory to a different run directory such as `${workspace_loc:TASmod}/testrun` if you are on eclipse.
2. Add `-Dmctcommon.testrunner=true` to VM arguments.
3. Run the new config. The mod should automatically enter a world and execute the tests

## Create new tests
New tests can be added by creating a new class in `com/minecrafttas/tasmod/test` and extending "TASmodTestBase.java".  
The test needs to be registered in `TASmod.java` in the method `registerTests()`

> [!WARNING]  
> Tests will be excluded when building the mod!

## Running only some tests
If you want to run only a few tests, annotate either classes and/or test methods with `@Favoured`. The testrunner will ignore all other classes or test methods if a Favoured test is present.

> [!IMPORTANT]
> Remove all @Favoured annotations before pushing to github