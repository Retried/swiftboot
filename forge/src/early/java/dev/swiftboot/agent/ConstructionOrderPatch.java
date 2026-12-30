package dev.swiftboot.agent;

import static org.objectweb.asm.Opcodes.*;

import org.objectweb.asm.tree.*;

/** While mods are constructed, each one's task goes to an executor that waits for the mods it requires. */
final class ConstructionOrderPatch implements Patch {
    private static final String STAGE = "Lnet/minecraftforge/fml/ModLoadingStage;";
    private static final String MOD_INFO = "Lnet/minecraftforge/forgespi/language/IModInfo;";
    private static final String EXECUTOR = "java/util/concurrent/Executor";
    // first local variable of the static method
    private static final int MOD = 0;

    @Override
    public boolean apply(ClassNode node) {
        // the executor is the last argument
        int tasks = 4;
        MethodNode start = method(node, "Lnet/minecraftforge/fml/loading/progress/ProgressMeter;");
        if (start == null) {
            // Forge 1.19.2 doesn't show the progress
            tasks = 3;
            start = method(node, "");
        }
        if (start == null || !Hooks.isRegistered(Hooks.CONSTRUCTION_ORDER) || !HookCode.hasField(node, "modLoadingStage", STAGE)
            || !HookCode.hasField(node, "modInfo", MOD_INFO)) {
            return false;
        }
        int info = start.maxLocals++;
        LabelNode proceed = new LabelNode();
        InsnList code = new InsnList();
        code.add(new VarInsnNode(ALOAD, MOD));
        code.add(new FieldInsnNode(GETFIELD, node.name, "modLoadingStage", STAGE));
        code.add(new FieldInsnNode(GETSTATIC, "net/minecraftforge/fml/ModLoadingStage", "CONSTRUCT", STAGE));
        code.add(new JumpInsnNode(IF_ACMPNE, proceed));
        code.add(new VarInsnNode(ALOAD, MOD));
        code.add(new FieldInsnNode(GETFIELD, node.name, "modInfo", MOD_INFO));
        code.add(new VarInsnNode(ASTORE, info));
        code.add(new VarInsnNode(ALOAD, tasks));
        code.add(HookCode.replace(Hooks.CONSTRUCTION_ORDER, info, EXECUTOR));
        code.add(new VarInsnNode(ASTORE, tasks));
        code.add(proceed);
        code.add(new FrameNode(F_SAME, 0, null, 0, null));
        start.instructions.insert(code);
        return true;
    }

    private static MethodNode method(ClassNode node, String progress) {
        return HookCode.method(node, "buildTransitionHandler", "(L" + node.name + ";Lnet/minecraftforge/fml/IModStateTransition$EventGenerator;"
            + progress + "Ljava/util/function/BiFunction;L" + EXECUTOR + ";)Ljava/util/concurrent/CompletableFuture;");
    }
}
