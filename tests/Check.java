// Helper for all tests and scripts. Do not edit.
// The tests find your classes, fields and methods with reflection
// (for example "com.campus.hr.model.FullTimeEmployee"), so every test compiles
// even before you create the class. Some checks also read your source code
// (without comments), for example to find super(...) or @Override.
public class Check {
    // One check. Return null when it passes, or a short reason when it fails.
    interface Body {
        String run() throws Exception;
    }

    // Code that prints something (used by captureOut).
    interface Code {
        void run() throws Exception;
    }

    static int checks = 0;
    static int passed = 0;

    static void check(String name, boolean ok, String detail) {
        checks++;
        if (ok) {
            passed++;
            System.out.println("[x] " + name);
        } else {
            System.out.println("[ ] " + name + (detail == null ? "" : " - " + detail));
        }
    }

    // Runs one check. An exception is a failed check, not a crash.
    static void test(String name, Body body) {
        String detail = result(body);
        check(name, detail == null, detail);
    }

    // Runs a check body and returns null (pass) or the reason (fail). Prints nothing.
    static String result(Body body) {
        try {
            return body.run();
        } catch (Throwable e) {
            return reason(e);
        }
    }

    static String reason(Throwable e) {
        while ((e instanceof java.lang.reflect.InvocationTargetException
                || e.getClass() == RuntimeException.class && e.getCause() != null)
                && e.getCause() != null) {
            e = e.getCause();
        }
        if (e.getClass() == RuntimeException.class) {
            return e.getMessage();
        }
        return "threw " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
    }

    // Returns null when equal, or "expected X, got Y".
    static String same(Object expected, Object got) {
        boolean ok = expected == null ? got == null : expected.equals(got);
        return ok ? null : "expected " + show(expected) + ", got " + show(got);
    }

    // Doubles are compared with a tolerance of 0.001.
    static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    // Returns null when the number is near the expected double, or "expected X, got Y".
    static String sameDouble(double expected, Object got) {
        if (got instanceof Number && near(expected, ((Number) got).doubleValue())) {
            return null;
        }
        return "expected " + expected + ", got " + show(got);
    }

    static String show(Object o) {
        return o instanceof String ? "\"" + o + "\"" : String.valueOf(o);
    }

    // ---------- classes and members (reflection) ----------

