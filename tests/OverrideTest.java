// Task 2 - Override monthlyPay() and getRole(). Do not edit.
// The methods must be declared in the subclass itself (not only inherited),
// and @Override must be written above each of them.
public class OverrideTest {
    static final String PKG = "com.campus.hr.model.";
    static final String DIR = "src/com/campus/hr/model/";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static Object fullTime(double base, double bonus) throws Exception {
        return Check.construct(Check.need(PKG + "FullTimeEmployee"), new Class<?>[] {S, S, D, D},
                "E01", "Somchai", base, bonus);
    }

    static Object partTime(int hours, double rate) throws Exception {
        return Check.construct(Check.need(PKG + "PartTimeEmployee"), new Class<?>[] {S, S, I, D},
                "E02", "Suda", hours, rate);
    }

    // The method must be declared in the class itself.
    static String declared(Object o, String name) {
        Class<?> c = o.getClass();
        if (Check.method(c, name) == null) {
            return c.getSimpleName() + " does not declare " + name + "() - it still uses the one from Employee";
        }
        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 2: override monthlyPay() and getRole() ===");

        Check.test("FullTimeEmployee(30000, bonus 5000).monthlyPay() is 35000.0", () -> {
            Object f = fullTime(30000, 5000);
            String d = declared(f, "monthlyPay");
            return d != null ? d : Check.sameDouble(35000.0, Check.call(f, "monthlyPay"));
        });

        Check.test("PartTimeEmployee(80 h, 150).monthlyPay() is 12000.0", () -> {
            Object p = partTime(80, 150);
            String d = declared(p, "monthlyPay");
            return d != null ? d : Check.sameDouble(12000.0, Check.call(p, "monthlyPay"));
        });

        Check.test("getRole() is \"Full-time\" and \"Part-time\"", () -> {
            Object f = fullTime(30000, 5000);
            String d = declared(f, "getRole");
            if (d == null) d = Check.same("Full-time", Check.call(f, "getRole"));
            if (d != null) return d;
            Object p = partTime(80, 150);
            d = declared(p, "getRole");
            if (d == null) d = Check.same("Part-time", Check.call(p, "getRole"));
            return d;
        });

        Check.test("@Override above all 4 methods", () -> {
            String[][] list = {{"FullTimeEmployee", "monthlyPay"}, {"FullTimeEmployee", "getRole"},
                               {"PartTimeEmployee", "monthlyPay"}, {"PartTimeEmployee", "getRole"}};
            for (String[] m : list) {
                Class<?> c = Check.need(PKG + m[0]);
                if (Check.method(c, m[1]) == null) return m[0] + "." + m[1] + "() not found";
                String d = Check.overrideAbove(DIR + m[0] + ".java", m[0], m[1]);
                if (d != null) return d;
            }
            return null;
        });

        Check.test("FullTimeEmployee.monthlyPay() reuses super.monthlyPay()", () -> {
            if (Check.sourceHas(DIR + "FullTimeEmployee.java", "super.monthlyPay()")) return null;
            return "super.monthlyPay() not found - do not write getBaseSalary() + bonus";
        });

        Check.test("Employee.monthlyPay() still returns the base salary", () -> {
            Object e = Check.construct(Check.need(PKG + "Employee"), new Class<?>[] {S, S, D}, "E00", "Mana", 25000.0);
            String d = Check.sameDouble(25000.0, Check.call(e, "monthlyPay"));
            if (d != null) return "new Employee(\"E00\", \"Mana\", 25000).monthlyPay(): " + d;
            d = Check.same("Employee", Check.call(e, "getRole"));
            return d == null ? null : "Employee.getRole(): " + d;
        });

        Check.finish();
    }
}
