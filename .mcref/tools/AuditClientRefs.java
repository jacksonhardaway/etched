import org.objectweb.asm.*;

import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Lists references to net/minecraft/client/** from classes loaded on a dedicated server. */
public class AuditClientRefs {

    static void checkDesc(Set<String> refs, String desc) {
        if (desc == null) return;
        int i = 0;
        while ((i = desc.indexOf("Lnet/minecraft/client/", i)) >= 0) {
            int end = desc.indexOf(';', i);
            if (end < 0) break;
            refs.add(desc.substring(i + 1, end));
            i = end;
        }
    }

    public static void main(String[] args) throws Exception {
        Path jar = Path.of(args[0]);
        Map<String, Set<String>> offenders = new TreeMap<>();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (Enumeration<? extends ZipEntry> e = zip.entries(); e.hasMoreElements(); ) {
                ZipEntry entry = e.nextElement();
                String name = entry.getName();
                if (!name.endsWith(".class")) continue;
                if (name.startsWith("gg/moonflower/etched/client/")) continue;
                if (name.startsWith("gg/moonflower/etched/core/mixin/client/")) continue;
                if (name.startsWith("javazoom/")) continue;

                byte[] data = zip.getInputStream(entry).readAllBytes();
                Set<String> refs = new TreeSet<>();
                new ClassReader(data).accept(new ClassVisitor(Opcodes.ASM9) {
                    void check(String type) {
                        if (type != null && type.startsWith("net/minecraft/client/")) refs.add(type);
                    }

                    @Override
                    public void visit(int version, int access, String cname, String sig, String superName, String[] interfaces) {
                        check(superName);
                        if (interfaces != null) for (String i : interfaces) check(i);
                    }

                    @Override
                    public void visitOuterClass(String owner, String mname, String desc) { check(owner); }

                    @Override
                    public void visitInnerClass(String cname, String outer, String inner, int access) { check(outer); }

                    @Override
                    public FieldVisitor visitField(int access, String fname, String desc, String sig, Object value) {
                        checkDesc(refs, desc);
                        checkDesc(refs, sig);
                        return null;
                    }

                    @Override
                    public MethodVisitor visitMethod(int access, String mname, String desc, String sig, String[] ex) {
                        checkDesc(refs, desc);
                        if (ex != null) for (String t : ex) check(t);
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override public void visitFieldInsn(int op, String owner, String n, String d) { check(owner); checkDesc(refs, d); }
                            @Override public void visitMethodInsn(int op, String owner, String n, String d, boolean itf) { check(owner); checkDesc(refs, d); }
                            @Override public void visitTypeInsn(int op, String type) { check(type); }
                            @Override public void visitLocalVariable(String n, String d, String s, Label a, Label b, int i) { checkDesc(refs, d); }
                            @Override public void visitTryCatchBlock(Label a, Label b, Label h, String type) { check(type); }
                        };
                    }
                }, 0);
                if (!refs.isEmpty()) offenders.put(name, refs);
            }
        }
        for (var entry : offenders.entrySet()) {
            System.out.println(entry.getKey());
            for (String r : entry.getValue()) System.out.println("    " + r);
        }
        System.out.println("TOTAL FILES WITH CLIENT REFS: " + offenders.size());
    }
}
