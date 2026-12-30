package dev.swiftboot.agent;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** What the agent patches on Forge 43: the JDK module resolver, the mod loader and Mixin. */
final class LoaderPatches {
    static final String JAR_OPENER = "cpw/mods/niofs/union/UnionFileSystemProvider";
    static final Set<String> ONLY_BEFORE_FIRST_USE = Set.of();
    static final Map<String, List<Patch>> ALL = Map.ofEntries(
        Map.entry("java/lang/module/Resolver", List.of(new ModuleResolverPatch(), new ModuleExportsPatch())),
        Map.entry("cpw/mods/jarhandling/impl/Jar", List.of(MethodHookPatch.atStart("getPackages", "()Ljava/util/Set;", Hooks.PACKAGES))),
        Map.entry("jdk/nio/zipfs/ZipFileSystem", List.of(
            MethodHookPatch.atStart("getInputStream", "(Ljdk/nio/zipfs/ZipFileSystem$Entry;)Ljava/io/InputStream;", Hooks.READ_ENTRY))),
        Map.entry("cpw/mods/cl/ModuleClassLoader", List.of(new ResourceIndexPatch(),
            new MethodHookPatch("readerToClass", "(Ljava/lang/module/ModuleReader;Ljava/lang/module/ModuleReference;Ljava/lang/String;)Ljava/lang/Class;",
                null, Hooks.CLASS_LOADED))),
        Map.entry(JAR_OPENER, List.of(new UnionLockPatch())),
        Map.entry("cpw/mods/niofs/union/UnionFileSystem", List.of(
            new CallHookPatch("openFileSystem", "java/nio/file/FileSystems", "newFileSystem", "(Ljava/nio/file/Path;)Ljava/nio/file/FileSystem;", Hooks.OPEN_ZIP),
            new ExistenceFirstPatch())),
        Map.entry("net/minecraftforge/fml/ModContainer", List.of(new ConstructionOrderPatch())),
        Map.entry("net/minecraftforge/fml/javafmlmod/FMLModContainer", List.of(new EventTracePatch())),
        Map.entry("net/minecraftforge/eventbus/ListenerList", List.of(new UnfinishedListPatch())),
        Map.entry("net/minecraftforge/eventbus/ListenerList$ListenerListInst", List.of(new ListenerRemovalPatch())),
        Map.entry("net/minecraftforge/fml/loading/moddiscovery/ModFile", List.of(
            new MethodHookPatch("compileContent", "()Lnet/minecraftforge/forgespi/language/ModFileScanData;", Hooks.LOAD_SCAN, Hooks.STORE_SCAN))),
        Map.entry("net/minecraftforge/fml/loading/moddiscovery/BackgroundScanHandler", List.of(
            new MethodHookPatch("waitForScanToComplete", "(Ljava/lang/Runnable;)V", null, Hooks.SCAN_FINISHED))),
        Map.entry("org/spongepowered/asm/mixin/transformer/MixinProcessor", List.of(new MixinConfigsPatch())),
        Map.entry("org/spongepowered/asm/launch/MixinLaunchPluginLegacy", List.of(
            MethodHookPatch.atStart("getClassNode", "(Ljava/lang/String;Z)Lorg/objectweb/asm/tree/ClassNode;", Hooks.MIXIN_CLASS),
            MethodHookPatch.atStart("handlesClass", "(Lorg/objectweb/asm/Type;ZLjava/lang/String;)Ljava/util/EnumSet;", Hooks.MIXIN_VOTE))),
        Map.entry("cpw/mods/modlauncher/ClassTransformer", List.of(
            new MethodHookPatch("transform", "([BLjava/lang/String;Ljava/lang/String;)[B", Hooks.TRANSFORM, Hooks.TRANSFORMED))),
        Map.entry("org/spongepowered/asm/util/Bytecode", List.of(new OpcodeNamesPatch())));

    private LoaderPatches() {
    }

    static void registerHooks() {
        // the shared ones are enough here
    }
}
