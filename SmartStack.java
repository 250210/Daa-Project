// ============================================================
//   SMART STACK VISUALIZER - Complete Java Project
//   Modules: Undo/Redo | Browser History | Expression Checker
// ============================================================

import java.util.Scanner;

// ─────────────────────────────────────────
//  1. CORE STACK (Base Class)
// ─────────────────────────────────────────
class Stack {
    private String[] stack;
    private int top;
    private int capacity;

    Stack(int capacity) {
        this.capacity = capacity;
        stack = new String[capacity];
        top = -1;
    }

    // Push → O(1)
    void push(String data) {
        if (top == capacity - 1) {
            System.out.println("  [!] Stack Overflow — cannot push \"" + data + "\"");
        } else {
            stack[++top] = data;
            System.out.println("  [+] Pushed: \"" + data + "\"  (top = " + top + ")");
        }
    }

    // Pop → O(1)
    String pop() {
        if (top == -1) {
            System.out.println("  [!] Stack Underflow — stack is empty");
            return null;
        }
        String val = stack[top--];
        System.out.println("  [-] Popped: \"" + val + "\"  (new top = " + top + ")");
        return val;
    }

    // Peek → O(1)
    String peek() {
        if (top == -1) return null;
        return stack[top];
    }

    boolean isEmpty() { return top == -1; }
    boolean isFull()  { return top == capacity - 1; }
    int size()        { return top + 1; }

    // Visual display of current stack
    void display(String label) {
        System.out.println("\n  ┌─ " + label + " ─────────────────");
        if (top == -1) {
            System.out.println("  │  (empty)");
        } else {
            for (int i = top; i >= 0; i--) {
                String arrow = (i == top) ? " ← TOP" : "";
                System.out.printf("  │  [%2d]  %-25s%s%n", i, stack[i], arrow);
            }
        }
        System.out.println("  └──────────────────────────────\n");
    }
}

// ─────────────────────────────────────────
//  2. UNDO / REDO SYSTEM
// ─────────────────────────────────────────
class UndoRedoSystem {
    private Stack undoStack;
    private Stack redoStack;

    UndoRedoSystem() {
        undoStack = new Stack(10);
        redoStack = new Stack(10);
    }

    void doAction(String action) {
        System.out.println("\n  » Action performed: \"" + action + "\"");
        undoStack.push(action);
        // New action clears redo history (like MS Word)
        clearStack(redoStack);
    }

    void undo() {
        System.out.println("\n  » UNDO requested");
        if (undoStack.isEmpty()) {
            System.out.println("  [!] Nothing to undo");
            return;
        }
        String action = undoStack.pop();
        if (action != null) redoStack.push(action);
    }

    void redo() {
        System.out.println("\n  » REDO requested");
        if (redoStack.isEmpty()) {
            System.out.println("  [!] Nothing to redo");
            return;
        }
        String action = redoStack.pop();
        if (action != null) undoStack.push(action);
    }

    private void clearStack(Stack s) {
        while (!s.isEmpty()) s.pop();
    }

    void showState() {
        undoStack.display("Undo Stack");
        redoStack.display("Redo Stack (forward)");
    }
}

// ─────────────────────────────────────────
//  3. BROWSER HISTORY SIMULATION
// ─────────────────────────────────────────
class BrowserHistory {
    private Stack backStack;
    private Stack forwardStack;

    BrowserHistory() {
        backStack    = new Stack(10);
        forwardStack = new Stack(10);
    }

    void visit(String url) {
        System.out.println("\n  » Visiting: " + url);
        backStack.push(url);
        clearStack(forwardStack);   // forward history lost on new visit
        System.out.println("  Current: " + currentPage());
    }

    void back() {
        System.out.println("\n  » BACK button");
        if (backStack.size() <= 1) {
            System.out.println("  [!] No previous page");
            return;
        }
        String page = backStack.pop();
        if (page != null) forwardStack.push(page);
        System.out.println("  Now at: " + currentPage());
    }

    void forward() {
        System.out.println("\n  » FORWARD button");
        if (forwardStack.isEmpty()) {
            System.out.println("  [!] No forward history");
            return;
        }
        String page = forwardStack.pop();
        if (page != null) backStack.push(page);
        System.out.println("  Now at: " + currentPage());
    }

    String currentPage() {
        String p = backStack.peek();
        return (p != null) ? p : "(no page)";
    }

    private void clearStack(Stack s) {
        while (!s.isEmpty()) s.pop();
    }

    void showState() {
        backStack.display("Back Stack (current = TOP)");
        forwardStack.display("Forward Stack");
    }
}

// ─────────────────────────────────────────
//  4. EXPRESSION CHECKER (Bracket Matching)
// ─────────────────────────────────────────
class ExpressionChecker {
    private Stack stack;

