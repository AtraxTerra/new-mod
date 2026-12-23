import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Checks the targets of compiled mixins against the bytecode of the game:
 * target classes, injected methods, @At instructions with their ordinals, shadowed members, accessors and overwrites.
 * Usage: MixinAudit classesDir jar...
 */
public class MixinAudit {
    static final Map<String, ClassNode> CACHE = new HashMap<>();
    static final List<ZipFile> JARS = new ArrayList<>();
    static int problems;

    static ClassNode load(String name) {
        return CACHE.computeIfAbsent(name, n -> {
            try {
                for (ZipFile jar : JARS) {
                    ZipEntry e = jar.getEntry(n + ".class");
                    if (e != null) { ClassNode c = new ClassNode(); new ClassReader(jar.getInputStream(e)).accept(c, 0); return c; }
                }
                InputStream in = ClassLoader.getSystemResourceAsStream(n + ".class");
                if (in != null) { ClassNode c = new ClassNode(); new ClassReader(in).accept(c, 0); return c; }
            } catch (IOException ex) { throw new UncheckedIOException(ex); }
            return null;
        });
    }

    static Object value(AnnotationNode a, String key) {
        if (a == null || a.values == null) return null;
        for (int i = 0; i < a.values.size(); i += 2) if (a.values.get(i).equals(key)) return a.values.get(i + 1);
        return null;
    }
    static List<AnnotationNode> annotations(List<AnnotationNode> a, List<AnnotationNode> b) {
        List<AnnotationNode> l = new ArrayList<>(); if (a != null) l.addAll(a); if (b != null) l.addAll(b); return l;
    }
    static AnnotationNode find(List<AnnotationNode> l, String name) {
        for (AnnotationNode a : l) if (a.desc.endsWith("/" + name + ";")) return a; return null;
    }
    static List<?> list(Object o) { return o == null ? List.of() : o instanceof List<?> l ? l : List.of(o); }
    static void report(String mixin, String text) { problems++; System.out.println(mixin.replace("dev/ryanhcode/sable/", "") + "  " + text); }

    static MethodNode method(ClassNode c, String name, String desc, boolean up) {
        for (ClassNode k = c; k != null; k = up && k.superName != null ? load(k.superName) : null)
            for (MethodNode m : k.methods) if (m.name.equals(name) && (desc == null || m.desc.equals(desc))) return m;
        return null;
    }

