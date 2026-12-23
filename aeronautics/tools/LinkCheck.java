import java.lang.classfile.*;
import java.lang.classfile.constantpool.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarFile;

/**
 * Lists the classes, methods and fields of a package which a jar uses and other jars don't have.
 * java LinkCheck.java <package prefix with slashes> <jar to check> <library jars...>
 */
public class LinkCheck {
    record C(String sup, List<String> itfs, Set<String> members) {}

    static final Map<String, C> LIB = new HashMap<>();

    public static void main(String[] a) throws Exception {
        for (int i = 2; i < a.length; i++) try (var j = new JarFile(a[i])) {
            for (var e : Collections.list(j.entries())) {
                if (!e.getName().endsWith(".class") || e.getName().startsWith("META-INF")) continue;
                var m = ClassFile.of().parse(j.getInputStream(e).readAllBytes());
                var s = new HashSet<String>();
                m.methods().forEach(x -> s.add(x.methodName().stringValue() + x.methodType().stringValue()));
                m.fields().forEach(x -> s.add(x.fieldName().stringValue() + ":" + x.fieldType().stringValue()));
                LIB.putIfAbsent(m.thisClass().asInternalName(), new C(m.superclass().map(ClassEntry::asInternalName).orElse(null), m.interfaces().stream().map(ClassEntry::asInternalName).toList(), s));
            }
        }
        var bad = new TreeMap<String, Set<String>>();
        try (var j = new JarFile(a[1])) {
            for (var e : Collections.list(j.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                var m = ClassFile.of().parse(j.getInputStream(e).readAllBytes());
                for (var p : m.constantPool()) {
                    String owner, member = null;
                    if (p instanceof MemberRefEntry r) {
                        owner = r.owner().asInternalName();
                        member = r.name().stringValue() + (p instanceof FieldRefEntry ? ":" : "") + r.type().stringValue();
                    } else if (p instanceof ClassEntry c) owner = c.asInternalName();
                    else continue;
                    while (owner.startsWith("[")) owner = owner.substring(1);
                    if (owner.startsWith("L")) owner = owner.substring(1, owner.length() - 1);
                    if (!owner.startsWith(a[0])) continue;
                    if (!LIB.containsKey(owner)) bad.computeIfAbsent("class " + owner, k -> new TreeSet<>()).add(m.thisClass().asInternalName());
                    else if (member != null && has(owner, member) == 0) bad.computeIfAbsent(owner + " " + member, k -> new TreeSet<>()).add(m.thisClass().asInternalName());
                }
            }
        }
        bad.forEach((k, v) -> System.out.println(k + "\n    " + v));
        System.out.println(bad.size() + " missing");
    }

    /** 1 found, 0 missing, 2 unknown because a parent isn't in the libraries */
    static int has(String o, String m) {
        if (o == null || o.equals("java/lang/Object")) return 0;
        var c = LIB.get(o);
        if (c == null) return 2;
        if (c.members.contains(m)) return 1;
        int r = has(c.sup, m);
        for (var i : c.itfs) if (r == 0) r = has(i, m);
        return r;
    }
}
