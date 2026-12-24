// Task 5 - A subclass in another package, and protected. Do not edit.
// Intern is in package com.campus.hr.intern, Employee is in com.campus.hr.model.
// Intern can use roundBaht only when it is protected (or public, but that is too open).
public class InternTest {
    static final String PKG = "com.campus.hr.intern";
    static final String FILE = "src/com/campus/hr/intern/Intern.java";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static Class<?> intern;
    static Class<?> employee;

    static Object krit() throws Exception {
        if (intern == null) throw new RuntimeException("class " + PKG + ".Intern not found");
        return Check.construct(intern, new Class<?>[] {S, S, D, I}, "E03", "Krit", 9000.0, 20);
    }

    public static void main(String[] args) {
        System.out.println("=== Task 5: Intern + protected ===");

        if (!Check.exists(FILE)) {
            Check.notStarted(FILE + " does not exist yet.");
        }
        intern = Check.loadClass(PKG + ".Intern");
        employee = Check.loadClass("com.campus.hr.model.Employee");

        Check.test("Intern.java is in src/com/campus/hr/intern/ with package " + PKG + ";",
                () -> Check.packageLine(FILE, PKG));

        Check.test("Intern extends Employee", () -> {
            if (intern == null) return "class " + PKG + ".Intern not found";
            return Check.extendsCheck(intern, employee);
        });

        Check.test("Employee.roundBaht(double) is protected", () -> {
            java.lang.reflect.Method m = Check.method(employee, "roundBaht", D);
            if (m == null) return "method roundBaht(double) not found in Employee";
            if (Check.isProtected(m)) return null;
            return Check.accessOf(m.getModifiers()) + " - make it protected (open to subclasses only)";
        });

        Check.test("new Intern(\"E03\", \"Krit\", 9000, 20).monthlyPay() is 8181.82", () -> {
            Object k = krit();
            if (Check.method(intern, "monthlyPay") == null) {
                return "Intern does not declare monthlyPay() - it still uses the one from Employee";
            }
            return Check.sameDouble(8181.82, Check.call(k, "monthlyPay"));
        });

        Check.test("toString() is \"E03 Krit (Intern)\" and getRole() is \"Intern\"", () -> {
            Object k = krit();
            String d = Check.same("E03 Krit (Intern)", k.toString());
            if (d != null) return "toString(): " + d;
            d = Check.same("Intern", Check.call(k, "getRole"));
            return d == null ? null : "getRole(): " + d;
        });

        Check.test("Intern.java calls roundBaht(...)", () -> {
            if (Check.sourceHas(FILE, "roundBaht(")) return null;
            return "roundBaht( not found - use roundBaht(getBaseSalary() / 22 * daysWorked)";
        });

        Check.finish();
    }
}
