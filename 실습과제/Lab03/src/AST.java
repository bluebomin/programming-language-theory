// AST.java
// Abstract syntax tree for language S
import java.util.*;

class Indent {
    // print s on a new line, indented by the given level
    public static void display(int level, String s) {
        String tab = "";
        System.out.println();
        for (int i = 0; i < level; i++)
            tab = tab + "  ";
        System.out.print(tab + s);
    }
}

abstract class Command {
    // Command = Decl | Function | Stmt
    Type type = Type.UNDEF;
    public void display(int level) { }
}

class Decls extends ArrayList<Decl> {
    // Decls = Decl*
    Decls() { super(); }
    Decls(Decl d) {
        this.add(d);
    }

    public void display(int level) {
        Indent.display(level, "Decls");
        for (Decl decl : this)
            decl.display(level + 1);
    }
}

class Decl extends Command {
    // Decl = Type type; Identifier id; Expr expr; int arraysize
    Identifier id;
    Expr expr = null;
    int arraysize = 0;

    Decl (String s, Type t) {
        id = new Identifier(s); type = t;
    } // declaration

    Decl (String s, Type t, int n) {
        id = new Identifier(s); type = t; arraysize = n;
    } // array declaration

    Decl (String s, Type t, Expr e) {
        id = new Identifier(s); type = t; expr = e;
    } // declaration with initialization

    public void display(int level) {
        // Lab 2 example
        Indent.display(level, "Decl");
        Indent.display(level + 1, "Type: " + type);
        id.display(level + 1);
        if (arraysize > 0)
            Indent.display(level + 1, "Size: " + arraysize);
        if (expr != null)
            expr.display(level + 1);
    }
}

class Functions extends ArrayList<Function> {
    // Functions = Function*
    public void display(int level) {
    }
}

class Function extends Command  {
    // Function = Type type; Identifier id; Decls params; Stmt stmt
    Identifier id;
    Decls params;
    Stmt stmt;

    Function(String s, Type t) {
        id = new Identifier(s); type = t; params = new Decls(); stmt = null;
    }

    public String toString ( ) {
        return id.toString() + params.toString();
    }

    public void display(int level) {
    }
}

class Type {
    // Type = int | bool | string | fun | array | exc | void
    final static Type INT = new Type("int");
    final static Type BOOL = new Type("bool");
    final static Type STRING = new Type("string");
    final static Type VOID = new Type("void");
    final static Type FUN = new Type("fun");
    final static Type ARRAY = new Type("array");
    final static Type EXC = new Type("exc");
    final static Type UNDEF = new Type("undef");
    final static Type ERROR = new Type("error");

    protected String id;
    protected Type(String s) { id = s; }
    public String toString ( ) { return id; }
}

class ProtoType extends Type {
    // the type of a function: result type and parameters
    Type result;
    Decls params;
    ProtoType (Type t, Decls ds) {
        super(t.id);
        result = t;
        params = ds;
    }
}

abstract class Stmt extends Command {
    // Stmt = Empty | Stmts | Assignment | If | While | Let | Read | Print
    //      | Return | Call | Try | Raise
}

class Empty extends Stmt {
    public void display(int level) {
        Indent.display(level, "Empty");
    }
}

class Stmts extends Stmt {
    // Stmts = Stmt*
    public ArrayList<Stmt> stmts = new ArrayList<Stmt>();

    Stmts() {
        super();
    }

    Stmts(Stmt s) {
        stmts.add(s);
    }

    public void display(int level) {
        Indent.display(level, "Stmts");
        for (Stmt stmt : stmts)
            stmt.display(level + 1);
    }
}

class Assignment extends Stmt {
    // Assignment = Identifier id; Array ar; Expr expr
    Identifier id;
    Array ar = null;
    Expr expr;

    Assignment (Identifier t, Expr e) {
        id = t;
        expr = e;
    }

    Assignment (Array a, Expr e) {
        ar = a;
        expr = e;
    }

    public void display(int level) {
        // Lab 2 example
        Indent.display(level, "Assignment");
        if (ar == null)
            id.display(level + 1);
        else
            ar.display(level + 1);
        expr.display(level + 1);
    }
}

class If extends Stmt {
    // If = Expr expr; Stmt stmt1, stmt2;
    Expr expr;
    Stmt stmt1, stmt2;

    If (Expr t, Stmt tp) {
        expr = t; stmt1 = tp; stmt2 = new Empty( );
    }

    If (Expr t, Stmt tp, Stmt ep) {
        expr = t; stmt1 = tp; stmt2 = ep;
    }

    public void display(int level) {
        Indent.display(level, "If");
        expr.display(level + 1);
        stmt1.display(level + 1);
        stmt2.display(level + 1);
    }
}

class While extends Stmt {
    // While = Expr expr; Stmt stmt;
    Expr expr;
    Stmt stmt;

    While (Expr t, Stmt b) {
        expr = t; stmt = b;
    }

    public void display(int level) {
        Indent.display(level, "While");
        expr.display(level + 1);
        stmt.display(level + 1);
    }
}

class Let extends Stmt {
    // Let = Decls decls; Functions funs; Stmts stmts;
    Decls decls;
    Functions funs;
    Stmts stmts;

    Let(Decls ds, Stmts ss) {
        decls = ds;
        funs = null;
        stmts = ss;
    }

