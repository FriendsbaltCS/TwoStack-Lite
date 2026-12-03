# Two-Stack Calculator

In this lab you will put the stacks and queues you wrote earlier to work on a real problem: teaching a computer to evaluate arithmetic. You will build a calculator that understands two different notations, one of them using an algorithm invented by Edsger Dijkstra, one of the most famous computer scientists of the twentieth century.

This lab should take roughly **4 to 5 hours**, plus however long it takes to fix any bugs that turn up in your stack and queue classes. (That is a feature of this lab, not a bug: nothing shows you whether a data structure really works like using it for something.)

| Part | What you do | Data structures | Approx. time |
|---|---|---|---|
| 0 | Get your stack and queue ready, and check that they work | your classes | 0.5 to 1 h |
| 1 | Evaluate **postfix** expressions like `3 4 2 * +` | one stack, one queue | 1 h |
| 2 | Evaluate **fully parenthesized** expressions with **Dijkstra's two-stack algorithm** | two stacks, one queue | 1.5 h |
| 3 | Add more operators | | 45 min |
| 4 | Answer the writeup questions | | 30 min |

You will write code in exactly **one file**, `Calculator.java`.

## Background

### Why is this hard?

You know that `1 + 2 * 3` is 7 and not 9. You know that `(1 + 2) * 3` is 9. You learned these rules so long ago that they feel like facts of nature. A computer, though, receives a formula as a flat string of characters, and somebody has to *tell* it how to dig out the structure hiding inside. In the early days of programming this was a real obstacle, and it was a big part of the difficulty of building the first compilers.

### Dijkstra and the stack

In 1961, Edsger Dijkstra, working at the Mathematisch Centrum in Amsterdam on a translator for the programming language ALGOL 60, published his *shunting-yard algorithm* for evaluating formulas with a stack. (It is named for the way it sorts operators, which resembles a railway yard rerouting cars onto different tracks.) At about the same time, the German computer scientists Friedrich Bauer and Klaus Samelson independently worked out the same stack-based idea.

The algorithm you will write in Part 2 is Dijkstra's simpler **two-stack algorithm**. It is only a few lines long, and it is a perfect exercise for a stack.

### Postfix notation

In 1924 the Polish logician Jan Łukasiewicz invented a way of writing formulas with the operator *before* its operands, so that parentheses are never needed. Writing the operator *after* its operands instead gives **postfix** notation, also called **reverse Polish notation (RPN)**:

```
infix (what you write):    3 + 4 * 2
postfix:                   3 4 2 * +
```

Postfix needs no parentheses and no rules about precedence. You just read left to right: when you see a number, put it on a stack; when you see an operator, take its operands off the stack, compute, and put the result back. Hewlett-Packard's calculators made RPN famous, starting with the HP-9100A in 1968 and the HP-35, the first handheld scientific calculator, in 1972.

### It is still how computers work

The Java Virtual Machine, which runs every Java program you have ever written, is a *stack machine*. To see for yourself, put this method in a file `Calc.java`, compile it, and run `javap -c -p Calc`:

```java
static int f(int a, int b, int c) {
    return a * b + c;
}
```

```
0: iload_0      // push a
1: iload_1      // push b
2: imul         // pop two ints, push their product
3: iload_2      // push c
4: iadd         // pop two ints, push their sum
5: ireturn      // pop the result and return it
```

That is `a b * c +`: postfix. By the end of Part 1, you will have written a tiny version of this machine.

## How Expressions Are Written

To keep this lab focused on stacks and queues, there is one simple rule: **every token is separated by one or more spaces.** A token is

- a **number** (anything `Double.parseDouble` can read, including negative numbers such as `-4`: a minus sign stuck to a number is part of the number),
- an **operator**: `+`, `-`, `*`, `/` (and, in Part 3, `%` and `^`),
- a **parenthesis**: `(` or `)`, which is always its own token, or
- (in Part 3) one of the functions `sqrt` or `abs`.

So `( 3 + 4 )` is an expression and `(3+4)` is not (it is a single token that is not a number, and so is an error). Likewise `3 - 4` has a subtraction in it, and `3 -4` is two numbers.

All arithmetic is done with `double` values. Division by zero is *not* an error: Java gives you `Infinity` (or `NaN` for `0 / 0`), and that is fine.

