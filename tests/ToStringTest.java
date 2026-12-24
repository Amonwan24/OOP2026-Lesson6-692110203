// Task 3 - Override toString() with super.toString(). Do not edit.
public class ToStringTest {
    static final String PKG = "com.campus.hr.model.";
    static final String DIR = "src/com/campus/hr/model/";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static String text(Object o) {
        if (Check.method(o.getClass(), "toString") == null) {
            return o.getClass().getSimpleName() + " does not declare toString() - it still uses the one from Employee";
        }
        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 3: toString() ===");

        Check.test("FullTimeEmployee toString() is \"E01 Somchai (Full-time)\"", () -> {
            Object f = Check.construct(Check.need(PKG + "FullTimeEmployee"), new Class<?>[] {S, S, D, D},
                    "E01", "Somchai", 30000.0, 5000.0);
            String d = text(f);
            return d != null ? d : Check.same("E01 Somchai (Full-time)", f.toString());
        });

        Check.test("PartTimeEmployee toString() is \"E02 Suda (Part-time, 80 h)\"", () -> {
            Object p = Check.construct(Check.need(PKG + "PartTimeEmployee"), new Class<?>[] {S, S, I, D},
                    "E02", "Suda", 80, 150.0);
            String d = text(p);
            return d != null ? d : Check.same("E02 Suda (Part-time, 80 h)", p.toString());
        });

        Check.test("both toString() methods reuse super.toString()", () -> {
            for (String cls : new String[] {"FullTimeEmployee", "PartTimeEmployee"}) {
                if (!Check.sourceHas(DIR + cls + ".java", "super.toString()")) {
                    return "super.toString() not found in " + cls + ".java";
                }
            }
            return null;
        });

        Check.test("@Override above both toString() methods", () -> {
            for (String cls : new String[] {"FullTimeEmployee", "PartTimeEmployee"}) {
                String d = Check.overrideAbove(DIR + cls + ".java", cls, "toString");
                if (d != null) return d;
            }
            return null;
        });

        Check.finish();
    }
}
