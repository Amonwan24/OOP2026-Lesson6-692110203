# Lab 5 — Inheritance and Polymorphism

 **Lesson 6: Inheritance and Polymorphism**.

The example is a small **payroll system**. The code in `src/` has one class, `Employee`. You add three kinds of employee. Every one of them **is an** `Employee`: it has an id, a name and `monthlyPay()`. But each kind is **paid in a different way**:

| Kind | Monthly pay |
| --- | --- |
| Full-time | base salary + bonus |
| Part-time | hours × hourly rate |
| Intern | allowance for the days worked |

At the end, **one loop pays everybody**, without asking what kind of employee it is:

```java
for (Employee e : staff) total += e.monthlyPay();
```

## The rule of this lab

> **Put what is shared in the parent once. A child adds what is new and overrides what is different.**

## Class diagram

```
                 Employee
        id, name, baseSalary (private)
     monthlyPay()  getRole()  toString()
        /              |              \
 FullTimeEmployee  PartTimeEmployee   Intern  (package intern)
   + bonus          + hours, hourlyRate  + daysWorked
```

The packages:

```
src/com/campus/hr/
├── model/    Employee (given), FullTimeEmployee, PartTimeEmployee, Payroll
├── intern/   Intern            (a subclass in ANOTHER package)
└── app/      Main
```

## How to work

1. Do the tasks **one at a time, in order**.
2. After each change, run the checklist:

   ```bash
   ./scripts/run-all.sh
   ```

   It shows the checks that fail (`[ ]`). Use `./scripts/run-all.sh -v` to see every check (`[x]` and `[ ]`).

3. Commit and push often:

   ```bash
   git add -A src
   git commit -m "Task 1: extends and super"
   git push
   ```

4. On GitHub, open the **Actions** tab to see the same checklist. The number in GitHub Classroom (for example `4/6`) is **how many tasks are DONE**, not a score.

**Do not edit `tests/`, `scripts/` or `.github/`.** Change code only in `src/`.

**Do not use** `abstract`, `interface`, `implements` (Lesson 7), `instanceof` or casts such as `(FullTimeEmployee) e` (use polymorphism instead), `ArrayList`, `Scanner`, generics or lambdas.
**Fields stay `private`.** Use `protected` only for a method (Task 5), never for a field.

### Before you start: the program already runs

```bash
javac -d out $(find src -name "*.java")
java -cp out com.campus.hr.app.Main
```

It prints `E00 Mana : 25000.0`. `build/`, `out/` and `.class` files are in `.gitignore`. Do not commit them.

> Tasks 1–4 compile **only the model folder** (`src/com/campus/hr/model`). Task 5 compiles `model` and `intern`. So a broken `Main` does not break them. But a broken file **in the model folder** (for example a half-written `Payroll.java`) breaks Tasks 1–5, so keep that folder compiling.

### Run one check

```bash
./scripts/run-test.sh ExtendsTest  src/com/campus/hr/model
./scripts/run-test.sh OverrideTest src/com/campus/hr/model
./scripts/run-test.sh ToStringTest src/com/campus/hr/model
./scripts/run-test.sh PayrollTest  src/com/campus/hr/model
./scripts/run-test.sh InternTest   src/com/campus/hr/model src/com/campus/hr/intern
./scripts/check-main.sh
```

On Windows, use **Git Bash**. If you see `Permission denied`, put `bash` in front, for example `bash scripts/run-all.sh`.

### Read the result

Each check prints one line. `[x]` means it passes. `[ ]` means it fails, and the reason comes after it. The last line is the task status:

| Status | Meaning |
| --- | --- |
| `DONE` | All checks pass. |
| `INCOMPLETE (5/6 checks)` | You started, but some checks fail or the code does not compile. Read the `[ ]` lines. |
| `NOT STARTED` | You have not changed the file for this task yet, or the new file does not exist yet. |

`run-all.sh` prints a checklist like this:

```
Lab 5 - Inheritance and Polymorphism : task checklist
-----------------------------------------------------
Task 1  extends and super .. DONE
Task 2  override pay ....... INCOMPLETE (5/6 checks)
        [ ] @Override above all 4 methods - no @Override above PartTimeEmployee.monthlyPay() (line 21)
Task 3  toString ........... DONE
Task 4  Payroll ............ INCOMPLETE (5/6 checks)
        [ ] no instanceof and no cast in Payroll.java - instanceof found on line 18 - call e.monthlyPay() and let the object decide
Task 5  Intern + protected . NOT STARTED
Task 6  Main ............... NOT STARTED
-----------------------------------------------------
Done 2 of 6 tasks
```

## Task list

Tick a box when the task is `DONE`.

- [ ] Task 1 — extends and super
- [ ] Task 2 — override `monthlyPay()` and `getRole()`
- [ ] Task 3 — override `toString()` with `super.toString()`
- [ ] Task 4 — one `Payroll` for every kind of employee
- [ ] Task 5 — a subclass in another package, and `protected`
- [ ] Task 6 — Main: polymorphism in action

---

## Part A — Inheritance

### Task 1 — Two subclasses with extends and super (`ExtendsTest`)