## Getting Started

Create a repository from the starter files:

| File | Status |
|---|---|
| `Stack.java`, `Queue.java` | Provided. The same interfaces you used in class. |
| `Calculator.java` | **Yours.** The only file you will write code in. |
| `Tests.java` | Provided. Tests for the calculator. |
| `CheckStructures.java` | Provided. Tests for your stack and queue classes. |
| `writeup.md` | **Yours.** You create this file (Part 4). |

You will also need your own `ArrayStack.java`, `LinkedListStack.java`, `ArrayQueue.java`, and `LinkedListQueue.java` from the earlier labs. Copy them into this folder. (If you have changed your `Stack.java` or `Queue.java` since, keep your own versions.)

Compile everything with

```
javac *.java
```

The starter code compiles right away, but every method in `Calculator.java` throws an `UnsupportedOperationException`, so all of the tests fail at first. Your job is to turn them green.

You can try the calculator interactively. Each of these reads one expression per line from the keyboard (finish with Ctrl-D, or Ctrl-Z and then Enter on Windows):

```
java Calculator rpn
java Calculator paren
```

## Part 0: Your Stacks and Queues

Your stack and queue classes are about to be used for real, for the first time, by code that you did not write them to handle. This is where hidden bugs come out into the open, and it is much easier to find them *now* than in the middle of debugging a calculator.

`CheckStructures.java` tests the stack and queue classes in your folder on their own. Run it:

```
java CheckStructures
```

```
LinkedListStack
  all 13 checks passed

LinkedListQueue
  FAIL  works after being emptied and used again
          threw java.lang.NullPointerException
  1 of 14 checks FAILED
```

(That is just an example of what the output looks like.) It skips any class it cannot find. Each failure names the thing that went wrong. Fix every failure in the class that you plan to use before you move on. You need **one stack class and one queue class** to finish this lab; it is worth trying to get all four working, because you will be asked to switch between them in the writeup.

Some of the trickiest things to get right: a stack or queue that has to *grow* past its starting size, a queue that is emptied and then used again, and `isEmpty` and `peek` being correct on the very first and the very last operation.

In the rest of the lab, declare your variables using the *interface* type and choose an implementation when you create the object:

```java
Stack<Double> vals = new LinkedListStack<>();
```

## Part 1: Postfix

Complete `Calculator.evalPostfix`. Here it is for `3 4 2 * +`:

| Token | What happens | Stack |
|---|---|---|
| `3` | a number: push it | 3 |
| `4` | a number: push it | 3 4 |
| `2` | a number: push it | 3 4 2 |
| `*` | an operator: pop 2 and 4, push 4 * 2 | 3 8 |
| `+` | an operator: pop 8 and 3, push 3 + 8 | 11 |

When the tokens run out, the one remaining value, 11, is the answer. (The stack is drawn with its top on the right.)

Notice the *order* of the operands: the first value you pop is the **right** operand, and the second is the **left**. For `+` and `*` it makes no difference, but for `10 4 -` it is the difference between 6 and -6.

### What to do

