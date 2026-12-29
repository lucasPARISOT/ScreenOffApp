# Tests

The unit tests are in `app/src/test/java/com/lucas/screenoffapp/`.

## Run tests with Gradle

From the repository root:

```bash
./gradlew testDebugUnitTest --continue --console=plain
```

To run only `AdminFlowTest`:

```bash
./gradlew testDebugUnitTest --continue \
  --tests com.lucas.screenoffapp.AdminFlowTest \
  --console=plain
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The default VS Code test task is named **Run AdminFlowTest with Gradle**. Run it from **Terminal > Run Task**.

## Run tests in VS Code

An empty VS Code installation does not automatically install extensions. Open
this repository in VS Code, accept/install the workspace recommendations from
`.vscode/extensions.json`, and reload the window.

The VS Code test integration uses these extensions:

- Test Runner for Java (`vscjava.vscode-java-test`)
- Language Support for Java (`redhat.java`)
- Debugger for Java (`vscjava.vscode-java-debug`)
- Gradle for Java (`vscjava.vscode-gradle`)
- Kotlin language support (`fwcd.kotlin`)
- Kotlin Test Explorer (`r0kuko.vscode-kotlin-test-adapter`)

The Kotlin Test Explorer invokes `:app:test`, but this Android project exposes
the unit tests through `:app:testDebugUnitTest`. The executable
`.vscode/gradle-test` translates the adapter's `:app:test` invocation to
`:app:testDebugUnitTest` and copies its JUnit XML reports to the location
expected by the adapter. `kotlinTestAdapter.gradleCommand` in
`.vscode/settings.json` enables that translation.

The Gradle task and Java Test Runner do not require this adapter or shim. Use
the Kotlin Test Explorer only if you want tests surfaced through that extension.

After loading/reloading the Java project:

1. Install the workspace recommendations and run **Developer: Reload Window**.
2. Open the Testing view with the beaker icon.
3. Expand `AdminFlowTest`.
4. Run the whole class or an individual test with its play button.
5. Passing tests appear green/passed and failing tests appear red/failed.

The current test class contains two passing tests and one intentionally failing test. The failing test demonstrates that VS Code can report one failure while the other tests in the same file still pass.

Gradle reports are available at:

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/test-results/testDebugUnitTest/TEST-com.lucas.screenoffapp.AdminFlowTest.xml`

## How the VS Code extension integration was fixed

The Java test adapter initially failed with:

```text
Cannot locate tasks that match ':app:debugUnitTestClasses'
```

It then discovered the test class but could not run it:

```text
Class not found: "com.lucas.screenoffapp.AdminFlowTest"
```

These failures came from treating the Android project like a plain Java/Gradle project. The adapter requested a conventional `debugUnitTestClasses` task and launched JUnit directly, but Android's unit-test output and runtime dependencies are not in the normal Java test locations.

The fix has three parts.

### 1. Provide the requested Gradle task

`app/build.gradle.kts` now registers `debugUnitTestClasses` and makes it depend on:

- `assembleDebugUnitTest`, which assembles Android's debug unit-test output.
- `copyAndroidTestRuntime`, which collects the test runtime dependencies.

This gives VS Code's Java test adapter the exact task name it requests before test execution.

### 2. Collect Android test runtime dependencies

`copyAndroidTestRuntime` copies `debugUnitTestRuntimeClasspath` into `app/build/test-runtime/`. This includes JUnit, Hamcrest, and Kotlin standard library JARs needed by the direct JUnit launch.

### 3. Configure the Java test adapter

`.vscode/settings.json` defines the default `Android debug unit tests` configuration. It:

- Uses `Compile Android debug unit tests` as a pre-launch task.
- Adds Android's compiled debug test output to the test classpath.
- Adds Android's main compiled output to the test classpath.
- Adds the copied JUnit, Hamcrest, and Kotlin runtime JARs to the test classpath.

The pre-launch task is defined in `.vscode/tasks.json` and runs:

```bash
./gradlew :app:debugUnitTestClasses --console=plain
```

Together, these changes let the Java Test Runner find `com.lucas.screenoffapp.AdminFlowTest`, load JUnit, and execute individual methods. VS Code can therefore show each test method's result independently rather than reporting the whole class as a failed launch.
