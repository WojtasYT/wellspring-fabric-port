# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: 15a13387fca3b37954f5028435c991cb80184bab

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:39: error: package javax.annotation does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:24: error: package javax.annotation does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:61: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:86: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:103: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:88: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:109: error: incompatible types: Optional<BlockPos> cannot be converted to BlockPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:120: error: incompatible types: Optional<FoundRectangle> cannot be converted to FoundRectangle
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:229: error: cannot find symbol
12 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:109: error: incompatible types: Optional<BlockPos> cannot be converted to BlockPos
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:120: error: incompatible types: Optional<FoundRectangle> cannot be converted to FoundRectangle
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:61: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:86: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:103: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:88: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:229: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:39: error: package javax.annotation does not exist
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:24: error: package javax.annotation does not exist
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:39: error: package javax.annotation does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:24: error: package javax.annotation does not exist
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:61: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:86: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:103: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftPortalShape.java:88: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:52: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:109: error: incompatible types: Optional<BlockPos> cannot be converted to BlockPos
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/block/ThesiftPortalBlock.java:120: error: incompatible types: Optional<FoundRectangle> cannot be converted to FoundRectangle
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:77: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/world/teleporter/ThesiftTeleporter.java:229: error: cannot find symbol
12 errors
BUILD FAILED in 40s
```

## Server smoke test
```
Server process exited before boot completed
Server failed to boot in time; stopping...
./scripts/ci-server-smoke.sh: line 59: echo: write error: Broken pipe
BOOTED=0
	at java.base/jdk.internal.vm.ScopedValueContainer.call(ScopedValueContainer.java:147)
	at java.base/java.lang.ScopedValue$Carrier.call(ScopedValue.java:419)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.wrapOperation$zba000$fabric-resource-conditions-api-v1$loadFromResource(ResourceManagerRegistryLoadTask.java:1048)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.mixinextras$bridge$wrapOperation$zba000$fabric-resource-conditions-api-v1$loadFromResource$22(ResourceManagerRegistryLoadTask.java)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.wrapOperation$zhh000$fabric-loot-api-v3$modifyLootTable(ResourceManagerRegistryLoadTask.java:2050)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.lambda$load$2(ResourceManagerRegistryLoadTask.java:46)
	at knot//net.minecraft.util.thread.ParallelMapTransform$Container.applyOperation(ParallelMapTransform.java:89)
	at knot//net.minecraft.util.thread.ParallelMapTransform$BatchedTaskSplitter.lambda$createTask$0(ParallelMapTransform.java:213)
	at java.base/java.util.concurrent.CompletableFuture$AsyncRun.run(CompletableFuture.java:1825)
	at java.base/java.util.concurrent.CompletableFuture$AsyncRun.exec(CompletableFuture.java:1817)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:511)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1450)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:2019)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:187)
Caused by: java.lang.IllegalStateException: Unknown registry key in ResourceKey[minecraft:root / minecraft:worldgen/block_state_provider_type]: minecraft:weighted_state_provider; No key id in MapLike[{"type":"minecraft:weighted_state_provider","entries":[{"data":{"id":"wellspring:siftsculk"},"weight":4},{"data":{"id":"wellspring:czerwonysculk"},"weight":2}]}]; Unknown registry key in ResourceKey[minecraft:root / minecraft:worldgen/block_state_provider_type]: minecraft:weighted_state_provider; No key id in MapLike[{"type":"minecraft:weighted_state_provider","entries":[{"data":{"id":"wellspring:czerwonysculk"},"weight":4},{"data":{"id":"wellspring:siftells"},"weight":2},{"data":{"id":"wellspring:clearsculk"},"weight":1}]}]
	at knot//com.mojang.serialization.DataResult$Error.getOrThrow(DataResult.java:287)
	at knot//com.mojang.serialization.DataResult.getOrThrow(DataResult.java:81)
	at knot//net.minecraft.resources.RegistryLoadTask$PendingRegistration.loadFromResource(RegistryLoadTask.java:109)
	... 19 more
>> Errors in element wellspring:sift_ichor_pool_surface_roseatebarrens:
java.lang.IllegalStateException: Failed to parse wellspring:sift_ichor_pool_surface_roseatebarrens from pack wellspring
	at knot//net.minecraft.resources.RegistryLoadTask$PendingRegistration.loadFromResource(RegistryLoadTask.java:111)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.mixinextras$bridge$loadFromResource$19(ResourceManagerRegistryLoadTask.java)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.wrapOperation$zzc000$fabric-advancement-api-v1$modifyAdvancement(ResourceManagerRegistryLoadTask.java:550)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.mixinextras$bridge$wrapOperation$zzc000$fabric-advancement-api-v1$modifyAdvancement$20(ResourceManagerRegistryLoadTask.java)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.mde61419$fabric-resource-conditions-api-v1$lambda$loadFromResource$0$1(ResourceManagerRegistryLoadTask.java:1048)
	at java.base/jdk.internal.vm.ScopedValueContainer.callWithoutScope(ScopedValueContainer.java:162)
	at java.base/jdk.internal.vm.ScopedValueContainer.call(ScopedValueContainer.java:147)
	at java.base/java.lang.ScopedValue$Carrier.call(ScopedValue.java:419)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.wrapOperation$zba000$fabric-resource-conditions-api-v1$loadFromResource(ResourceManagerRegistryLoadTask.java:1048)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.mixinextras$bridge$wrapOperation$zba000$fabric-resource-conditions-api-v1$loadFromResource$22(ResourceManagerRegistryLoadTask.java)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.wrapOperation$zhh000$fabric-loot-api-v3$modifyLootTable(ResourceManagerRegistryLoadTask.java:2050)
	at knot//net.minecraft.resources.ResourceManagerRegistryLoadTask.lambda$load$2(ResourceManagerRegistryLoadTask.java:46)
	at knot//net.minecraft.util.thread.ParallelMapTransform$Container.applyOperation(ParallelMapTransform.java:89)
	at knot//net.minecraft.util.thread.ParallelMapTransform$BatchedTaskSplitter.lambda$createTask$0(ParallelMapTransform.java:213)
	at java.base/java.util.concurrent.CompletableFuture$AsyncRun.run(CompletableFuture.java:1825)
	at java.base/java.util.concurrent.CompletableFuture$AsyncRun.exec(CompletableFuture.java:1817)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:511)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1450)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:2019)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:187)
