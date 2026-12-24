// Task 1 - Two subclasses with extends and super. Do not edit.
// The classes are loaded with reflection, so this test compiles
// even before FullTimeEmployee.java and PartTimeEmployee.java exist.
public class ExtendsTest {
    static final String PKG = "com.campus.hr.model.";
    static final String DIR = "src/com/campus/hr/model/";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static Class<?> employee;

    static Object fullTime() throws Exception {
        return Check.construct(Check.need(PKG + "FullTimeEmployee"), new Class<?>[] {S, S, D, D},
                "E01", "Somchai", 30000.0, 5000.0);
    }

    static Object partTime() throws Exception {
        return Check.construct(Check.need(PKG + "PartTimeEmployee"), new Class<?>[] {S, S, I, D},
                "E02", "Suda", 80, 150.0);
    }

    static String extendsEmployee(String name) {
        Class<?> c = Check.need(PKG + name);
        return Check.extendsCheck(c, employee);
    }

    public static void main(String[] args) {
        System.out.println("=== Task 1: extends and super ===");

        employee = Check.loadClass(PKG + "Employee");
        if (employee == null) {
            System.out.println("[ ] class Employee loads - " + DIR + "Employee.java not found");
            System.out.println();
            System.out.println("INCOMPLETE (Employee is missing)");
            System.exit(1);
        }

        Check.test("FullTimeEmployee extends Employee", () -> extendsEmployee("FullTimeEmployee"));

        Check.test("PartTimeEmployee extends Employee", () -> extendsEmployee("PartTimeEmployee"));

        Check.test("no copy of id, name or baseSalary in the subclasses (they are inherited)", () -> {
            for (String cls : new String[] {"FullTimeEmployee", "PartTimeEmployee"}) {
                Class<?> c = Check.need(PKG + cls);
                for (String f : new String[] {"id", "name", "baseSalary"}) {
                    if (Check.field(c, f) != null) {
                        return cls + " declares its own field " + f + " - delete it and use the one from Employee";
                    }
                }
            }
            return null;
        });

        Check.test("each constructor calls super(...) as its first statement", () -> {
            String d = Check.constructorsStartWithSuper(DIR + "FullTimeEmployee.java", "FullTimeEmployee");
            if (d == null) d = Check.constructorsStartWithSuper(DIR + "PartTimeEmployee.java", "PartTimeEmployee");
            return d;
        });

        Check.test("getId() and getName() are inherited and work on both", () -> {
            for (String cls : new String[] {"FullTimeEmployee", "PartTimeEmployee"}) {
                Class<?> c = Check.need(PKG + cls);
                for (String m : new String[] {"getId", "getName"}) {
                    if (Check.method(c, m) != null) {
                        return cls + " declares its own " + m + "() - delete it, it is inherited from Employee";
                    }
                }
            }
            Object f = fullTime();
            String d = Check.same("E01", Check.call(f, "getId"));
            if (d == null) d = Check.same("Somchai", Check.call(f, "getName"));
            if (d != null) return "FullTimeEmployee: " + d;
            Object p = partTime();
            d = Check.same("E02", Check.call(p, "getId"));
            if (d == null) d = Check.same("Suda", Check.call(p, "getName"));
            if (d != null) return "PartTimeEmployee: " + d;
            return null;
        });

        Check.test("getBonus(), getHours(), getHourlyRate() return the right values", () -> {
            Object f = fullTime();
            if (Check.method(f.getClass(), "getBonus") == null) return "getBonus() not found in FullTimeEmployee";
            String d = Check.sameDouble(5000.0, Check.call(f, "getBonus"));
            if (d != null) return "getBonus(): " + d;
            Object p = partTime();
            if (Check.method(p.getClass(), "getHours") == null) return "getHours() not found in PartTimeEmployee";
            if (Check.method(p.getClass(), "getHourlyRate") == null) return "getHourlyRate() not found in PartTimeEmployee";
            d = Check.same(80, Check.call(p, "getHours"));
            if (d != null) return "getHours(): " + d;
            d = Check.sameDouble(150.0, Check.call(p, "getHourlyRate"));
            if (d != null) return "getHourlyRate(): " + d;
            return null;
        });

        Check.test("the new fields bonus, hours, hourlyRate are private", () -> {
            String[][] want = {{"FullTimeEmployee", "bonus"}, {"PartTimeEmployee", "hours"},
                               {"PartTimeEmployee", "hourlyRate"}};
            for (String[] w : want) {
                Class<?> c = Check.need(PKG + w[0]);
                java.lang.reflect.Field f = Check.field(c, w[1]);
                if (f == null) return "field " + w[0] + "." + w[1] + " not found";
                if (!Check.isPrivate(f)) return w[0] + "." + w[1] + ": " + Check.accessOf(f.getModifiers());
            }
            return null;
        });

        Check.finish();
    }
}