    // Loads a class by its full name, or returns null when it is not there.
    static Class<?> loadClass(String fullName) {
        try {
            return Class.forName(fullName, false, Check.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }

    // Loads a class by its full name, or fails with a clear reason.
    static Class<?> need(String fullName) {
        Class<?> c = loadClass(fullName);
        if (c == null) {
            String simple = fullName.substring(fullName.lastIndexOf('.') + 1);
            throw new RuntimeException("class " + simple + " not found");
        }
        return c;
    }

    // The superclass of a class ("extends ..."). Every class without extends has Object.
    static Class<?> superOf(Class<?> c) {
        return c.getSuperclass();
    }

    // Returns null when c extends parent, or a short reason.
    static String extendsCheck(Class<?> c, Class<?> parent) {
        Class<?> s = superOf(c);
        if (s == parent) return null;
        if (s == Object.class) {
            return c.getSimpleName() + " has no extends - write: extends " + parent.getSimpleName();
        }
        return "expected superclass " + parent.getSimpleName() + ", got " + (s == null ? "none" : s.getSimpleName());
    }

    static java.lang.reflect.Field field(Class<?> c, String name) {
        try {
            return c.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    // A method declared in THIS class (not one that it only inherits), or null.
    static java.lang.reflect.Method method(Class<?> c, String name, Class<?>... types) {
        try {
            return c.getDeclaredMethod(name, types);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    // A method declared in this class or inherited from a parent, or null.
    static java.lang.reflect.Method anyMethod(Class<?> c, String name, Class<?>... types) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            java.lang.reflect.Method m = method(k, name, types);
            if (m != null) return m;
        }
        return null;
    }

    static java.lang.reflect.Constructor<?> constructor(Class<?> c, Class<?>... types) {
        try {
            return c.getDeclaredConstructor(types);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    static boolean isPublic(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isPublic(m.getModifiers());
    }

    static boolean isPrivate(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isPrivate(m.getModifiers());
    }

    static boolean isProtected(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isProtected(m.getModifiers());
    }

    static boolean isStatic(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isStatic(m.getModifiers());
    }

    // "it has no access keyword", "it is private" ...
    static String accessOf(int modifiers) {
        if (java.lang.reflect.Modifier.isPrivate(modifiers)) return "it is private";
        if (java.lang.reflect.Modifier.isProtected(modifiers)) return "it is protected";
        if (java.lang.reflect.Modifier.isPublic(modifiers)) return "it is public";
        return "it has no access keyword";
    }

    // "monthlyPay(int, double)"
    static String signature(String name, Class<?>... types) {
        String list = "";
        for (int i = 0; i < types.length; i++) {
            list += (i > 0 ? ", " : "") + types[i].getSimpleName();
        }
        return name + "(" + list + ")";
    }

    // Creates an object with a constructor that may not be public.
    static Object construct(Class<?> c, Class<?>[] types, Object... args) throws Exception {
        java.lang.reflect.Constructor<?> k = constructor(c, types);
        if (k == null) {
            throw new RuntimeException("constructor " + signature(c.getSimpleName(), types) + " not found");
        }
        k.setAccessible(true);
        return k.newInstance(args);
    }

    // Calls a method (declared or inherited) that may not be public.
    static Object call(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        java.lang.reflect.Method m = anyMethod(target.getClass(), name, types);
        if (m == null) {
            throw new RuntimeException("method " + signature(name, types) + " not found");
        }
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    // Calls a method that has no parameters.
    static Object call(Object target, String name) throws Exception {
        return call(target, name, new Class<?>[0]);
    }

    // ---------- files and source code ----------

    static boolean exists(String path) {
        return java.nio.file.Files.isRegularFile(java.nio.file.Paths.get(path));
    }

    // Source code of a file without comments. Line breaks are kept, so line numbers stay the same.
    // Text inside "..." is also blanked, so a word in a string is not seen as code.
    static String sourceOf(String path) {
        String text;
        try {
            text = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)), "UTF-8");
        } catch (java.io.IOException e) {
            return "";
        }
        text = text.replace("\r\n", "\n");
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?s)/\\*.*?\\*/|//[^\n]*|\"(?:\\\\.|[^\"\\\\\n])*\"").matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String g = m.group();
            String blank = g.startsWith("\"") ? "\"" + g.substring(1, g.length() - 1).replaceAll(".", " ") + "\""
                                              : g.replaceAll("[^\n]", " ");
            m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(blank));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // The line number (from 1) of a position in a text.
    static int lineAt(String text, int index) {
        int line = 1;
        for (int i = 0; i < index && i < text.length(); i++) {
            if (text.charAt(i) == '\n') line++;
        }
        return line;
    }

    // The line number of the first match of a regex in the source, or 0.
    static int findLine(String path, String regex) {
        String src = sourceOf(path);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(src);
        return m.find() ? lineAt(src, m.start()) : 0;
    }

    // True when the source (without comments and spaces) contains the text.
    static boolean sourceHas(String path, String text) {
        return sourceOf(path).replaceAll("\\s+", "").contains(text.replaceAll("\\s+", ""));
    }

    // Returns null when every constructor of the class starts with super(...), or a short reason.
    static String constructorsStartWithSuper(String path, String className) {
        if (!exists(path)) return className + ".java not found";
        String src = sourceOf(path);
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?<![\\w.])(?<!new\\s)" + className + "\\s*\\([^)]*\\)\\s*\\{").matcher(src);
        int found = 0;
        while (m.find()) {
            found++;
            String body = src.substring(m.end()).trim();
            if (!body.startsWith("super")
                    || !body.substring(5).trim().startsWith("(")) {
                return className + " constructor (line " + lineAt(src, m.start())
                        + ") does not start with super(...)";
            }
        }
        if (found == 0) return "no constructor found in " + className + ".java";
        return null;
    }

    // Returns null when the method declaration in the file has @Override above it, or a short reason.
    static String overrideAbove(String path, String className, String methodName) {
        String src = sourceOf(path);
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("[\\w\\[\\]<>]+\\s+" + methodName + "\\s*\\([^)]*\\)\\s*\\{").matcher(src);
        if (!m.find()) return className + "." + methodName + "() not found in the source";
        int start = Math.max(Math.max(src.lastIndexOf(';', m.start()), src.lastIndexOf('{', m.start())),
                             src.lastIndexOf('}', m.start()));
        String before = src.substring(start + 1, m.start());
        if (before.contains("@Override")) return null;
        return "no @Override above " + className + "." + methodName + "() (line " + lineAt(src, m.start()) + ")";
    }

    // Returns null when the first code line is "package <pkg>;", or a short reason.
    static String packageLine(String path, String pkg) {
        String file = path.substring(path.lastIndexOf('/') + 1);
        if (!exists(path)) {
            return path + " not found";
        }
        String want = "package " + pkg + ";";
        String got = "";
        for (String line : sourceOf(path).split("\n")) {
            if (!line.trim().isEmpty()) {
                got = line.trim().replaceAll("\\s+", " ").replaceAll("\\s*;$", ";");
                break;
            }
        }
        if (got.equals(want)) {
            return null;
        }
        if (!got.startsWith("package ")) {
            return file + " has no package line first - add " + want;
        }
        return file + ": expected " + want + ", got " + got;
    }

    // ---------- output ----------

    // Runs code and returns what it printed. System.out is always restored.
    static String captureOut(Code code) throws Exception {
        java.io.PrintStream original = System.out;
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(buffer, true));
        try {
            code.run();
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }

    // Trimmed lines, without empty lines at the end.
    static String[] lines(String text) {
        String[] raw = text.replace("\r\n", "\n").split("\n", -1);
        int n = raw.length;
        while (n > 0 && raw[n - 1].trim().isEmpty()) {
            n--;
        }
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = raw[i].trim();
        }
        return result;
    }

    // Returns null when the printed text has exactly these lines, or the first difference.
    static String sameLines(String printed, String... want) {
        String[] got = lines(printed);
        for (int i = 0; i < want.length; i++) {
            if (i >= got.length) return "line " + (i + 1) + ": expected \"" + want[i] + "\", got nothing";
            if (!want[i].equals(got[i])) return "line " + (i + 1) + ": expected \"" + want[i] + "\", got \"" + got[i] + "\"";
        }
        if (got.length > want.length) return "got extra line \"" + got[want.length] + "\"";
        return null;
    }

    // ---------- status ----------

    // The task has nothing yet. Prints the reason and NOT STARTED.
    static void notStarted(String why) {
        System.out.println(why);
        System.out.println();
        System.out.println("NOT STARTED");
        System.exit(1);
    }

    // Prints the task status as the last line. Exit code 0 only for DONE.
    static void finish() {
        System.out.println();
        if (checks > 0 && passed == checks) {
            System.out.println("DONE");
            System.exit(0);
        }
        System.out.println("INCOMPLETE (" + passed + "/" + checks + " checks)");
        System.exit(1);
    }

    // Used by check-main.sh:
    //   java Check --compare <outputFile> <line...>
    //   compares the output with the expected lines, one by one.
    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[0].equals("--compare")) {
            String output = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[1])), "UTF-8");
            String[] got = lines(output);
            int n = args.length - 2;
            for (int i = 0; i < n; i++) {
                String want = args[i + 2];
                String have = i < got.length ? got[i] : null;
                check("line " + (i + 1) + ": " + want, want.equals(have),
                        "expected \"" + want + "\", got " + (have == null ? "nothing" : "\"" + have + "\""));
            }
            check("no extra lines", got.length <= n,
                    got.length > n ? "got extra line \"" + got[n] + "\"" : null);
            finish();
        }
        System.out.println("Usage: java Check --compare <outputFile> <line...>");
        System.exit(2);
    }
}
