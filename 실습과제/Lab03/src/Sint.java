// Sint.java
// Interpreter for language S
import java.util.Scanner;


public class Sint {
    static Scanner sc = new Scanner(System.in);
    static State state = new State();

    State Eval(Command c, State state) {
        if (c instanceof Decl) {
            Decls decls = new Decls();
            decls.add((Decl) c);
            return allocate(decls, state);
        }
        if (c instanceof Stmt)
            return Eval((Stmt) c, state);

        throw new IllegalArgumentException("no command");
    }

    State Eval(Stmt s, State state) {
        if (s instanceof Empty)
            return Eval((Empty)s, state);
        if (s instanceof Assignment)
            return Eval((Assignment)s, state);
        if (s instanceof If)
            return Eval((If)s, state);
        if (s instanceof While)
            return Eval((While)s, state);
        if (s instanceof Stmts)
            return Eval((Stmts)s, state);
        if (s instanceof Let)
            return Eval((Let)s, state);
        if (s instanceof Read)
            return Eval((Read)s, state);
        if (s instanceof Print)
            return Eval((Print)s, state);
        throw new IllegalArgumentException("no statement");
    }

    // call without return value
    State Eval(Call c, State state) {
        //
        // Lab 6: 반환값이 없는 함수 호출을 구현한다.
        //
        return state;
    }

    // value-returning call
    Value V (Call c, State state) {
        Value v = state.get(c.fid);             // find the function
        Function f = v.funValue();
        State s = newFrame(state, c, f);        // create a new frame on the stack
        s = Eval(f.stmt, s);                    // interpret the body
        v = s.get(new Identifier("return"));    // get the return value
        s = deleteFrame(s, c, f);               // delete the frame
        return v;
    }

    State Eval(Return r, State state) {
        Value v = V(r.expr, state);
        return state.set(new Identifier("return"), v);
    }

    State newFrame (State state, Call c, Function f) {
        //
        // Lab 6: (1) 인자 값들을 계산한다.
        //        (2) 형식 매개변수들을 위한 엔트리를 추가하고 인자 값을 전달한다.
        //
        state.push(new Identifier("return"), null); // entry for the return value
        return state;
    }

    State deleteFrame (State state, Call c, Function f) {
        state.pop();                            // pop the return value
        //
        // Lab 6: 매개변수 엔트리들을 제거한다.
        //
        return state;
    }

    State Eval(Raise r, State state) {
        //
        // Lab 7: SException을 던진다.
        //
        return state;
    }

    State Eval(Try t, State state) {
        //
        // Lab 7: stmt1을 실행하다가 SException이 발생하면
        //        (1) 상태를 try 시작 시점의 높이로 되돌리고
        //        (2) 예외 이름이 같으면 stmt2를 실행, 다르면 다시 던진다.
        //
        return Eval(t.stmt1, state);
    }

    State Eval(Empty s, State state) {
        return state;
    }

    State Eval(Assignment a, State state) {
        Value v = V(a.expr, state);
        if (a.ar == null)
            return state.set(a.id, v);

        Value[] elements = V(a.ar.id, state).arrValue();
        int index = V(a.ar.expr, state).intValue();
        elements[index] = v;
        return state;
    }

    State Eval(Read r, State state) {
        Value old = state.get(r.id);
        if (old == null)
            throw new IllegalArgumentException("undefined variable in read: " + r.id);
        if (old.type == Type.INT)
            state.set(r.id, new Value(sc.nextInt()));
        else if (old.type == Type.BOOL)
            state.set(r.id, new Value(sc.nextBoolean()));
        else if (old.type == Type.STRING)
            state.set(r.id, new Value(sc.next()));
        return state;
    }

    State Eval(Print p, State state) {
        System.out.println(V(p.expr, state));
        return state;
    }

    State Eval(Stmts ss, State state) {
        for (Stmt s : ss.stmts) {
            state = Eval(s, state);
            if (s instanceof Return)
                return state;
        }
        return state;
    }

    State Eval(If c, State state) {
        if (V(c.expr, state).boolValue( ))
            return Eval(c.stmt1, state);
        else
            return Eval(c.stmt2, state);
    }

    State Eval(While l, State state) {
        while (V(l.expr, state).boolValue( ))
            state = Eval(l.stmt, state);
        return state;
    }

    State Eval(Let l, State state) {
        State s = allocate(l.decls, state);
        // Lab 6 (선택): 지역 함수(l.funs)들을 상태에 추가한다.
        s = Eval(l.stmts, s);
        // Lab 6 (선택): 지역 함수 엔트리들을 제거한다.
        return free(l.decls, s);
    }

