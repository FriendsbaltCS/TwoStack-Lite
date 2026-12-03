/*
* filename: Calculator.java
*
* compilation: javac *.java
* execution:   java Calculator rpn
*              java Calculator paren
*/
import java.util.Scanner;

public class Calculator {

    /**
     * Evaluates a postfix (reverse Polish) expression such as "3 4 2 * +".
     * Tokens are separated by spaces.
     *
     * @param expr the expression
     * @return its value
     * @throws IllegalArgumentException if the expression is malformed
     */
    public static double evalPostfix(String expr) {
        // TODO (Part 1)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Evaluates a fully parenthesized expression such as "( 1 + ( 2 * 3 ) )" using
     * Dijkstra's two-stack algorithm. Tokens are separated by spaces.
     *
     * @param expr the expression
     * @return its value
     * @throws IllegalArgumentException if the expression is malformed
     */
    public static double evalFullyParenthesized(String expr) {
        // TODO (Part 2)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Splits expr on whitespace and returns the tokens in a queue, in order. */
    private static Queue<String> tokenize(String expr) {
        // TODO (Part 1)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Is token one of the binary operators + - * / ? */
    private static boolean isBinary(String token) {
        // TODO (Part 1)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Computes (left op right) for a binary operator. */
    private static double applyBinary(String op, double left, double right) {
        // TODO (Part 1)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Is token one of the one-argument functions sqrt or abs? */
    private static boolean isUnary(String token) {
        // TODO (Part 3)
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Computes op(x) for a one-argument function. */
    private static double applyUnary(String op, double x) {
        // TODO (Part 3)
        throw new UnsupportedOperationException("not implemented yet");
    }

    public static void main(String[] args) {
        if (args.length != 1 || !(args[0].equals("rpn") || args[0].equals("paren"))) {
            System.out.println("Usage: java Calculator rpn      (postfix expressions)");
            System.out.println("       java Calculator paren    (fully parenthesized expressions)");
            System.exit(1);
        }

        boolean postfix = args[0].equals("rpn");
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isBlank()) continue;
            try {
                double result = postfix ? evalPostfix(line) : evalFullyParenthesized(line);
                System.out.println(result);
            } catch (IllegalArgumentException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }
}
