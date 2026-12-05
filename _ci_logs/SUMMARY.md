# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: 31ba7486ad319e0f90a6a6a33d13cfc991871e0b

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/entity/BluubEntity.java:207: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WellspringModFeatures.java:22: error: cannot find symbol
4 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/entity/BluubEntity.java:207: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WellspringModFeatures.java:22: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:33: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/init/WellspringModEntities.java:35: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/entity/BluubEntity.java:207: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WellspringModFeatures.java:22: error: cannot find symbol
4 errors
BUILD FAILED in 34s
```
