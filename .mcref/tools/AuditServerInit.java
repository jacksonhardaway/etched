import org.objectweb.asm.*;

import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Flags client types referenced from parts of a class that are resolved on class load (fields, hierarchy, static init). */
public class AuditServerInit {

    static boolean client(String t) {
        return t != null && (t.startsWith("net/minecraft/client/") || t.startsWith("gg/moonflower/etched/client/"));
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
                ClassReader cr = new ClassReader(data);
                String superName = cr.getSuperName();
                if (client(superName)) refs.add("super " + superName);
                for (String itf : cr.getInterfaces()) if (client(itf)) refs.add("implements " + itf);

                cr.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public FieldVisitor visitField(int access, String fname, String desc, String sig, Object value) {
                        if (client(Type.getType(desc).getInternalName())) refs.add("field " + fname + " : " + desc);
                        return null;
                    }

                    @Override
                    public MethodVisitor visitMethod(int access, String mname, String mdesc, String sig, String[] ex) {
                        if (!mname.equals("<clinit>")) return null;
                        return new MethodVisitor(Opcodes.ASM9) {
                            void t(String type) { if (client(type)) refs.add("static-init -> " + type); }

                            @Override
                            public void visitTypeInsn(int opcode, String type) { t(type); }

                            @Override
                            public void visitFieldInsn(int opcode, String owner, String fname, String desc) { t(owner); }

                            @Override
                            public void visitMethodInsn(int opcode, String owner, String fname, String mdesc, boolean itf) { t(owner); }

                            @Override
                            public void visitLdcInsn(Object value) { }
                        };
                    }
                }, 0);

                if (!refs.isEmpty()) offenders.put(name, refs);
            }
        }
        if (offenders.isEmpty()) {
            System.out.println("OK: no client types resolved at class-load time outside client packages");
        } else {
            offenders.forEach((k, v) -> {
                System.out.println(k);
                v.forEach(r -> System.out.println("    " + r));
            });
        }
    }
}
