// Task 4 - One Payroll for every kind of employee. Do not edit.
// Payroll is loaded with reflection. Employee is in the starter, so this test
// can make its own new subclass, TestContractor. Your Payroll has never seen it,
// so if Payroll works with it, Payroll really uses polymorphism.
import com.campus.hr.model.Employee;

// A brand-new kind of employee that exists only in this test.
class TestContractor extends Employee {
    TestContractor(String id, String name) {
        super(id, name, 0);
    }

    @Override
    public double monthlyPay() {
        return 999.0;
    }

    @Override
    public String toString() {
        return super.toString() + " (Contractor)";
    }
}

public class PayrollTest {
    static final String PKG = "com.campus.hr.model.";
    static final String FILE = "src/com/campus/hr/model/Payroll.java";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;
    static final Class<?>[] EMP = {Employee.class};

    static Class<?> payroll;

    static Object newPayroll() throws Exception {
        return Check.construct(payroll, new Class<?>[0]);
    }

    static Object hire(Object p, Employee e) throws Exception {
        return Check.call(p, "hire", EMP, e);
    }

    static Employee fullTime() throws Exception {
        return (Employee) Check.construct(Check.need(PKG + "FullTimeEmployee"), new Class<?>[] {S, S, D, D},
                "E01", "Somchai", 30000.0, 5000.0);
    }

    static Employee partTime() throws Exception {
        return (Employee) Check.construct(Check.need(PKG + "PartTimeEmployee"), new Class<?>[] {S, S, I, D},
                "E02", "Suda", 80, 150.0);
    }

    static String printAll(Object p) throws Exception {
        return Check.captureOut(() -> Check.call(p, "printAll"));
    }

    // Finds a cast like (FullTimeEmployee) e or (Employee) x. Returns its line, or 0.
    static int castLine(String src) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\\(\\s*[A-Z][\\w.]*\\s*\\)\\s*[\\w(]").matcher(src);
        return m.find() ? Check.lineAt(src, m.start()) : 0;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 4: Payroll ===");

        payroll = Check.loadClass(PKG + "Payroll");
        if (payroll == null) {
            if (!Check.exists(FILE)) {
                Check.notStarted(FILE + " does not exist yet.");
            }
            System.out.println("[ ] class " + PKG + "Payroll loads - " + Check.packageLine(FILE, "com.campus.hr.model"));
            System.out.println();
            System.out.println("INCOMPLETE (0/6 checks)");
            System.exit(1);
        }

        Check.test("hire() stores up to 10 employees and returns false for the 11th", () -> {
            Object p = newPayroll();
            for (int i = 1; i <= 10; i++) {
                Object r = hire(p, new Employee("E" + i, "Name" + i, 1000));
                if (!Boolean.TRUE.equals(r)) return "hire() of employee " + i + " returned " + r + ", expected true";
            }
            Object r = hire(p, new Employee("E11", "Extra", 1000));
            if (!Boolean.FALSE.equals(r)) return "hire() of the 11th employee returned " + r + ", expected false";
            String d = Check.same(10, Check.call(p, "getCount"));
            return d == null ? null : "getCount() after 11 hires: " + d;
        });

        Check.test("totalPay() adds monthlyPay() of a full-time, a part-time and an Employee", () -> {
            Object p = newPayroll();
            String d = Check.sameDouble(0.0, Check.call(p, "totalPay"));
            if (d != null) return "empty payroll: " + d;
            hire(p, fullTime());
            hire(p, partTime());
            hire(p, new Employee("E00", "Mana", 25000));
            d = Check.sameDouble(72000.0, Check.call(p, "totalPay"));
            return d == null ? null : "35000 + 12000 + 25000: " + d;
        });

        Check.test("printAll() prints one line per employee: e + \" : \" + e.monthlyPay()", () -> {
            Object p = newPayroll();
            hire(p, fullTime());
            hire(p, partTime());
            hire(p, new Employee("E00", "Mana", 25000));
            return Check.sameLines(printAll(p),
                    "E01 Somchai (Full-time) : 35000.0",
                    "E02 Suda (Part-time, 80 h) : 12000.0",
                    "E00 Mana : 25000.0");
        });

        Check.test("Payroll also works with a brand-new subclass (TestContractor)", () -> {
            Object p = newPayroll();
            hire(p, fullTime());
            hire(p, new TestContractor("T99", "Tester"));
            hire(p, partTime());
            String d = Check.sameDouble(47999.0, Check.call(p, "totalPay"));
            if (d != null) return "totalPay() with a contractor (999.0): " + d;
            d = Check.sameLines(printAll(p),
                    "E01 Somchai (Full-time) : 35000.0",
                    "T99 Tester (Contractor) : 999.0",
                    "E02 Suda (Part-time, 80 h) : 12000.0");
            return d == null ? null : "printAll() with a contractor: " + d;
        });

        Check.test("the array field is Employee[] and every field is private", () -> {
            boolean found = false;
            for (java.lang.reflect.Field f : payroll.getDeclaredFields()) {
                if (f.isSynthetic()) continue;
                if (!Check.isPrivate(f)) return "field " + f.getName() + ": " + Check.accessOf(f.getModifiers());
                if (f.getType() == Employee[].class) found = true;
            }
            return found ? null : "no field of type Employee[] - one array holds every kind of employee";
        });

        Check.test("no instanceof and no cast in Payroll.java", () -> {
            String src = Check.sourceOf(FILE);
            int line = Check.findLine(FILE, "\\binstanceof\\b");
            if (line > 0) return "instanceof found on line " + line + " - call e.monthlyPay() and let the object decide";
            line = castLine(src);
            if (line > 0) return "a cast found on line " + line + " - an Employee variable is enough";
            return null;
        });

        Check.finish();
    }
}
