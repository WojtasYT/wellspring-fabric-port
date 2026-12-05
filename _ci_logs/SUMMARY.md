# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: e7f6944893726b9f96c75576bccf86bea13d44d7

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
3 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
3 errors
BUILD FAILED in 36s
```