    State allocate (Decls ds, State state) {
        for (Decl decl : ds) {
            Value initial;
            if (decl.arraysize > 0) {
                Value[] elements = new Value[decl.arraysize];
                for (int i = 0; i < elements.length; i++)
                    elements[i] = new Value(decl.type);
                initial = new Value(elements);
            } else {
                initial = decl.expr == null ? new Value(decl.type) : V(decl.expr, state);
            }
            state.push(decl.id, initial);
        }
        return state;
    }

    State free (Decls ds, State state) {
        for (int i = 0; i < ds.size(); i++)
            state.pop();
        return state;
    }

    private int compare(Value v1, Value v2) {
        if (v1.type == Type.INT && v2.type == Type.INT)
            return Integer.compare(v1.intValue(), v2.intValue());
        if (v1.type == Type.STRING && v2.type == Type.STRING)
            return v1.stringValue().compareTo(v2.stringValue());
        throw new IllegalArgumentException("expected two integers or two strings");
    }

    Value binaryOperation(Operator op, Value v1, Value v2) {
        check(!v1.undef && !v2.undef, "reference to undef value");
        switch (op.val) {
        case "+":
            return new Value(v1.intValue() + v2.intValue());
        case "-":
            return new Value(v1.intValue() - v2.intValue());
        case "*":
            return new Value(v1.intValue() * v2.intValue());
        case "/":
            return new Value(v1.intValue() / v2.intValue());
        case "==":
            return new Value(v1.value().equals(v2.value()));
        case "!=":
            return new Value(!v1.value().equals(v2.value()));
        case "<":
            return new Value(compare(v1, v2) < 0);
        case "<=":
            return new Value(compare(v1, v2) <= 0);
        case ">":
            return new Value(compare(v1, v2) > 0);
        case ">=":
            return new Value(compare(v1, v2) >= 0);
        case "&":
            return new Value(v1.boolValue() & v2.boolValue());
        case "|":
            return new Value(v1.boolValue() | v2.boolValue());
        default:
            throw new IllegalArgumentException("no operation: " + op.val);
        }
    }


    Value unaryOperation(Operator op, Value v) {
        check( !v.undef, "reference to undef value");
        switch (op.val) {
        case "!":
            return new Value(!v.boolValue( ));
        case "-":
            return new Value(-v.intValue( ));
        default:
            throw new IllegalArgumentException("no operation: " + op.val);
        }
    }

    static void check(boolean test, String msg) {
        if (test) return;
        System.err.println(msg);
    }

    Value V(Expr e, State state) {
        if (e instanceof Value)
            return (Value) e;

        if (e instanceof Identifier) {
            Identifier v = (Identifier) e;
            Value val = state.get(v);
            if (val == null)
                throw new IllegalArgumentException("undefined variable: " + v);
            return val;
        }

        if (e instanceof Array) {
            Array a = (Array) e;
            Value[] elements = V(a.id, state).arrValue();
            int index = V(a.expr, state).intValue();
            return elements[index];
        }

        if (e instanceof Binary) {
            Binary b = (Binary) e;
            Value v1 = V(b.expr1, state);
            Value v2 = V(b.expr2, state);
            return binaryOperation (b.op, v1, v2);
        }

        if (e instanceof Unary) {
            Unary u = (Unary) e;
            Value v = V(u.expr, state);
            return unaryOperation(u.op, v);
        }

        throw new IllegalArgumentException("no operation");
    }

    // type check a command before interpreting it
    static Type typeCheck(Command command) {
        return TypeChecker.Check(command);
    }

    // parse, type check and interpret commands
    static void run(Parser parser, Sint sint, boolean interactive) {
        Command command = null;
        do {
            if (parser.token == Token.EOF) {
                if (!interactive) break;
                parser.token = parser.lexer.getToken();
            }

            Type checkedType;
            try {
                command = parser.command();
                if (command == null) {
                    if (interactive) { System.out.print(">> "); continue; }
                    break;
                }
                checkedType = typeCheck(command);
            } catch (Exception e) {
                System.err.println(e);
                if (interactive) System.out.print(">> ");
                continue;
            }

            if (checkedType != Type.ERROR) {
                int top = state.size();
                try {
                    state = sint.Eval(command, state);
                } catch (Exception e) {
                    System.err.println(e);
                    while (state.size() > top)  // restore the state
                        state.pop();
                    if (command instanceof Decl)
                        TypeChecker.tenv.pop();
                }
            }
            if (interactive) System.out.print(">> ");
        } while (true);
    }

    public static void main(String args[]) {
        Sint sint = new Sint();
        if (args.length == 0) {
            Lexer.interactive = true;
            System.out.println("Language S Interpreter 2026");
            System.out.print(">> ");
            run(new Parser(new Lexer()), sint, true);
        }
        else {
            System.out.println("Begin interpreting... " + args[0]);
            run(new Parser(new Lexer(args[0])), sint, false);
        }
    }
}
