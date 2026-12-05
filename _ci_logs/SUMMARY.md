# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: 6d7c4b55de8a161b0fff4a93c7cd8b6957187f6f

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:48: error: package PlayerInteractEvent does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:47: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: x has private access in ChunkPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: z has private access in ChunkPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:180: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:223: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:80: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:83: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:80: error: no suitable constructor found for ItemStack(Supplier<Item>)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/WellspringMod.java:56: error: cannot find symbol
10 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:180: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:223: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:80: error: no suitable constructor found for ItemStack(Supplier<Item>)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:47: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:80: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:83: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: x has private access in ChunkPos
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: z has private access in ChunkPos
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/WellspringMod.java:56: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:48: error: package PlayerInteractEvent does not exist
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:48: error: package PlayerInteractEvent does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:47: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: x has private access in ChunkPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:83: error: z has private access in ChunkPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:180: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultPlacer.java:223: error: no suitable method found for getStructureWithPieceAt(BlockPos,Structure)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:80: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultKeyDrops.java:83: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/vault/VaultInteractions.java:80: error: no suitable constructor found for ItemStack(Supplier<Item>)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/WellspringMod.java:56: error: cannot find symbol
10 errors
BUILD FAILED in 47s
```
