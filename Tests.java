/*
* filename: Tests.java
*
* compilation: javac *.java
* execution:   java Tests [rpn | paren | more | errors]
*
* Runs the public tests for Calculator (all of them if no group is named) and
* prints one line for every failure. Passing these is necessary but not
* sufficient: the tests used for grading are more demanding. Provided for you;
* write your own tests in a separate file.
*/
import java.util.Objects;

public class Tests {
    private interface Body {
        void run() throws Exception;
    }

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String which = args.length > 0 ? args[0] : "all";
        boolean all = which.equals("all");
        boolean known = false;

        if (all || which.equals("rpn"))    { known = true; System.out.println("Part 1: evalPostfix"); rpn(); }
        if (all || which.equals("paren"))  { known = true; System.out.println("Part 2: evalFullyParenthesized"); paren(); }
        if (all || which.equals("more"))   { known = true; System.out.println("Part 3: more operators"); more(); }
        if (all || which.equals("errors")) { known = true; System.out.println("Malformed expressions"); errors(); }

        if (!known) {
            System.out.println("Usage: java Tests [rpn | paren | more | errors]");
            System.exit(2);
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static double rpn(String expr) {
        return Calculator.evalPostfix(expr);
    }

    private static double par(String expr) {
        return Calculator.evalFullyParenthesized(expr);
    }

    // ------------------------------------------------------------------ Part 1

    private static void rpn() {
        test("a lone number", () -> {
            near(42, rpn("42"));
            near(-3.5, rpn("-3.5"));
        });

        test("each operator", () -> {
            near(7, rpn("3 4 +"));
            near(-1, rpn("3 4 -"));
            near(12, rpn("3 4 *"));
            near(2.5, rpn("10 4 /"));
        });

        test("operand order matters for - and /", () -> {
            near(6, rpn("10 4 -"));
            near(4, rpn("20 5 /"));
            near(0.25, rpn("1 4 /"));
        });

        test("3 4 2 * + is 11", () -> near(11, rpn("3 4 2 * +")));

        test("3 4 + 2 * is 14", () -> near(14, rpn("3 4 + 2 *")));

        test("a longer expression", () -> near(14, rpn("5 1 2 + 4 * + 3 -")));

        test("decimal numbers", () -> near(4, rpn("1.5 2.5 +")));

        test("negative numbers are single tokens", () -> {
            near(1, rpn("-3 4 +"));
            near(7, rpn("3 -4 -"));
            near(12, rpn("-3 -4 *"));
        });

        test("extra spaces are fine", () -> near(7, rpn("   3    4  +   ")));

        test("many numbers on the stack at once", () -> {
            String e = "";
            for (int i = 0; i < 200; i++) e += "1 ";
            for (int i = 0; i < 199; i++) e += "+ ";
            near(200, rpn(e));
        });

        test("division by zero gives Infinity or NaN, not an error", () -> {
            eq(Double.POSITIVE_INFINITY, rpn("1 0 /"));
            eq(true, Double.isNaN(rpn("0 0 /")));
        });
    }

    // ------------------------------------------------------------------ Part 2

    private static void paren() {
        test("a lone number", () -> near(42, par("42")));

        test("one operation with each operator", () -> {
            near(7, par("( 3 + 4 )"));
            near(-1, par("( 3 - 4 )"));
            near(12, par("( 3 * 4 )"));
            near(2.5, par("( 10 / 4 )"));
        });

        test("operand order matters for - and /", () -> {
            near(6, par("( 10 - 4 )"));
            near(4, par("( 20 / 5 )"));
        });

        test("Dijkstra's example", () -> near(101, par("( 1 + ( ( 2 + 3 ) * ( 4 * 5 ) ) )")));

        test("nesting on the left", () -> near(21, par("( ( 3 + 4 ) * 3 )")));

        test("nesting on the right", () -> near(15, par("( 3 * ( 2 + 3 ) )")));

        test("nesting on both sides", () -> near(-1.5, par("( ( 1 + 2 ) * ( ( 3 - 5 ) / 4 ) )")));

        test("decimal and negative numbers", () -> {
            near(0.75, par("( 0.5 + 0.25 )"));
            near(7, par("( 3 - -4 )"));
            near(-12, par("( -3 * 4 )"));
        });

        test("deep nesting", () -> {
            String e = "1";
            for (int i = 0; i < 100; i++) e = "( 1 + " + e + " )";
            near(101, par(e));
            String f = "1";
            for (int i = 0; i < 100; i++) f = "( " + f + " + 1 )";
            near(101, par(f));
        });

        test("extra spaces are fine", () -> near(7, par("  (   3 +    4 )  ")));
    }

    // ------------------------------------------------------------------ Part 3

    private static void more() {
        test("postfix: power and remainder", () -> {
            near(1024, rpn("2 10 ^"));
            near(3, rpn("7 4 %"));
            near(1, rpn("10 3 %"));
            near(9, rpn("2 3 ^ 1 +"));
        });

        test("postfix: sqrt and abs", () -> {
            near(4, rpn("16 sqrt"));
            near(3, rpn("-3 abs"));
            near(5, rpn("9 sqrt 4 sqrt +"));
            near(5, rpn("3 4 + abs 2 -"));
        });

        test("fully parenthesized: power and remainder", () -> {
            near(1024, par("( 2 ^ 10 )"));
            near(3, par("( 7 % 4 )"));
            near(9, par("( ( 2 ^ 3 ) + 1 )"));
        });

        test("fully parenthesized: sqrt and abs", () -> {
            near(4, par("sqrt ( 16 )"));
            near(3, par("abs ( -3 )"));
            near(5, par("sqrt ( ( 9 + 16 ) )"));
            near(7, par("abs ( ( 3 - 10 ) )"));
        });

        test("fully parenthesized: functions inside operations", () -> {
            near(5, par("( 1 + sqrt ( 16 ) )"));
            near(32, par("( sqrt ( 16 ) * ( 2 ^ 3 ) )"));
            near(10, par("( abs ( -4 ) + ( 12 / 2 ) )"));
        });

        test("sqrt of a negative number is NaN, not an error", () -> {
            eq(true, Double.isNaN(rpn("-1 sqrt")));
            eq(true, Double.isNaN(par("sqrt ( -1 )")));
        });
    }

    // ------------------------------------------------------------------ errors

    private static void errors() {
        test("postfix: empty or blank expression", () -> {
            throwsA(IllegalArgumentException.class, () -> rpn(""));
            throwsA(IllegalArgumentException.class, () -> rpn("    "));
        });

        test("postfix: an operator with too few operands", () -> {
            throwsA(IllegalArgumentException.class, () -> rpn("+"));
            throwsA(IllegalArgumentException.class, () -> rpn("1 +"));
            throwsA(IllegalArgumentException.class, () -> rpn("1 2 + *"));
        });

        test("postfix: too many numbers left over", () -> {
            throwsA(IllegalArgumentException.class, () -> rpn("1 2"));
            throwsA(IllegalArgumentException.class, () -> rpn("1 2 3 +"));
        });

        test("postfix: tokens that are not numbers or operators", () -> {
            throwsA(IllegalArgumentException.class, () -> rpn("abc"));
            throwsA(IllegalArgumentException.class, () -> rpn("1 2 + x"));
            throwsA(IllegalArgumentException.class, () -> rpn("1 2 $"));
        });

        test("postfix: sqrt or abs with nothing to work on", () -> {
            throwsA(IllegalArgumentException.class, () -> rpn("sqrt"));
            throwsA(IllegalArgumentException.class, () -> rpn("abs"));
        });

        test("fully parenthesized: empty or blank expression", () -> {
            throwsA(IllegalArgumentException.class, () -> par(""));
            throwsA(IllegalArgumentException.class, () -> par("   "));
        });

        test("fully parenthesized: an operation with a missing operand", () -> {
            throwsA(IllegalArgumentException.class, () -> par("( 3 + )"));
            throwsA(IllegalArgumentException.class, () -> par("( + 3 )"));
            throwsA(IllegalArgumentException.class, () -> par("sqrt ( )"));
        });

        test("fully parenthesized: parentheses that do not match up", () -> {
            throwsA(IllegalArgumentException.class, () -> par("( 3 + 4"));
            throwsA(IllegalArgumentException.class, () -> par("( 3 + 4 ) )"));
            throwsA(IllegalArgumentException.class, () -> par("( 3 4 )"));
        });

        test("fully parenthesized: expressions that are not *fully* parenthesized", () -> {
            throwsA(IllegalArgumentException.class, () -> par("3 + 4"));
            throwsA(IllegalArgumentException.class, () -> par("( 3 + 4 ) * 5"));
            throwsA(IllegalArgumentException.class, () -> par("sqrt 16"));
        });

        test("fully parenthesized: tokens that are not numbers, operators, or parentheses", () -> {
            throwsA(IllegalArgumentException.class, () -> par("( 3 ? 4 )"));
            throwsA(IllegalArgumentException.class, () -> par("( x + 4 )"));
            throwsA(IllegalArgumentException.class, () -> par("(3+4)"));
        });
    }

    // ----------------------------------------------------------------- helpers

    private static void test(String name, Body body) {
        try {
            body.run();
            passed++;
        } catch (Throwable t) {
            failed++;
            String why = t instanceof AssertionError ? t.getMessage() : "threw " + t;
            System.out.println("  FAIL  " + name + "\n          " + why);
        }
    }

    private static void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    private static void near(double expected, double actual) {
        if (Double.compare(expected, actual) == 0) return;
        if (Math.abs(expected - actual) <= 1e-9 * Math.max(1.0, Math.abs(expected))) return;
        throw new AssertionError("expected " + expected + " but got " + actual);
    }

    private static void throwsA(Class<? extends Throwable> type, Body body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