1. **Put the tokens in a queue.** Write `tokenize`: split the string into tokens and `enqueue` each one into a `Queue<String>`, in order. (`String.trim()` and `String.split("\\s+")` will help. Watch out for what `split` does with an empty string.) Why a queue? Because a program is read in the order it was written, and first-in, first-out is exactly that order.
2. **Write `isBinary` and `applyBinary`** for `+`, `-`, `*`, and `/`. A [`switch`](https://github.com/FSBCS/Algorithms/blob/main/Unit%200/ControlFlow.md#switch) on a `String` is a nice way to write `applyBinary`.
3. **Write `evalPostfix`.** Create a `Stack<Double>`. Dequeue tokens one at a time. If the token is an operator, pop two values, apply the operator, and push the result. Otherwise it should be a number: push it. At the end, the stack should hold exactly one value.

### Malformed expressions

For each of these, `evalPostfix` must throw an `IllegalArgumentException`, rather than crashing some other way (for example, with a `NoSuchElementException` from popping an empty stack):

- an empty or blank expression
- an operator without enough operands (`+`, `1 +`)
- too many numbers left over at the end (`1 2`, `1 2 3 +`)
- a token that is not a number or an operator (`abc`, `1 2 $`)

Think about what has to be true *before* you pop. By the way, `Double.parseDouble` throws a `NumberFormatException` when it is given something that is not a number, and a `NumberFormatException` *is a kind of* `IllegalArgumentException`, so one of the cases above may already work.

Run `java Tests rpn` and `java Tests errors` as you go. (The tests for the errors in the *other* parts will keep failing until you get there.)

## Part 2: Dijkstra's Two-Stack Algorithm

Now for the algorithm that gives the lab its name. It evaluates an expression written the way you write it in math class, but with **parentheses around every operation**, so that no rules about precedence are necessary:

```
( 1 + ( ( 2 + 3 ) * ( 4 * 5 ) ) )
```

You need *two* stacks, one for values and one for operators. Read the tokens from left to right:

- If the token is a **number**, push it on the value stack.
- If the token is an **operator**, push it on the operator stack.
- If the token is a **left parenthesis**, ignore it.
- If the token is a **right parenthesis**, an operation has just been completed. Pop one operator and two values, apply the operator, and push the result on the value stack.

When the tokens run out, the one value left on the value stack is the answer. Here is Dijkstra's own example, token by token (stacks are drawn with the top on the right):

| Token | What happens | Value stack | Operator stack |
|---|---|---|---|
| `(` | ignore | | |
| `1` | push value | 1 | |
| `+` | push operator | 1 | + |
| `(` | ignore | 1 | + |
| `(` | ignore | 1 | + |
| `2` | push value | 1 2 | + |
| `+` | push operator | 1 2 | + + |
| `3` | push value | 1 2 3 | + + |
| `)` | pop `+`, pop 3 and 2: push 2 + 3 | 1 5 | + |
| `*` | push operator | 1 5 | + * |
| `(` | ignore | 1 5 | + * |
| `4` | push value | 1 5 4 | + * |
| `*` | push operator | 1 5 4 | + * * |
| `5` | push value | 1 5 4 5 | + * * |
| `)` | pop `*`, pop 5 and 4: push 4 * 5 | 1 5 20 | + * |
| `)` | pop `*`, pop 20 and 5: push 5 * 20 | 1 100 | + |
| `)` | pop `+`, pop 100 and 1: push 1 + 100 | 101 | |

Isn't that nice? The parentheses do all of the thinking: every right parenthesis says "the innermost operation is finished, so do it now". Again, the first value you pop is the **right** operand.

### What to do

Complete `Calculator.evalFullyParenthesized`. You can reuse `tokenize`, `isBinary`, and `applyBinary` from Part 1 exactly as they are. Run `java Calculator paren` to try it, and `java Tests paren` to test it.

### Malformed expressions

For each of these, `evalFullyParenthesized` must throw an `IllegalArgumentException`:

- an empty or blank expression
- an operation with a missing operand (`( 3 + )`, `( + 3 )`)
- parentheses that don't match up (`( 3 + 4`, `( 3 + 4 ) )`, `( 3 4 )`)
- an expression that is not *fully* parenthesized (`3 + 4`, `( 3 + 4 ) * 5`)
- a token that is not a number, an operator, or a parenthesis (`( 3 ? 4 )`, `( x + 4 )`, `(3+4)`)

Once again, think about what has to be true before you pop. And think about what the two stacks look like at the end of an expression that is *not* fully parenthesized: what would be left over?

## Part 3: More Operators

Give the calculator a few more tricks, in *both* `evalPostfix` and `evalFullyParenthesized`:

- Two more binary operators: `%` (remainder) and `^` (power; `Math.pow` will help). For example, `2 10 ^` is 1024 and `( 7 % 4 )` is 3.
- Two **unary** operators (one operand each): `sqrt` and `abs`. Write `isUnary` and `applyUnary`.

In postfix, a unary operator works just like a binary one, except that it pops one value instead of two: `16 sqrt` is 4, and `-3 abs` is 3.

In the fully parenthesized form, a unary function is written `sqrt ( 16 )`, with its own pair of parentheses around its one operand. It is the closing parenthesis that triggers it, just like any other operation. Here is `( 1 + sqrt ( 16 ) )`:

| Token | What happens | Value stack | Operator stack |
| --- | --- | --- | --- |
| `(` | ignore | | |
| `1` | push value | 1 | |
| `+` | push operator | 1 | + |
| `sqrt` | push operator | 1 | + sqrt |
| `(` | ignore | 1 | + sqrt |
| `16` | push value | 1 16 | + sqrt |
| `)` | pop `sqrt`: it takes *one* value. Push sqrt(16) | 1 4 | + |
| `)` | pop `+`: it takes two values. Push 1 + 4 | 5 | |

The same rules about malformed expressions apply: `sqrt` or `abs` with nothing to work on, and so on, must throw an `IllegalArgumentException`. (`sqrt ( -1 )` is not an error: Java gives you `NaN`.)

Run `java Tests more`, and then run **all** the tests with `java Tests`.

## Part 4: Writeup

Create a file named `writeup.md` in your repository and answer these questions. Short answers (a few sentences) are fine, unless the question asks for a table.

1. **Switching.** Which stack and queue classes did you use in `Calculator`? Change your code to use the other versions of both (array instead of linked list, or the reverse). How many lines of `Calculator.java` did you have to change? Why was that possible?
2. **Operand order.** In `evalPostfix`, why does the first value you pop become the *right* operand and not the left? Use `10 4 -` to explain.
3. **Trace.** Make a table, like the ones in this README, for `( ( 1 + 2 ) * ( 3 + 4 ) )`. Show the value stack and the operator stack after every token.
4. **Why a queue?** In Part 1 you put the tokens in a *queue*. What would have happened if you had put them in a *stack* instead and then popped them? Try it on `10 4 -` if you are not sure.
5. **What the parentheses do.** Your Dijkstra evaluator refuses `3 + 4` and `( 3 + 4 ) * 5`. What does that tell you about what the parentheses are doing for the algorithm? What do you think would have to change for it to handle `3 + 4 * 2` correctly, without any parentheses?

## Housekeeping

Make sure that you follow good coding practices. Every method you write should have a clear comment explaining its inputs, outputs, and any additional effects (the starter code shows the style).

Please also test your code *as you go*, and test more than the provided tests do. Passing `Tests.java` does not mean that you are done: the tests I use to grade your work are harder, and include thousands of randomly generated expressions and long sequences of random stack and queue operations. Try some weird expressions of your own.

Do not modify `Tests.java`, `CheckStructures.java`, `Stack.java`, or `Queue.java`.

### What to submit

Your repository should contain `Calculator.java`, your four stack and queue classes, `writeup.md`, and any test files you wrote.

### Collaboration

You may not collaborate with AI on this project in any way.

You may look things up, but you must not simply copy and paste things without understanding them. I would advise you not to look up the answers to this lab: the algorithm is well known, so the answers are out there. In any event, if I doubt that your code is your code, I will ask you to explain it to me. Code you cannot adequately explain does not count as your code.

You may work together, but please do not just copy each other without understanding. And definitely don't copy code you haven't tested.

## Optional Challenges

These are not required, and they are not extra credit. They are here for the curious.

- **Fully parenthesized to postfix.** Dijkstra's algorithm and postfix are closely related. Write `String toPostfix(String expr)` that reads a fully parenthesized expression and returns the postfix form, using a *queue* for the output. Hint: look at what happens at each right parenthesis. Instead of *applying* the operator, what could you do with it?
- **Variables.** Let `x` stand for a number that you pass in, so that you can evaluate `( x * x )` for any `x`.
- **Stack commands.** Add `dup` (duplicate the top of the stack), `swap`, and `drop` to `evalPostfix`, as found on real RPN calculators. Then `5 dup *` is 25.
- **No parentheses at all.** Can you make the calculator evaluate `3 + 4 * 2` correctly with no parentheses? Think about what to do when an operator arrives and there is already a different operator on the stack. (This is what Dijkstra's shunting-yard algorithm does, and it is a good puzzle.)
- **Watch the machine think.** Make your evaluators print both stacks after every token, like the tables in this README.

## Acknowledgments

Dijkstra's two-stack algorithm for evaluating fully parenthesized expressions is presented in Section 1.3 of Robert Sedgewick and Kevin Wayne, *Algorithms* (4th edition), which this unit loosely follows. The shunting-yard algorithm is from E. W. Dijkstra, *Algol 60 translation: An Algol 60 translator for the X1 and making a translator for Algol 60* (Mathematisch Centrum, 1961).
