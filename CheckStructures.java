/*
* filename: CheckStructures.java
*
* compilation: javac *.java
* execution:   java CheckStructures
*
* Tests the stack and queue classes you wrote earlier, on their own, before you
* trust them inside the calculator. It looks for classes named ArrayStack,
* LinkedListStack, ArrayQueue, and LinkedListQueue in this folder, and skips
* any that it cannot find. Provided for you.
*/
import java.util.Iterator;
import java.util.Objects;

public class CheckStructures {
    private interface Body {
        void run() throws Exception;
    }

    private interface StackMaker {
        Stack<Object> make() throws Exception;
    }

    private interface QueueMaker {
        Queue<Object> make() throws Exception;
    }

    private static int total;
    private static int bad;

    public static void main(String[] args) {
        boolean any = false;
        any |= checkStack("ArrayStack");
        any |= checkStack("LinkedListStack");
        any |= checkQueue("ArrayQueue");
        any |= checkQueue("LinkedListQueue");

        if (!any) {
            System.out.println("None of ArrayStack, LinkedListStack, ArrayQueue, or LinkedListQueue was found.");
            System.out.println("Copy your classes from the stack and queue labs into this folder and run javac *.java again.");
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean checkStack(String name) {
        Class<?> cls = find(name);
        if (cls == null) return false;

        StackMaker maker = () -> (Stack<Object>) cls.getDeclaredConstructor().newInstance();
        try {
            maker.make();
        } catch (Throwable t) {
            System.out.println(name + ": cannot create one (" + t + ")");
            return true;
        }

        System.out.println(name);
        total = 0;
        bad = 0;

        check("a new stack is empty and has size 0", () -> {
            Stack<Object> s = maker.make();
            eq(true, s.isEmpty());
            eq(0, s.size());P
        });
        check("push then pop gives back the same item", () -> {
            Stack<Object> s = maker.make();
            s.push(5);
            eq(5, s.pop());
        });
        check("pop returns items in reverse order (last in, first out)", () -> {
            Stack<Object> s = maker.make();
            for (int i = 0; i < 5; i++) s.push(i);
            for (int i = 4; i >= 0; i--) eq(i, s.pop());
        });
        check("peek returns the top item without removing it", () -> {
            Stack<Object> s = maker.make();
            s.push("a");
            s.push("b");
            eq("b", s.peek());
            eq("b", s.peek());
            eq(2, s.size());
        });
        check("size goes up on push and down on pop", () -> {
            Stack<Object> s = maker.make();
            s.push(1);
            s.push(2);
            s.push(3);
            eq(3, s.size());
            s.pop();
            eq(2, s.size());
        });
        check("isEmpty is false after a push and true after popping everything", () -> {
            Stack<Object> s = maker.make();
            s.push(1);
            eq(false, s.isEmpty());
            s.pop();
            eq(true, s.isEmpty());
        });
        check("popping an empty stack throws an exception", () -> throwsSomething(() -> maker.make().pop()));
        check("peeking at an empty stack throws an exception", () -> throwsSomething(() -> maker.make().peek()));
        check("popping a stack that has been emptied throws an exception", () -> {
            Stack<Object> s = maker.make();
            s.push(1);
            s.pop();
            throwsSomething(() -> s.pop());
        });
        check("holds many items (1000 pushes, then 1000 pops)", () -> {
            Stack<Object> s = maker.make();
            for (int i = 0; i < 1000; i++) s.push(i);
            eq(1000, s.size());
            for (int i = 999; i >= 0; i--) eq(i, s.pop());
            eq(true, s.isEmpty());
        });
        check("works after being emptied and refilled", () -> {
            Stack<Object> s = maker.make();
            for (int i = 0; i < 100; i++) s.push(i);
            for (int i = 0; i < 100; i++) s.pop();
            for (int i = 0; i < 20; i++) s.push(i);
            for (int i = 19; i >= 0; i--) eq(i, s.pop());
        });
        check("holds Strings and Doubles", () -> {
            Stack<Object> s = maker.make();
            s.push("hello");
            s.push(2.5);
            eq(2.5, s.pop());
            eq("hello", s.pop());
        });
        check("the iterator goes from the top of the stack to the bottom", () -> {
            Stack<Object> s = maker.make();
            for (int i = 1; i <= 4; i++) s.push(i);
            String seen = "";
            for (Object x : s) seen += x;
            eq("4321", seen);
            eq(4, s.size());
        });

        report();
        return true;
    }

    @SuppressWarnings("unchecked")
    private static boolean checkQueue(String name) {
        Class<?> cls = find(name);
        if (cls == null) return false;

        QueueMaker maker = () -> (Queue<Object>) cls.getDeclaredConstructor().newInstance();
        try {
            maker.make();
        } catch (Throwable t) {
            System.out.println(name + ": cannot create one (" + t + ")");
            return true;
        }

        System.out.println(name);
        total = 0;
        bad = 0;

        check("a new queue is empty and has size 0", () -> {
            Queue<Object> q = maker.make();
            eq(true, q.isEmpty());
            eq(0, q.size());
        });
        check("enqueue then dequeue gives back the same item", () -> {
            Queue<Object> q = maker.make();
            q.enqueue(5);
            eq(5, q.dequeue());
        });
        check("dequeue returns items in the order they went in (first in, first out)", () -> {
            Queue<Object> q = maker.make();
            for (int i = 0; i < 5; i++) q.enqueue(i);
            for (int i = 0; i < 5; i++) eq(i, q.dequeue());
        });
        check("peek returns the front item without removing it", () -> {
            Queue<Object> q = maker.make();
            q.enqueue("a");
            q.enqueue("b");
            eq("a", q.peek());
            eq("a", q.peek());
            eq(2, q.size());
        });
        check("size goes up on enqueue and down on dequeue", () -> {
            Queue<Object> q = maker.make();
            q.enqueue(1);
            q.enqueue(2);
            q.enqueue(3);
            eq(3, q.size());
            q.dequeue();
            eq(2, q.size());
        });
        check("isEmpty is false after an enqueue and true after dequeuing everything", () -> {
            Queue<Object> q = maker.make();
            q.enqueue(1);
            eq(false, q.isEmpty());
            q.dequeue();
            eq(true, q.isEmpty());
        });
        check("dequeuing from an empty queue throws an exception", () -> throwsSomething(() -> maker.make().dequeue()));
        check("peeking at an empty queue throws an exception", () -> throwsSomething(() -> maker.make().peek()));
        check("works after being emptied and used again", () -> {
            Queue<Object> q = maker.make();
            q.enqueue(1);
            q.dequeue();
            eq(true, q.isEmpty());
            q.enqueue(2);
            q.enqueue(3);
            eq(2, q.size());
            eq(2, q.dequeue());
            eq(3, q.dequeue());
            eq(true, q.isEmpty());
            throwsSomething(() -> q.dequeue());
        });
        check("interleaved enqueues and dequeues", () -> {
            Queue<Object> q = maker.make();
            q.enqueue(1);
            q.enqueue(2);
            eq(1, q.dequeue());
            q.enqueue(3);
            eq(2, q.dequeue());
            q.enqueue(4);
            eq(3, q.dequeue());
            eq(4, q.dequeue());
        });
        check("holds many items (1000 enqueues, then 1000 dequeues)", () -> {
            Queue<Object> q = maker.make();
            for (int i = 0; i < 1000; i++) q.enqueue(i);
            eq(1000, q.size());
            for (int i = 0; i < 1000; i++) eq(i, q.dequeue());
            eq(true, q.isEmpty());
        });
        check("keeps order when the queue wraps around many times", () -> {
            Queue<Object> q = maker.make();
            int next = 0;
            int expected = 0;
            for (int round = 0; round < 500; round++) {
                for (int i = 0; i < 5; i++) q.enqueue(next++);
                for (int i = 0; i < 4; i++) eq(expected++, q.dequeue());
            }
            while (!q.isEmpty()) eq(expected++, q.dequeue());
            eq(next, expected);
        });
        check("holds Strings and Doubles", () -> {
            Queue<Object> q = maker.make();
            q.enqueue("hello");
            q.enqueue(2.5);
            eq("hello", q.dequeue());
            eq(2.5, q.dequeue());
        });
        check("the iterator goes from the front of the queue to the back", () -> {
            Queue<Object> q = maker.make();
            for (int i = 1; i <= 4; i++) q.enqueue(i);
            String seen = "";
            for (Object x : q) seen += x;
            eq("1234", seen);
            eq(4, q.size());
        });

        report();
        return true;
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            System.out.println(name + ": not found, skipping");
            return null;
        }
    }

    private static void report() {
        if (bad == 0) {
            System.out.println("  all " + total + " checks passed");
        } else {
            System.out.println("  " + bad + " of " + total + " checks FAILED");
        }
        System.out.println();
    }

    private static void check(String name, Body body) {
        total++;
        try {
            body.run();
        } catch (Throwable t) {
            bad++;
            String why = t instanceof AssertionError ? t.getMessage() : "threw " + t;
            System.out.println("  FAIL  " + name + "\n          " + why);
        }
    }

    private static void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    private static void throwsSomething(Body body) {
        try {
            body.run();
        } catch (RuntimeException e) {
            return;
        } catch (Exception e) {
            throw new AssertionError("expected a RuntimeException but got " + e);
        }
        throw new AssertionError("expected an exception but nothing was thrown");
    }
}
