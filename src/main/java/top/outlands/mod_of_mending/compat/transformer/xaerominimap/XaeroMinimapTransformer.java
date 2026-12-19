package top.outlands.mod_of_mending.compat.transformer.xaerominimap;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import top.outlands.foundation.IExplicitTransformer;
import top.outlands.mod_of_mending.helper.Bytecode;

public final class XaeroMinimapTransformer implements IExplicitTransformer {
    @Override
    public byte[] transform(byte[] bytes) {
        return Bytecode.edit(bytes, node -> {
            for (var method : node.methods) {
                if (method.name.equals("transformNode") && method.desc.equals("(Lorg/objectweb/asm/tree/ClassNode;Z)V")) {
                    addOverlayName(method);
                }
            }
        });
    }

    private static void addOverlayName(MethodNode method) {
        // Outlands ships GuiIngameForge with SRG names. Keep Xaero's MCP and Notch checks
        // and branch to the same (F)V descriptor check on an SRG match.
        for (var insn : method.instructions) {
            if (insn instanceof LdcInsnNode ldc && "func_175180_a".equals(ldc.cst)) return;
            if (!(insn instanceof FieldInsnNode field) || !field.owner.equals("org/objectweb/asm/tree/MethodNode")
                    || !field.name.equals("name") || !(field.getPrevious() instanceof VarInsnNode load)
                    || !(field.getNext() instanceof VarInsnNode expected)
                    || !(expected.getNext() instanceof MethodInsnNode equals) || !equals.name.equals("equals")
                    || !(equals.getNext() instanceof JumpInsnNode match) || match.getOpcode() != Opcodes.IFNE) continue;

            var check = new InsnList();
            check.add(new VarInsnNode(Opcodes.ALOAD, load.var));
            check.add(new FieldInsnNode(Opcodes.GETFIELD, field.owner, field.name, field.desc));
            check.add(new LdcInsnNode("func_175180_a"));
            check.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z"));
            check.add(new JumpInsnNode(Opcodes.IFNE, match.label));
            method.instructions.insertBefore(load, check);
            return;
        }
    }
}