    ExpressionChecker() {
        stack = new Stack(50);
    }

    // Time: O(n) | Space: O(n)
    boolean isValid(String expr) {
        System.out.println("\n  Checking: " + expr);
        System.out.println("  " + "─".repeat(40));

        // Reset
        while (!stack.isEmpty()) stack.pop();

        for (int i = 0; i < expr.length(); i++) {
            char ch = expr.charAt(i);

            if (ch == '(' || ch == '{' || ch == '[') {
                System.out.println("  [" + i + "] '" + ch + "'  → Opening bracket → PUSH");
                stack.push(String.valueOf(ch));

            } else if (ch == ')' || ch == '}' || ch == ']') {
                System.out.println("  [" + i + "] '" + ch + "'  → Closing bracket → POP & MATCH");
                if (stack.isEmpty()) {
                    System.out.println("  [!] Stack empty — unmatched '" + ch + "'");
                    return false;
                }
                String top = stack.pop();
                if (top == null || !isMatch(top.charAt(0), ch)) {
                    System.out.println("  [!] Mismatch: '" + top + "' vs '" + ch + "'");
                    return false;
                }
                System.out.println("  [✓] Matched: '" + top + "' ↔ '" + ch + "'");
            } else {
                System.out.println("  [" + i + "] '" + ch + "'  → Not a bracket, skip");
            }
        }

        if (!stack.isEmpty()) {
            System.out.println("  [!] Unclosed brackets remain in stack");
            return false;
        }
        return true;
    }

    private boolean isMatch(char open, char close) {
        return (open == '(' && close == ')')
            || (open == '{' && close == '}')
            || (open == '[' && close == ']');
    }
}

// ─────────────────────────────────────────
//  5. MAIN — Menu-Driven System
// ─────────────────────────────────────────
public class SmartStack {

    static void printHeader(String title) {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.printf("║  %-36s║%n", title);
        System.out.println("╚══════════════════════════════════════╝");
    }

    static void printMenu() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│       SMART STACK VISUALIZER        │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Undo / Redo System              │");
        System.out.println("│  2. Browser History Simulation      │");
        System.out.println("│  3. Expression Checker              │");
        System.out.println("│  4. Core Stack Operations           │");
        System.out.println("│  5. Run Full Demo (All Modules)     │");
        System.out.println("│  0. Exit                            │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.print("  Choose: ");
    }

    // ── Demo: Undo/Redo ──────────────────
    static void demoUndoRedo() {
        printHeader("MODULE 1 — UNDO / REDO SYSTEM");
        UndoRedoSystem editor = new UndoRedoSystem();

        System.out.println("\n  Simulating: MS Word-like editor");
        editor.doAction("Type 'Hello World'");
        editor.doAction("Bold text");
        editor.doAction("Change font size to 16");
        editor.doAction("Insert image");
        editor.showState();

        System.out.println("  --- Pressing Undo 2 times ---");
        editor.undo();
        editor.undo();
        editor.showState();

        System.out.println("  --- Pressing Redo once ---");
        editor.redo();
        editor.showState();
    }

    // ── Demo: Browser History ────────────
    static void demoBrowser() {
        printHeader("MODULE 2 — BROWSER HISTORY SIMULATION");
        BrowserHistory browser = new BrowserHistory();

        System.out.println("\n  Simulating: Chrome-like navigation");
        browser.visit("google.com");
        browser.visit("github.com");
        browser.visit("stackoverflow.com");
        browser.visit("youtube.com");
        browser.showState();

        System.out.println("  --- Clicking Back 2 times ---");
        browser.back();
        browser.back();
        browser.showState();

        System.out.println("  --- Clicking Forward once ---");
        browser.forward();
        browser.showState();

        System.out.println("  --- Visiting a new page (clears forward) ---");
        browser.visit("amazon.in");
        browser.showState();
    }

    // ── Demo: Expression Checker ─────────
    static void demoExpression() {
        printHeader("MODULE 3 — EXPRESSION CHECKER");
        ExpressionChecker checker = new ExpressionChecker();

        String[] tests = {
            "(){}[]",
            "({[]})",
            "(a + b) * [c - {d}]",
            "((()))",
            "([)]",
            "{[}",
            "((unclosed"
        };

        for (String expr : tests) {
            boolean result = checker.isValid(expr);
            System.out.println("  RESULT → " + (result ? "✓ VALID" : "✗ INVALID"));
            System.out.println();
        }
    }