Caused by: java.lang.IllegalStateException: Unknown registry key in ResourceKey[minecraft:root / minecraft:worldgen/block_state_provider_type]: minecraft:weighted_state_provider; No key id in MapLike[{"type":"minecraft:weighted_state_provider","entries":[{"data":{"id":"wellspring:pinksiftdefaultblock"},"weight":4},{"data":{"id":"wellspring:siftsculk"},"weight":2}]}]; Unknown registry key in ResourceKey[minecraft:root / minecraft:worldgen/block_state_provider_type]: minecraft:weighted_state_provider; No key id in MapLike[{"type":"minecraft:weighted_state_provider","entries":[{"data":{"id":"wellspring:pinksiftdefaultblock"},"weight":5},{"data":{"id":"wellspring:clearsculk"},"weight":2}]}]
	at knot//com.mojang.serialization.DataResult$Error.getOrThrow(DataResult.java:287)
	at knot//com.mojang.serialization.DataResult.getOrThrow(DataResult.java:81)
	at knot//net.minecraft.resources.RegistryLoadTask$PendingRegistration.loadFromResource(RegistryLoadTask.java:109)
	... 19 more

[17:41:02] [main/WARN] (Minecraft) Failed to load datapacks, can't proceed with server load. You can either fix your datapacks or reset to vanilla with --safeMode

java.util.concurrent.ExecutionException: net.minecraft.ReportedException: Registry Loading
	at java.base/java.util.concurrent.CompletableFuture.wrapInExecutionException(CompletableFuture.java:345)
	at java.base/java.util.concurrent.CompletableFuture.reportGet(CompletableFuture.java:440)
	at java.base/java.util.concurrent.CompletableFuture.get(CompletableFuture.java:2094)
	at knot//net.minecraft.server.Main.main(Main.java:198)
	at net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(MinecraftGameProvider.java:517)
	at net.fabricmc.loader.impl.launch.knot.Knot.launch(Knot.java:72)
	at net.fabricmc.loader.impl.launch.knot.KnotServer.main(KnotServer.java:23)
	at net.fabricmc.devlaunchinjector.Main.main(Main.java:86)
Caused by: net.minecraft.ReportedException: Registry Loading
	at knot//net.minecraft.resources.RegistryDataLoader.createReportWithBriefInfo(RegistryDataLoader.java:329)
	at knot//net.minecraft.resources.RegistryDataLoader.logErrors(RegistryDataLoader.java:294)
	at knot//net.minecraft.resources.RegistryDataLoader.lambda$load$2(RegistryDataLoader.java:263)
	at knot//net.minecraft.resources.RegistryDataLoader.mde61419$fabric-registry-sync-v0$lambda$thenApplyAsync$1$1(RegistryDataLoader.java:565)
	at java.base/jdk.internal.vm.ScopedValueContainer.callWithoutScope(ScopedValueContainer.java:162)
	at java.base/jdk.internal.vm.ScopedValueContainer.call(ScopedValueContainer.java:147)
	at java.base/java.lang.ScopedValue$Carrier.call(ScopedValue.java:419)
	at knot//net.minecraft.resources.RegistryDataLoader.mde61419$fabric-registry-sync-v0$lambda$thenApplyAsync$0$0(RegistryDataLoader.java:565)
	at java.base/java.util.concurrent.CompletableFuture$UniApply.tryFire(CompletableFuture.java:667)
	at java.base/java.util.concurrent.CompletableFuture$Completion.exec(CompletableFuture.java:504)
	at java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:511)
	at java.base/java.util.concurrent.ForkJoinPool$WorkQueue.topLevelExec(ForkJoinPool.java:1450)
	at java.base/java.util.concurrent.ForkJoinPool.runWorker(ForkJoinPool.java:2019)
	at java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:187)
Caused by: java.lang.IllegalStateException: Failed to load registries due to errors
	at knot//net.minecraft.resources.RegistryDataLoader.createReportWithBriefInfo(RegistryDataLoader.java:313)
	... 13 more
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/smoke-1796492447268.json

BUILD SUCCESSFUL in 19s
5 actionable tasks: 3 executed, 2 up-to-date
```