    Let(Decls ds, Functions fs, Stmts ss) {
        decls = ds;
        funs = fs;
        stmts = ss;
    }

    public void display(int level) {
        Indent.display(level, "Let");
        decls.display(level + 1);
        stmts.display(level + 1);
    }
}

class Read extends Stmt {
    // Read = Identifier id
    Identifier id;

    Read (Identifier v) {
        id = v;
    }

    public void display(int level) {
        Indent.display(level, "Read");
        id.display(level + 1);
    }
}

class Print extends Stmt {
    // Print = Expr expr
    Expr expr;

    Print (Expr e) {
        expr = e;
    }

    public void display(int level) {
        Indent.display(level, "Print");
        expr.display(level + 1);
    }
}

class Return extends Stmt {
    // Return = Identifier fid; Expr expr
    Identifier fid;
    Expr expr;

    Return (String s, Expr e) {
        fid = new Identifier(s);
        expr = e;
    }

    public void display(int level) {
    }
}

class Try extends Stmt {
    // Try = Identifier eid; Stmt stmt1; Stmt stmt2;
    Identifier eid;
    Stmt stmt1;
    Stmt stmt2;

    Try(Identifier id, Stmt s1, Stmt s2) {
        eid = id;
        stmt1 = s1;
        stmt2 = s2;
    }

    public void display(int level) {
    }
}

class Raise extends Stmt {
    // Raise = Identifier eid
    Identifier eid;

    Raise(Identifier id) {
        eid = id;
    }

    public void display(int level) {
    }
}

class Exprs extends ArrayList<Expr> {
    // Exprs = Expr*
}

abstract class Expr extends Stmt {
    // Expr = Identifier | Value | Binary | Unary | Call | Array
}

class Call extends Expr {
    // Call = Identifier fid; Exprs args
    Identifier fid;
    Exprs args;

    Call(Identifier id, Exprs a) {
        fid = id;
        args = a;
    }

    public void display(int level) {
    }
}

class Identifier extends Expr {
    // Identifier = String id
    private String id;

    Identifier(String s) { id = s; }

    public String toString( ) { return id; }

    public boolean equals (Object obj) {
        String s = ((Identifier) obj).id;
        return id.equals(s);
    }

    public void display(int level) {
        Indent.display(level, "Identifier: " + id);
    }
}

class Array extends Expr {
    // Array = Identifier id; Expr expr
    Identifier id;
    Expr expr = null;

    Array(Identifier s, Expr e) { id = s; expr = e; }

    public String toString( ) { return id.toString(); }

    public void display(int level) {
    }
}

class Value extends Expr {
    // Value = int | bool | string | array | function
    protected boolean undef = true;
    Object value = null;

    Value(Type t) {
        type = t;
        if (type == Type.INT) value = 0;
        if (type == Type.BOOL) value = false;
        if (type == Type.STRING) value = "";
        undef = false;
    }

    Value(Object v) {
        if (v instanceof Integer) type = Type.INT;
        if (v instanceof Boolean) type = Type.BOOL;
        if (v instanceof String) type = Type.STRING;
        if (v instanceof Function) type = Type.FUN;
        if (v instanceof Value[]) type = Type.ARRAY;
        value = v; undef = false;
    }

    Object value() { return value; }

    int intValue( ) {
        if (value instanceof Integer)
            return ((Integer) value).intValue();
        else return 0;
    }

    boolean boolValue( ) {
        if (value instanceof Boolean)
            return ((Boolean) value).booleanValue();
        else return false;
    }

    String stringValue ( ) {
        if (value instanceof String)
            return (String) value;
        else return "";
    }

    Function funValue ( ) {
        if (value instanceof Function)
            return (Function) value;
        else return null;
    }

    Value[] arrValue ( ) {
        if (value instanceof Value[])
            return (Value[]) value;
        else return null;
    }

    Type type ( ) { return type; }

    public String toString( ) {
        if (type == Type.INT) return "" + intValue();
        if (type == Type.BOOL) return "" + boolValue();
        if (type == Type.STRING) return "" + stringValue();
        if (type == Type.FUN) return "" + funValue();
        if (type == Type.ARRAY) return "" + Arrays.toString(arrValue());
        return "undef";
    }

    public void display(int level) {
        Indent.display(level, "Value: " + this);
    }
}

class Binary extends Expr {
    // Binary = Operator op; Expr expr1; Expr expr2;
    Operator op;
    Expr expr1, expr2;

    Binary (Operator o, Expr e1, Expr e2) {
        op = o; expr1 = e1; expr2 = e2;
    }

    public void display(int level) {
        // Lab 2 example
        Indent.display(level, "Binary");
        op.display(level + 1);
        expr1.display(level + 1);
        expr2.display(level + 1);
    }
}

class Unary extends Expr {
    // Unary = Operator op; Expr expr
    Operator op;
    Expr expr;

    Unary (Operator o, Expr e) {
        op = o;
        expr = e;
    }

    public void display(int level) {
        Indent.display(level, "Unary");
        op.display(level + 1);
        expr.display(level + 1);
    }
}

class Operator {
    String val;

    Operator (String s) {
        val = s;
    }

    public String toString( ) {
        return val;
    }

    public boolean equals(Object obj) {
        return val.equals(obj);
    }

    public void display(int level) {
        Indent.display(level, "Operator: " + val);
    }
}