    // ── Demo: Core Stack ─────────────────
    static void demoCore() {
        printHeader("MODULE 4 — CORE STACK (Base Operations)");
        Stack s = new Stack(5);

        System.out.println("\n  Push operations:");
        s.push("Alpha");
        s.push("Beta");
        s.push("Gamma");
        s.push("Delta");
        s.push("Epsilon");
        s.push("Overflow-test");   // Should show overflow

        s.display("Current Stack");

        System.out.println("  Peek: " + s.peek());

        System.out.println("\n  Pop operations:");
        s.pop();
        s.pop();
        s.display("After 2 pops");

        System.out.println("\n  DAA Complexity:");
        System.out.println("  ┌──────────┬────────┬──────────────────────┐");
        System.out.println("  │ Operation│  Time  │ Reason               │");
        System.out.println("  ├──────────┼────────┼──────────────────────┤");
        System.out.println("  │ Push     │  O(1)  │ top++ and assign     │");
        System.out.println("  │ Pop      │  O(1)  │ return and top--     │");
        System.out.println("  │ Peek     │  O(1)  │ read stack[top]      │");
        System.out.println("  │ Search   │  O(n)  │ linear scan          │");
        System.out.println("  │ Space    │  O(n)  │ n = capacity         │");
        System.out.println("  └──────────┴────────┴──────────────────────┘");
    }

    // ── Interactive Menu ─────────────────
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UndoRedoSystem editor   = new UndoRedoSystem();
        BrowserHistory browser  = new BrowserHistory();
        ExpressionChecker exprC = new ExpressionChecker();
        Stack core              = new Stack(10);

        printHeader("SMART STACK VISUALIZER  v1.0");
        System.out.println("  Stack-based real-world simulation");
        System.out.println("  Author: Student Project — DAA");

        while (true) {
            printMenu();
            int choice;
            try { choice = Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { choice = -1; }

            switch (choice) {

                case 1: // ── Undo/Redo ──
                    printHeader("UNDO / REDO SYSTEM");
                    System.out.println("  a) Do action  b) Undo  c) Redo  d) Show state  e) Demo");
                    System.out.print("  Option: ");
                    String opt1 = sc.nextLine().trim().toLowerCase();
                    if (opt1.equals("a")) {
                        System.out.print("  Enter action: "); editor.doAction(sc.nextLine().trim());
                    } else if (opt1.equals("b")) { editor.undo();
                    } else if (opt1.equals("c")) { editor.redo();
                    } else if (opt1.equals("d")) { editor.showState();
                    } else if (opt1.equals("e")) { demoUndoRedo(); }
                    break;

                case 2: // ── Browser ──
                    printHeader("BROWSER HISTORY");
                    System.out.println("  a) Visit URL  b) Back  c) Forward  d) Show state  e) Demo");
                    System.out.print("  Option: ");
                    String opt2 = sc.nextLine().trim().toLowerCase();
                    if (opt2.equals("a")) {
                        System.out.print("  Enter URL: "); browser.visit(sc.nextLine().trim());
                    } else if (opt2.equals("b")) { browser.back();
                    } else if (opt2.equals("c")) { browser.forward();
                    } else if (opt2.equals("d")) { browser.showState();
                    } else if (opt2.equals("e")) { demoBrowser(); }
                    break;

                case 3: // ── Expression ──
                    printHeader("EXPRESSION CHECKER");
                    System.out.print("  Enter expression (e.g. {[()]}): ");
                    String expr = sc.nextLine().trim();
                    boolean valid = exprC.isValid(expr);
                    System.out.println("\n  ══ RESULT: " + (valid ? "✓ VALID EXPRESSION" : "✗ INVALID EXPRESSION") + " ══");
                    break;

                case 4: // ── Core Stack ──
                    printHeader("CORE STACK OPERATIONS");
                    System.out.println("  a) Push  b) Pop  c) Peek  d) Display  e) Demo");
                    System.out.print("  Option: ");
                    String opt4 = sc.nextLine().trim().toLowerCase();
                    if (opt4.equals("a")) {
                        System.out.print("  Value: "); core.push(sc.nextLine().trim());
                    } else if (opt4.equals("b")) { core.pop();
                    } else if (opt4.equals("c")) {
                        String pk = core.peek();
                        System.out.println("  Peek → " + (pk != null ? pk : "empty"));
                    } else if (opt4.equals("d")) { core.display("Stack");
                    } else if (opt4.equals("e")) { demoCore(); }
                    break;

                case 5: // ── Full Demo ──
                    demoCore();
                    demoUndoRedo();
                    demoBrowser();
                    demoExpression();
                    break;

                case 0:
                    System.out.println("\n  Bye! Stack popped to empty. 👋\n");
                    sc.close();
                    return;

                default:
                    System.out.println("  [!] Invalid choice");
            }
        }
    }
}