Create two **new files** in `src/com/campus/hr/model/`.

`FullTimeEmployee.java`:

- `public class FullTimeEmployee extends Employee`
- a field `private final double bonus`
- a constructor `FullTimeEmployee(String id, String name, double baseSalary, double bonus)`. Its **first line** is `super(id, name, baseSalary);`
- a getter `getBonus()`

`PartTimeEmployee.java`:

- `public class PartTimeEmployee extends Employee`
- fields `private final int hours` and `private final double hourlyRate`
- a constructor `PartTimeEmployee(String id, String name, int hours, double hourlyRate)`. Its **first line** is `super(id, name, 0);` (a part-timer has no base salary)
- getters `getHours()` and `getHourlyRate()`

```java
public FullTimeEmployee(String id, String name, double baseSalary, double bonus) {
    super(id, name, baseSalary);   // the parent sets id, name, baseSalary
    this.bonus = bonus;            // the child sets only what is new
}
```

- A constructor is **not** inherited. You write it, and it must call `super(...)` **first**.
- Do **not** copy `id`, `name` or `baseSalary` into the subclasses. They are inherited. `getId()` and `getName()` are inherited too — do not write them again.

> **Checkpoint:** inside `getBonus()` of `FullTimeEmployee`, try `System.out.println(name);` once and compile.
> (Not in the constructor: there, `name` is the constructor's own parameter.)
> Read the error: `name has private access in Employee`. The child **has** the field, but it is `private` to `Employee`. Use `getName()` instead, then delete the line.

**DONE when** all 7 checks pass:

1. `FullTimeEmployee` extends `Employee`
2. `PartTimeEmployee` extends `Employee`
3. Neither subclass declares `id`, `name` or `baseSalary`
4. Each constructor starts with `super(`
5. `getId()` and `getName()` work on both (inherited, not written again)
6. `getBonus()`, `getHours()`, `getHourlyRate()` return the right values
7. The new fields are `private`

**NOT STARTED** while both new files are missing.

### Task 2 — Override monthlyPay() and getRole() (`OverrideTest`)

A child **overrides** a method when it writes a method with the **same signature** as the parent. Write `@Override` above it.

| Class | `monthlyPay()` | `getRole()` |
| --- | --- | --- |
| `FullTimeEmployee` | `super.monthlyPay() + bonus` | `"Full-time"` |
| `PartTimeEmployee` | `hours * hourlyRate` | `"Part-time"` |

```java
@Override
public double monthlyPay() {
    return super.monthlyPay() + bonus;   // the parent's version + what is new
}
```

- Write `@Override` above **every** overriding method.
- `FullTimeEmployee` must **reuse** the parent's version with `super.monthlyPay()`. Do not write `getBaseSalary() + bonus`.
- Do not change `Employee.monthlyPay()`.

> **Experiment (not checked):** rename one method to `monthlypay` (small `p`) while `@Override` is above it, and compile.
> Read the error: `method does not override or implement a method from a supertype`. Without `@Override`, this typo would make a **new** method and nobody would notice. Then fix the name.

**DONE when** all 6 checks pass:

1. `FullTimeEmployee(30000, bonus 5000)` pays `35000.0`
2. `PartTimeEmployee(80 h, 150)` pays `12000.0`
3. `getRole()` gives `"Full-time"` and `"Part-time"`
4. All 4 methods are declared in the subclass and have `@Override`
5. `FullTimeEmployee.java` uses `super.monthlyPay()`
6. `Employee.monthlyPay()` still returns the base salary

**NOT STARTED** while neither subclass declares `monthlyPay()`.

### Task 3 — Override toString() with super.toString() (`ToStringTest`)

Every class extends `Object`, so every class has `toString()`. `Employee` already overrides it (`id + " " + name`). Now the children add their own part:

| Class | `toString()` | Example |
| --- | --- | --- |
| `FullTimeEmployee` | `super.toString() + " (Full-time)"` | `E01 Somchai (Full-time)` |
| `PartTimeEmployee` | `super.toString() + " (Part-time, " + hours + " h)"` | `E02 Suda (Part-time, 80 h)` |

- Write `@Override` above both.
- Now `System.out.println(employee)` prints this text, not `com.campus.hr.model.FullTimeEmployee@1b6d3586`.

**DONE when** all 4 checks pass:

1. The `FullTimeEmployee` text is exact
2. The `PartTimeEmployee` text is exact
3. Both use `super.toString()`
4. Both have `@Override`

**NOT STARTED** while neither subclass declares `toString()`.

## Part B — Polymorphism

### Task 4 — One Payroll for every kind of employee (`PayrollTest`)

Create a **new file** `src/com/campus/hr/model/Payroll.java`:

```java
public class Payroll {
    private Employee[] staff = new Employee[10];
    private int count = 0;

    public boolean hire(Employee e)   // store e; false when full
    public int getCount()
    public double totalPay()          // sum of monthlyPay() of the first count employees
    public void printAll()            // one line each: e + " : " + e.monthlyPay()
}
```

- The array type is `Employee[]`. A variable of the parent type can hold a child object (**upcasting**), so one array holds full-time, part-time and any **future** type.
- **No `instanceof` and no casts.** Just call `e.monthlyPay()` and `e.toString()`. Each object answers in its own way (**dynamic binding**).

> The test makes a **brand-new** subclass that only the test knows (`TestContractor`) and hires it. If your `Payroll` works with it, you did not check the type anywhere — that is polymorphism.

**DONE when** all 6 checks pass:

1. `hire` stores up to 10 and returns `false` for the 11th
2. `totalPay()` is right for a mix of types
3. `printAll()` prints the right lines
4. It still works with a new subclass that exists only in the test
5. The array field is `Employee[]` (and every field is `private`)
6. `Payroll.java` has no `instanceof` and no cast such as `(FullTimeEmployee)`

**NOT STARTED** while the file does not exist.

### Task 5 — A subclass in another package, and protected (`InternTest`)

`Employee` has a helper `roundBaht(double)` that rounds to 2 decimals. It is `private`, so no subclass can use it.

1. In `Employee.java`, change `roundBaht` from `private` to **`protected`**. Now subclasses can use it — even in another package — but `Main` still cannot.
2. Create a **new file** `src/com/campus/hr/intern/Intern.java` in package `com.campus.hr.intern` (import `com.campus.hr.model.Employee`):
   - a field `private final int daysWorked`
   - a constructor `Intern(String id, String name, double monthlyAllowance, int daysWorked)` that calls `super(id, name, monthlyAllowance)`
   - `@Override monthlyPay()` → `roundBaht(getBaseSalary() / 22 * daysWorked)` (a month has 22 working days)
   - `@Override getRole()` → `"Intern"`
   - `@Override toString()` → `super.toString() + " (Intern)"`

> **Experiment (not checked):** in `Main`, add this line once and compile:
>
> ```java
> new Intern("E09", "Test", 1000, 1).roundBaht(1.234);
> ```
>
> Read the error: `roundBaht(double) has protected access in Employee`. `protected` opens the method to **subclasses**, not to everybody. Then **delete the line**.

**DONE when** all 6 checks pass:

1. The file is in `src/com/campus/hr/intern/` with `package com.campus.hr.intern;`
2. `Intern` extends `Employee`
3. `roundBaht` is `protected` (not `public`, not `private`)
4. `new Intern("E03", "Krit", 9000, 20).monthlyPay()` is `8181.82`
5. `toString()` is `E03 Krit (Intern)` and `getRole()` is `Intern`
6. `Intern.java` calls `roundBaht(`

**NOT STARTED** while `Intern.java` does not exist.

### Task 6 — Main: polymorphism in action (`check-main.sh`)

Rewrite `src/com/campus/hr/app/Main.java`:

1. Create a `Payroll`.
2. Hire `new FullTimeEmployee("E01", "Somchai", 30000, 5000)`, `new PartTimeEmployee("E02", "Suda", 80, 150)` and `new Intern("E03", "Krit", 9000, 20)`.
3. Call `printAll()`.
4. Print `Staff: ` + the count, then `Total pay: ` + the total.
5. Store `new FullTimeEmployee("E04", "Nida", 20000, 1000)` in a variable **of type `Employee`**:

   ```java
   Employee x = new FullTimeEmployee("E04", "Nida", 20000, 1000);
   ```

   Print `Upcast: ` + its role + `" "` + its pay.

**DONE when** the whole project compiles and the output of `java -cp build com.campus.hr.app.Main` is exactly:

```
E01 Somchai (Full-time) : 35000.0
E02 Suda (Part-time, 80 h) : 12000.0
E03 Krit (Intern) : 8181.82
Staff: 3
Total pay: 55181.82
Upcast: Full-time 21000.0
```

> **Think (not checked):** `x` is declared as `Employee`. So why does `x.monthlyPay()` give `21000.0` and not `20000.0`? Can you call `x.getBonus()`? Try it.
> *The type of the variable decides what you can call. The type of the object decides which version runs.*

**NOT STARTED** while `Main.java` is unchanged.

---

## Common mistakes

- **`super(...)` is not the first line** of the constructor: `call to super must be first statement in constructor`. Move it to the top.
- **No constructor that calls `super(...)`**: `constructor Employee in class Employee cannot be applied to given types`. `Employee` has no empty constructor, so the child must call `super(id, name, ...)`.
- **Copying `id`, `name` or `baseSalary` into the child.** They are inherited. Use `getName()`, `getBaseSalary()` …
- **Making a field `protected` or `public` to fix "has private access".** Use the getter. Fields stay `private`.
- **A different signature** (`monthlypay()`, or `monthlyPay(int h)`) makes a **new** method, not an override. `@Override` catches this for you.
- **`getBaseSalary() + bonus`** instead of `super.monthlyPay() + bonus`. Reuse the parent's version: if the parent's rule changes, the child follows.
- **`instanceof` or a cast in `Payroll`.** Then every new kind of employee needs a new `if`. Let each object answer `monthlyPay()` itself.
- **`extends` for "has a".** A `Payroll` **has** employees (a field), it **is not** an employee. Use `extends` only for "is a".
