package dev.swiftboot.agent;

import static dev.swiftboot.TestUtil.check;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.util.CheckClassAdapter;

/** Every single patch must fit the class of this Forge version and leave valid code. In the game a patch that doesn't fit is only skipped. */
public final class PatchesTest {
    private PatchesTest() {
    }

    public static void main(String[] args) throws IOException {
        Hooks.register(Hooks.CONCURRENT_MAPS, argument -> argument);
        Hooks.register(Hooks.OPEN_ZIP, argument -> argument);
        Hooks.put(Hooks.MAY_EXIST, (Predicate<Object>) path -> true);
        for (String hook : List.of(Hooks.RESOURCE_INDEX, Hooks.CONSTRUCTION_ORDER)) {
            Hooks.put(hook, (BiFunction<Object, Object, Object>) (first, second) -> first);
        }
        int patches = 0;
        for (Map.Entry<String, List<Patch>> entry : LoaderPatches.ALL.entrySet()) {
            ClassNode node = read(entry.getKey());
            for (Patch patch : entry.getValue()) {
                check(patch.apply(node), patch.getClass().getSimpleName() + " does not fit " + entry.getKey());
                patches++;
            }
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            StringWriter problems = new StringWriter();
            CheckClassAdapter.verify(new ClassReader(writer.toByteArray()), PatchesTest.class.getClassLoader(), false, new PrintWriter(problems));
            check(problems.toString().isEmpty(), entry.getKey() + " is invalid after patching:\n" + problems);
        }
        System.out.println("OK: " + patches + " patches fit " + LoaderPatches.ALL.size() + " classes");
    }

    private static ClassNode read(String name) throws IOException {
        try (InputStream input = ClassLoader.getSystemResourceAsStream(name + ".class")) {
            check(input != null, name + " not found");
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }
}
