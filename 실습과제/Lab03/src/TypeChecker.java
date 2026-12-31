// TypeChecker.java
// Static type checker for language S

public class TypeChecker {

    static TypeEnv tenv = new TypeEnv();

    private static class ArrayType extends Type {
        final Type elementType;

        ArrayType(Type elementType) {
            super(elementType + "[]");
            this.elementType = elementType;
        }
    }

    public static Type Check(Command p) {
        if (p instanceof Decl) {
            Decl d = (Decl) p;
            if (tenv.contains(d.id)) {
                error(d, "duplicate variable declaration: " + d.id);
                return Type.ERROR;
            }
            return Check(d, tenv);
        }

        if (p instanceof Function) {
            Function f = (Function) p;
            if (tenv.contains(f.id)) {
                error(f, "duplicate function definition: " + f.id);
                return Type.ERROR;
            }
            return Check(f, tenv);
        }

        if (p instanceof Stmt)
            return Check((Stmt) p, tenv);

        throw new IllegalArgumentException("undefined command");
    }

    public static Type Check(Decl decl, TypeEnv te) {
    //       Γ ⊢ E : t
    //  ---------------------  (the declared variable is added to Γ)
    //  Γ ⊢ t id = E; : t
        if (decl.expr != null) {
            Type initial = Check(decl.expr, te);
            if (initial == Type.ERROR)
                decl.type = Type.ERROR;
            else if (initial != decl.type)
                error(decl, "incorrect initialization to " + decl.id);
        }
        if (decl.type != Type.ERROR) {
            Type binding = decl.arraysize > 0 ? new ArrayType(decl.type) : decl.type;
            te.push(decl.id, binding);
        }
        return decl.type;
    }

    public static Type Check(Function f, TypeEnv te) {
    //  Γ[f ↦ t1→t2, id ↦ t1] ⊢ S : t2
    //  --------------------------------
    //  Γ ⊢ fun t2 f(t1 id) S : t1→t2
        te.push(f.id, new ProtoType(f.type, f.params));
        for (Decl d : f.params)
            te.push(d.id, d.type);

        Type t = Check(f.stmt, te);     // type check the function body

        for (int i = 0; i < f.params.size(); i++)
            te.pop();
        te.pop();                       // pop and push the prototype again

        if (t == f.type) {
            te.push(f.id, new ProtoType(f.type, f.params));
            return f.type;
        }
        error(f, "incorrect return type in function " + f.id);
        return Type.ERROR;
    }

    static void error(Command c, String msg) {
        c.type = Type.ERROR;
        System.err.println("Type error: " + msg);
    }

    static Type Check(Expr e, TypeEnv te) {
        if (e instanceof Value)
            return e.type;

        if (e instanceof Identifier id) {
            Type type = te.get(id);
            if (type == null)
                error(id, "undeclared variable: " + id);
            else if (type instanceof ArrayType)
                error(id, "missing array index: " + id);
            else
                id.type = type;
            return id.type;
        }

        if (e instanceof Array a) {
            Type type = te.get(a.id);
            Type index = Check(a.expr, te);
            if (type == null)
                error(a, "undeclared variable: " + a.id);
            else if (type == Type.ERROR || index == Type.ERROR)
                a.type = Type.ERROR;
            else if (!(type instanceof ArrayType array))
                error(a, "not an array: " + a.id);
            else if (index != Type.INT)
                error(a, "non-int array index: " + a.id);
            else
                a.type = array.elementType;
            return a.type;
        }

        if (e instanceof Binary)
            return Check((Binary) e, te);

        if (e instanceof Unary)
            return Check((Unary) e, te);

        if (e instanceof Call)
            return Check((Call) e, te);

        throw new IllegalArgumentException("undefined operator");
    }

    static Type Check(Unary u, TypeEnv te) {
        Type operand = Check(u.expr, te);
        if (operand == Type.ERROR)
            u.type = Type.ERROR;
        else if (u.op.val.equals("!") && operand != Type.BOOL)
            error(u, "! has non-bool operand");
        else if (u.op.val.equals("-") && operand != Type.INT)
            error(u, "- has non-int operand");
        else
            u.type = operand;
        return u.type;
    }