    static final Set<String> INJECTORS = Set.of("Inject", "Redirect", "ModifyArg", "ModifyArgs", "ModifyVariable", "ModifyConstant", "WrapOperation", "WrapWithCondition", "ModifyExpressionValue", "ModifyReturnValue", "ModifyReceiver", "WrapMethod");

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        for (int i = 1; i < args.length; i++) JARS.add(new ZipFile(args[i]));
        List<Path> files; try (var s = Files.walk(root)) { files = s.filter(p -> p.toString().endsWith(".class")).sorted().toList(); }
        int mixins = 0;
        for (Path p : files) {
            ClassNode c = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(c, 0);
            AnnotationNode mixin = find(annotations(c.visibleAnnotations, c.invisibleAnnotations), "Mixin");
            if (mixin == null) continue;
            mixins++;
            List<String> targets = new ArrayList<>();
            for (Object o : list(value(mixin, "value"))) targets.add(((Type) o).getInternalName());
            for (Object o : list(value(mixin, "targets"))) targets.add(((String) o).replace('.', '/'));
            for (String t : targets) {
                ClassNode target = load(t);
                if (target == null) { report(c.name, "no target class " + t); continue; }
                check(c, target);
            }
        }
        System.out.println(mixins + " mixins, " + problems + " problems");
    }

    static void check(ClassNode c, ClassNode target) {
        if ((c.access & Opcodes.ACC_INTERFACE) == 0 && c.superName != null && !c.superName.equals("java/lang/Object")) {
            boolean ok = false;
            for (ClassNode k = target; k != null; k = k.superName == null ? null : load(k.superName)) ok |= k.name.equals(c.superName);
            if (!ok) report(c.name, "super class " + c.superName + " is not above " + target.name);
        }
        for (FieldNode f : c.fields) {
            if (find(annotations(f.visibleAnnotations, f.invisibleAnnotations), "Shadow") == null) continue;
            boolean ok = false; String near = "";
            for (FieldNode g : target.fields) { if (g.name.equals(f.name)) { near = g.desc; ok |= g.desc.equals(f.desc) && (g.access & 8) == (f.access & 8); } }
            if (!ok) report(c.name, "shadow field " + f.name + " " + f.desc + (near.isEmpty() ? " missing" : " differs: " + near));
            boolean isFinal = target.fields.stream().anyMatch(g -> g.name.equals(f.name) && (g.access & Opcodes.ACC_FINAL) != 0);
            boolean mutable = find(annotations(f.visibleAnnotations, f.invisibleAnnotations), "Mutable") != null;
            boolean written = c.methods.stream().flatMap(m -> Arrays.stream(m.instructions.toArray())).anyMatch(i -> i instanceof FieldInsnNode n && n.name.equals(f.name) && n.owner.equals(c.name) && (n.getOpcode() == Opcodes.PUTFIELD || n.getOpcode() == Opcodes.PUTSTATIC));
            if (isFinal && written && !mutable) report(c.name, "shadow field " + f.name + " is written but final in " + target.name);
        }
        for (MethodNode m : c.methods) {
            List<AnnotationNode> as = annotations(m.visibleAnnotations, m.invisibleAnnotations);
            if (find(as, "Shadow") != null || find(as, "Overwrite") != null) {
                MethodNode g = method(target, m.name, m.desc, false);
                if (g == null) report(c.name, "shadow/overwrite method " + m.name + m.desc + " missing");
                else if ((g.access & 8) != (m.access & 8)) report(c.name, "static differs for " + m.name);
            }
            AnnotationNode inv = find(as, "Invoker"), acc = find(as, "Accessor");
            if (inv != null) {
                String n = (String) value(inv, "value");
                if (n == null || n.isEmpty()) { n = m.name.replaceFirst("^.*\\$", "").replaceFirst("^(call|invoke)", ""); n = Character.toLowerCase(n.charAt(0)) + n.substring(1); }
                String d = m.desc;
                if (n.equals("<init>")) d = d.substring(0, d.indexOf(')') + 1) + "V";
                if (method(target, n, d, false) == null) report(c.name, "invoker " + n + d + " missing");
            }
            if (acc != null) {
                String n = (String) value(acc, "value");
                if (n == null || n.isEmpty()) { n = m.name.replaceFirst("^.*\\$", "").replaceFirst("^(get|set|is)", ""); n = Character.toLowerCase(n.charAt(0)) + n.substring(1); }
                Type t = Type.getReturnType(m.desc); if (t == Type.VOID_TYPE) t = Type.getArgumentTypes(m.desc)[0];
                boolean ok = false; for (FieldNode f : target.fields) ok |= f.name.equals(n) && f.desc.equals(t.getDescriptor());
                if (!ok) report(c.name, "accessor " + n + " " + t.getDescriptor() + " missing");
            }
            for (AnnotationNode a : as) {
                String kind = a.desc.substring(a.desc.lastIndexOf('/') + 1, a.desc.length() - 1);
                if (INJECTORS.contains(kind)) injector(c, target, m, a, kind);
            }
        }
    }

    static void injector(ClassNode c, ClassNode target, MethodNode handler, AnnotationNode a, String kind) {
        Object require = value(a, "require");
        for (Object sel : list(value(a, "method"))) {
            String s = (String) sel; List<MethodNode> found = new ArrayList<>();
            if (s.startsWith("L") && s.indexOf(';') > 0 && s.indexOf(';') < (s.indexOf('(') < 0 ? s.length() : s.indexOf('('))) s = s.substring(s.indexOf(';') + 1);
            String name = s.contains("(") ? s.substring(0, s.indexOf('(')) : s, desc = s.contains("(") ? s.substring(s.indexOf('(')) : null;
            boolean many = name.endsWith("*"); String prefix = many ? name.substring(0, name.length() - 1) : name;
            for (MethodNode m : target.methods)
                if ((many ? m.name.startsWith(prefix) : m.name.equals(name)) && (desc == null || m.desc.equals(desc)) && (many || desc != null || (m.access & Opcodes.ACC_BRIDGE) == 0)) found.add(m);
            if (found.isEmpty()) {
                StringBuilder near = new StringBuilder();
                for (MethodNode m : target.methods) if (m.name.equals(name)) near.append(" ").append(m.desc);
                report(c.name, handler.name + " @" + kind + ": no method " + s + " in " + target.name + (near.isEmpty() ? "" : " but" + near)); continue;
            }
            if (!many && found.size() > 1 && desc == null) report(c.name, handler.name + " @" + kind + ": " + found.size() + " methods named " + name);
            if (!many) for (MethodNode m : found) if ((m.access & 8) != 0 && (handler.access & 8) == 0) report(c.name, handler.name + ": must be static for " + m.name);
            if (!many) signature(c, handler, a, kind, found.get(0), target);
            for (Object at : list(value(a, "at"))) at(c, handler, kind, (AnnotationNode) at, found, s, require);
        }
    }

    /** Arguments captured by @Inject must be the first ones of the target. */
    static void signature(ClassNode c, MethodNode h, AnnotationNode a, String kind, MethodNode target, ClassNode owner) {
        Type[] args = Type.getArgumentTypes(h.desc), wanted = Type.getArgumentTypes(target.desc);
        if (kind.equals("Inject")) {
            int ci = 0; while (ci < args.length && !args[ci].getClassName().contains("CallbackInfo")) ci++;
            if (ci == args.length) { report(c.name, h.name + ": no callback"); return; }
            boolean returns = Type.getReturnType(target.desc) != Type.VOID_TYPE;
            if (returns != args[ci].getClassName().endsWith("Returnable")) report(c.name, h.name + ": wrong callback for " + target.name + target.desc);
            boolean ok = ci == 0 || ci == wanted.length; for (int i = 0; ok && i < ci; i++) ok = args[i].equals(wanted[i]);
            if (!ok) report(c.name, h.name + ": arguments " + h.desc + " for " + target.name + target.desc);
        } else if (kind.equals("WrapMethod")) {
            boolean ok = args.length > wanted.length; for (int i = 0; ok && i < wanted.length; i++) ok = args[i].equals(wanted[i]);
            if (!ok || !Type.getReturnType(h.desc).equals(Type.getReturnType(target.desc))) report(c.name, h.name + ": arguments " + h.desc + " for " + target.desc);
        } else if (kind.equals("ModifyReturnValue") && !Type.getReturnType(h.desc).equals(Type.getReturnType(target.desc))) report(c.name, h.name + ": returns " + Type.getReturnType(h.desc) + " for " + target.desc);
    }

    static void at(ClassNode c, MethodNode h, String kind, AnnotationNode at, List<MethodNode> methods, String sel, Object require) {
        String type = (String) value(at, "value"), t = (String) value(at, "target"); Integer ordinal = (Integer) value(at, "ordinal");
        if (type == null || t == null || t.isEmpty()) return;
        int count = 0; String near = ""; AbstractInsnNode first = null;
        String member = t.startsWith("L") && t.contains(";") ? t.substring(t.indexOf(';') + 1) : t, own = t.startsWith("L") && t.contains(";") ? t.substring(1, t.indexOf(';')) : null;
        if (type.equals("NEW")) { own = null; }
        for (MethodNode m : methods) for (AbstractInsnNode i : m.instructions) {
            if (type.startsWith("INVOKE") && i instanceof MethodInsnNode k) {
                String n = member.contains("(") ? member.substring(0, member.indexOf('(')) : member, d = member.contains("(") ? member.substring(member.indexOf('(')) : null;
                if (k.name.equals(n)) {
                    if ((own == null || k.owner.equals(own)) && (d == null || k.desc.equals(d))) { count++; if (first == null) first = i; }
                    else near = " near: L" + k.owner + ";" + k.name + k.desc;
                }
            } else if (type.equals("FIELD") && i instanceof FieldInsnNode k) {
                String n = member.contains(":") ? member.substring(0, member.indexOf(':')) : member, d = member.contains(":") ? member.substring(member.indexOf(':') + 1) : null;
                if (k.name.equals(n)) { if ((own == null || k.owner.equals(own)) && (d == null || k.desc.equals(d))) { count++; if (first == null) first = i; } else near = " near: L" + k.owner + ";" + k.name + ":" + k.desc; }
            } else if (type.equals("NEW") && i instanceof TypeInsnNode k && k.getOpcode() == Opcodes.NEW) {
                String n = t.contains(")") ? t.substring(t.lastIndexOf(')') + 1) : t; n = n.startsWith("L") ? n.substring(1).replace(";", "") : n;
                if (n.replace(";", "").equals(k.desc)) count++;
            }
        }
        if (!type.startsWith("INVOKE") && !type.equals("FIELD") && !type.equals("NEW")) return;
        if (count == 0) { report(c.name, h.name + " @" + kind + ": nothing matches " + t + " in " + sel + near); return; }
        if (ordinal != null && ordinal >= count) report(c.name, h.name + " @" + kind + ": ordinal " + ordinal + " of " + count + " for " + t + " in " + sel);
        if (first != null && (kind.equals("Redirect") || kind.equals("WrapOperation"))) {
            List<Type> want = new ArrayList<>(); Type ret;
            if (first instanceof MethodInsnNode k) {
                if (k.getOpcode() != Opcodes.INVOKESTATIC && !k.name.equals("<init>")) want.add(Type.getObjectType(k.owner));
                want.addAll(List.of(Type.getArgumentTypes(k.desc))); ret = Type.getReturnType(k.desc);
            } else if (first instanceof FieldInsnNode k) {
                if (k.getOpcode() == Opcodes.GETFIELD || k.getOpcode() == Opcodes.PUTFIELD) want.add(Type.getObjectType(k.owner));
                boolean put = k.getOpcode() == Opcodes.PUTFIELD || k.getOpcode() == Opcodes.PUTSTATIC; if (put) want.add(Type.getType(k.desc)); ret = put ? Type.VOID_TYPE : Type.getType(k.desc);
            } else return;
            Type[] args = Type.getArgumentTypes(h.desc); boolean ok = args.length >= want.size();
            for (int i = 0; ok && i < want.size(); i++) ok = args[i].equals(want.get(i)) || i == 0 && args[i].getSort() == Type.OBJECT;
            if (!ok || !Type.getReturnType(h.desc).equals(ret) && !"<init>".equals(first instanceof MethodInsnNode k ? k.name : "")) report(c.name, h.name + " @" + kind + ": arguments " + h.desc + " for " + t);
        }
    }
}
