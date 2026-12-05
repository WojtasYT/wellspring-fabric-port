# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: e00c32f5fd5dd45d35f7091bdfa7cf8f203efe29

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
2 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
2 errors
BUILD FAILED in 34s
```
