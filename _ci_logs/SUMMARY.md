# CI Result
- Tasks: `build`
- Gradle exit code: 1
- Server smoke exit code: skipped
- Commit: 83ade99b45936e5c9564d4a11201b32c200317cc

## Gradle
```
> Task :compileJava
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:12: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:18: error: no interface expected here
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:49: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:48: error: method does not override or implement a method from a supertype
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:53: error: method does not override or implement a method from a supertype
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:125: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:156: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:157: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:161: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:191: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:192: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:196: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:229: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:252: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:266: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:288: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:307: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/mixin/client/ScreenEffectRendererMixin.java:24: error: cannot find symbol
21 errors
> Task :compileJava FAILED
FAILURE: Build failed with an exception.
* What went wrong:
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:156: error: no suitable method found for mulPose(Quaternionf)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:157: error: no suitable method found for mulPose(Quaternionf)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:191: error: no suitable method found for mulPose(Quaternionf)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:192: error: no suitable method found for mulPose(Quaternionf)
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:18: error: no interface expected here
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:12: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:49: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:252: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:266: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:288: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:307: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:48: error: method does not override or implement a method from a supertype
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:53: error: method does not override or implement a method from a supertype
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:57: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:125: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:161: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:196: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:229: error: cannot find symbol
  /home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/mixin/client/ScreenEffectRendererMixin.java:24: error: cannot find symbol
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:12: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:18: error: no interface expected here
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:49: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:28: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:48: error: method does not override or implement a method from a supertype
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/worldgen/WeightedStateProvider.java:53: error: method does not override or implement a method from a supertype
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:57: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:125: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:156: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:157: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:161: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:191: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:192: error: no suitable method found for mulPose(Quaternionf)
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:196: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:229: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:252: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:266: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:288: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/client/WellspringModSkyboxRenderer.java:307: error: cannot find symbol
/home/runner/work/wellspring-fabric-port/wellspring-fabric-port/src/main/java/net/mcreator/wellspring/mixin/client/ScreenEffectRendererMixin.java:24: error: cannot find symbol
21 errors
BUILD FAILED in 36s
```
