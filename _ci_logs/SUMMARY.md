# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: 59670db9c33771b8f02439ab429e6a29d63f6aa2

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:84: error: no suitable constructor found for ItemStack(Supplier<Item>)
1 error
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:84: error: no suitable constructor found for ItemStack(Supplier<Item>)
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:84: error: no suitable constructor found for ItemStack(Supplier<Item>)
1 error
BUILD FAILED in 40s
```