    static Type Check(Binary b, TypeEnv te) {
        Type left = Check(b.expr1, te);
        Type right = Check(b.expr2, te);
        if (left == Type.ERROR || right == Type.ERROR) {
            b.type = Type.ERROR;
            return b.type;
        }

        boolean same = left == right;
        b.type = switch (b.op.val) {
            case "+", "-", "*", "/" -> same && left == Type.INT ? Type.INT : Type.ERROR;
            case "<", "<=", ">", ">=" ->
                same && (left == Type.INT || left == Type.STRING) ? Type.BOOL : Type.ERROR;
            case "==", "!=" -> same ? Type.BOOL : Type.ERROR;
            case "&", "|" -> same && left == Type.BOOL ? Type.BOOL : Type.ERROR;
            default -> Type.ERROR;
        };
        if (b.type == Type.ERROR)
            error(b, "type error for " + b.op);
        return b.type;
    }

    public static Type Check(Stmt s, TypeEnv te) {
        if (s == null)
            throw new IllegalArgumentException("AST error: null statement");
        if (s instanceof Empty)
            return Type.VOID;
        if (s instanceof Assignment)
            return Check((Assignment) s, te);
        if (s instanceof Stmts)
            return Check((Stmts) s, te);
        if (s instanceof Read)
            return Check((Read) s, te);
        if (s instanceof Print)
            return Check((Print) s, te);
        if (s instanceof If)
            return Check((If) s, te);
        if (s instanceof While)
            return Check((While) s, te);
        if (s instanceof Let)
            return Check((Let) s, te);
        if (s instanceof Call) {            // call statement
            Type t = Check((Call) s, te);
            return (t == Type.ERROR) ? Type.ERROR : Type.VOID;
        }
        if (s instanceof Return)
            return Check((Return) s, te);
        throw new IllegalArgumentException("undefined statement");
    }

    static Type Check(Print p, TypeEnv te) {
    //  Γ ⊢ E : t  ⇒  Γ ⊢ print E : void
        if (Check(p.expr, te) == Type.ERROR)
            error(p, "type error in print");
        else
            p.type = Type.VOID;
        return p.type;
    }

    static Type Check(Read r, TypeEnv te) {
    //  Γ ⊢ id : t (t = int, bool, string)  ⇒  Γ ⊢ read id : void
        Type type = Check(r.id, te);
        if (type == Type.ERROR)
            r.type = Type.ERROR;
        else if (type != Type.INT && type != Type.BOOL && type != Type.STRING)
            error(r, "type error in read");
        else
            r.type = Type.VOID;
        return r.type;
    }

    static Type Check(Return r, TypeEnv te) {
    //  Γ ⊢ E : t  ⇒  Γ ⊢ return E : t
        Type t = Check(r.expr, te);
        if (t == Type.ERROR)
            r.type = Type.ERROR;                // already reported
        else
            r.type = t;
        return r.type;
    }

    static Type Check(Assignment a, TypeEnv te) {
    //  Γ ⊢ id : t,  Γ ⊢ E : t  ⇒  Γ ⊢ id = E : void
        Expr target = a.ar == null ? a.id : a.ar;
        Type left = Check(target, te);
        Type right = Check(a.expr, te);
        if (left == Type.ERROR)
            a.type = Type.ERROR;
        else if (left != right)
            error(a, "mixed mode assignment to " + target);
        else
            a.type = Type.VOID;
        return a.type;
    }

    static Type Check(If c, TypeEnv te) {
    //  Γ ⊢ E : bool,  Γ ⊢ S1 : t,  Γ ⊢ S2 : t  ⇒  Γ ⊢ if E then S1 else S2 : t
        Type condition = Check(c.expr, te);
        Type thenType = Check(c.stmt1, te);
        Type elseType = Check(c.stmt2, te);
        if (condition == Type.ERROR)
            c.type = Type.ERROR;
        else if (condition != Type.BOOL)
            error(c, "non-bool test in condition");
        else if (thenType == Type.ERROR || elseType == Type.ERROR)
            c.type = Type.ERROR;
        else if (thenType != elseType)
            error(c, "different types in branches");
        else
            c.type = thenType;
        return c.type;
    }

