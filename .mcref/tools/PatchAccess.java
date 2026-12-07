import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Makes the Fabric-transitive-AW members accessible so plain javac can compile against the jar. */
public class PatchAccess {

    record Member(String name, String desc) {}

    static final Map<String, Set<Member>> METHODS = Map.of(
            "net/minecraft/client/gui/screens/MenuScreens", Set.of(new Member("register", "(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/client/gui/screens/MenuScreens$ScreenConstructor;)V")),
            "net/minecraft/world/inventory/MenuType", Set.of(new Member("<init>", "(Lnet/minecraft/world/inventory/MenuType$MenuSupplier;Lnet/minecraft/world/flag/FeatureFlagSet;)V"))
    );
    static final Set<String> CLASSES = Set.of(
            "net/minecraft/client/gui/screens/MenuScreens$ScreenConstructor",
            "net/minecraft/world/item/CreativeModeTab$Output",
            "net/minecraft/world/item/CreativeModeTab$DisplayItemsGenerator",
            "net/minecraft/world/item/CreativeModeTab$ItemDisplayParameters",
            "net/minecraft/world/inventory/MenuType$MenuSupplier");

    static final Set<String> OUTER = Set.of(
            "net/minecraft/client/gui/screens/MenuScreens",
            "net/minecraft/world/item/CreativeModeTab");

    public static void main(String[] args) throws Exception {
        Path in = Path.of(args[0]);
        Path out = Path.of(args[1]);
        try (ZipFile zip = new ZipFile(in.toFile()); ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(out))) {
            for (Enumeration<? extends ZipEntry> e = zip.entries(); e.hasMoreElements(); ) {
                ZipEntry entry = e.nextElement();
                byte[] data = zip.getInputStream(entry).readAllBytes();
                if (entry.getName().endsWith(".class")) {
                    ClassReader cr = new ClassReader(data);
                    ClassNode node = new ClassNode();
                    cr.accept(node, 0);
                    boolean changed = OUTER.contains(node.name);
                    if (CLASSES.contains(node.name)) { node.access &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED); node.access |= Opcodes.ACC_PUBLIC; changed = true; }
                    Set<Member> members = METHODS.get(node.name);
                    if (members != null) {
                        for (MethodNode m : node.methods) {
                            if (members.contains(new Member(m.name, m.desc))) { m.access &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED); m.access |= Opcodes.ACC_PUBLIC; changed = true; }
                        }
                    }
                    if (changed) {
                        ClassWriter cw = new ClassWriter(0);
                        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
                            @Override
                            public void visitInnerClass(String name, String outerName, String innerName, int access) {
                                if (CLASSES.contains(name)) {
                                    access &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                                    access |= Opcodes.ACC_PUBLIC;
                                }
                                super.visitInnerClass(name, outerName, innerName, access);
                            }
                        };
                        node.accept(cv);
                        data = cw.toByteArray();
                    }
                }
                ZipEntry copy = new ZipEntry(entry.getName());
                zos.putNextEntry(copy);
                zos.write(data);
                zos.closeEntry();
            }
        }
        System.out.println("patched " + out);
    }
}