    static Type Check(While l, TypeEnv te) {
    //  Γ ⊢ E : bool,  Γ ⊢ S : void  ⇒  Γ ⊢ while (E) S : void
        Type condition = Check(l.expr, te);
        Type body = Check(l.stmt, te);
        if (condition == Type.ERROR)
            l.type = Type.ERROR;
        else if (condition != Type.BOOL)
            error(l, "non-bool test in loop");
        else if (body == Type.ERROR)
            l.type = Type.ERROR;
        else if (body != Type.VOID)
            error(l, "return in loop");
        else
            l.type = Type.VOID;
        return l.type;
    }

    static Type Check(Stmts ss, TypeEnv te) {
    //  Γ ⊢ S1 : void,  Γ ⊢ S2 : t  ⇒  Γ ⊢ S1; S2 : t
        ss.type = Type.VOID;
        for (Stmt stmt : ss.stmts) {
            if (ss.type != Type.VOID && ss.type != Type.ERROR)
                error(ss, "return before last statement");
            Type current = Check(stmt, te);
            if (ss.type != Type.ERROR)
                ss.type = current;
        }
        return ss.type;
    }

    static Type Check(Let l, TypeEnv te) {
    //  Γ ⊢ E : t,  Γ[id ↦ t] ⊢ S : t'  ⇒  Γ ⊢ let t id = E in S end : t'
        boolean valid = addType(l.decls, te);
        try {
            l.type = valid ? Check(l.stmts, te) : Type.ERROR;
            return l.type;
        } finally {
            deleteType(l.decls, te);
        }
    }

    static Type Check(Call c, TypeEnv te) {
    //  Γ(f) = t1→t2,  Γ ⊢ E : t1  ⇒  Γ ⊢ f(E) : t2
        if (!te.contains(c.fid) || !(te.get(c.fid) instanceof ProtoType)) {
            error(c, "undefined function: " + c.fid);
            return Type.ERROR;
        }
        ProtoType p = (ProtoType) te.get(c.fid);
        c.type = p.result;
        if (c.args.size() == p.params.size()) {
            for (int i = 0; i < c.args.size(); i++) {   // match arg types with param types
                Type t1 = Check(c.args.get(i), te);
                Type t2 = p.params.get(i).type;
                if (t1 == Type.ERROR)
                    c.type = Type.ERROR;        // already reported
                else if (t1 != t2)
                    error(c, "argument type does not match parameter in " + c.fid);
            }
        } else
            error(c, "numbers of arguments and parameters do not match in " + c.fid);
        return c.type;
    }

    static Type Check(Raise r, TypeEnv te) {
        //
        // Lab 7: r.eid가 exc 타입으로 선언되어 있어야 한다.
        //
        return Type.VOID;
    }

    static Type Check(Try t, TypeEnv te) {
        //
        // Lab 7: t.eid는 exc 타입, stmt1과 stmt2는 같은 타입이어야 한다.
        //
        return Check(t.stmt1, te);
    }

    public static boolean addType (Decls ds, TypeEnv te) {
        // put the variable decls into the type environment
        boolean ok = true;
        if (ds != null)
            for (Decl decl : ds)
                if (Check(decl, te) == Type.ERROR) {
                    te.push(decl.id, Type.ERROR);
                    ok = false;
                }
        return ok;
    }

    static TypeEnv deleteType(Decls ds, TypeEnv te) {
        if (ds != null)
            for (int i = 0; i < ds.size(); i++)
                te.pop();
        return te;
    }

    public static void main(String args[]) {
        Command command = null;
        Parser parser;
        if (args.length == 0) {
            Lexer.interactive = true;
            System.out.print(">> ");
            parser = new Parser(new Lexer());
        } else {
            System.out.println("Begin type checking... " + args[0]);
            parser = new Parser(new Lexer(args[0]));
        }
        do {
            if (parser.token == Token.EOF) {
                if (args.length > 0) break;
                parser.token = parser.lexer.getToken();
            }
            try {
                command = parser.command();
                if (command == null) break;
                command.type = Check(command);
                System.out.println("Type: " + command.type);
            } catch (Exception e) {
                System.err.println("Error: " + e);
            }
            if (args.length == 0) System.out.print(">> ");
        } while (true);
    }
}
