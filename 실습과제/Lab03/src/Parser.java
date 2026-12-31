// Parser.java
// Recursive descent parser for language S
//
// <expr>    -> <bexp> { & <bexp> | '|' <bexp> }
// <bexp>    -> <aexp> [ <relop> <aexp> ]
// <relop>   -> == | != | < | > | <= | >=
// <aexp>    -> <term> { + <term> | - <term> }
// <term>    -> <factor> { * <factor> | / <factor> }
// <factor>  -> - <factor> | ! <factor> | <primary>
// <primary> -> number | strliteral | true | false
//            | id | id(<args>) | id[<expr>] | ( <expr> )

public class Parser {
    Token token;          // current token
    Lexer lexer;
    String funId = "";

    public Parser(Lexer scan) {
        lexer = scan;
        token = lexer.getToken(); // get the first token
    }

    private String match(Token t) {
        String value = token.value();
        if (token == t)
            token = lexer.getToken();
        else
            error(t);
        return value;
    }

    private void error(Token tok) {
        System.err.println("Syntax error: " + tok + " --> " + token);
        token = lexer.getToken();
    }

    private void error(String tok) {
        System.err.println("Syntax error: " + tok + " --> " + token);
        token = lexer.getToken();
    }

    public Command command() {
    // <command> -> <decl> | <function> | <stmt>
        if (isType()) {
            Decl d = decl();
            return d;
        }
        // Lab 6: fun 토큰이면 함수 정의를 파싱한다.
        if (token != Token.EOF) {
            Stmt s = stmt();
            return s;
        }
        return null;
    }

    private Decl decl() {
    // <decl> -> <type> id [=<expr>];
    //         | <type> id[n];             (array)
        Type t = type();
        String id = match(Token.ID);
        Decl d = null;
        if (token == Token.ASSIGN) {
            match(Token.ASSIGN);
            Expr e = expr();
            d = new Decl(id, t, e);
        } else if (token == Token.LBRACKET) {
            match(Token.LBRACKET);
            int size = Integer.parseInt(match(Token.NUMBER));
            match(Token.RBRACKET);
            if (size == 0)
                throw new IllegalArgumentException("array size must be positive: " + id);
            d = new Decl(id, t, size);
        } else
            d = new Decl(id, t);

        match(Token.SEMICOLON);
        return d;
    }

    private Decls decls () {
    // <decls> -> {<decl>}
        Decls ds = new Decls ();
        while (isType()) {
            Decl d = decl();
            ds.add(d);
        }
        return ds;
    }

    private Function function() {
    // <function> -> fun <type> id(<params>) <stmt>
        match(Token.FUN);
        Type t = type();
        String str = match(Token.ID);
        funId = str;
        Function f = new Function(str, t);
        match(Token.LPAREN);
        if (token != Token.RPAREN)
            f.params = params();
        match(Token.RPAREN);
        Stmt s = stmt();
        f.stmt = s;
        return f;
    }

    private Decls params() {
    // <params> -> <type> id {, <type> id}
        Decls params = new Decls();
        //
        // Lab 6: 매개변수 선언들을 파싱하여 params에 추가한다.
        //
        return params;
    }

    private Functions functions() {
    // <functions> -> {<function>}
        Functions fs = new Functions();
        //
        // Lab 6 (선택): let 블록 안의 함수 정의들을 파싱한다.
        //
        return fs;
    }

    private Type type () {
    // <type> -> int | bool | void | string | exc
        Type t = null;
        switch (token) {
        case INT:
            t = Type.INT; break;
        case BOOL:
            t = Type.BOOL; break;
        case VOID:
            t = Type.VOID; break;
        case STRING:
            t = Type.STRING; break;
        default:
            error("int | bool | void | string");
            return null;
        }
        match(token);
        return t;
    }

    private Stmt stmt() {
    // <stmt> -> <block> | <assignment> | <ifStmt> | <whileStmt> | ...
        Stmt s = new Empty();
        switch (token) {
        case SEMICOLON:
            match(Token.SEMICOLON); return s;
        case LBRACE:
            match(Token.LBRACE);
            s = stmts();
            match(Token.RBRACE);
            return s;
        case IF:     // if statement
            s = ifStmt(); return s;
        case WHILE:  // while statement
            s = whileStmt(); return s;
        case ID:     // assignment or call
            s = assignment(); return s;
        case LET:    // let statement
            s = letStmt(); return s;
        case READ:   // read statement
            s = readStmt(); return s;
        case PRINT:  // print statement
            s = printStmt(); return s;
        case DO:
            return doWhileStmt();
        case FOR:
            return forStmt();
        // Lab 7: raise 문, try 문
        default:
            error("Illegal stmt"); return null;
        }
    }

    private Stmts stmts () {
    // <stmts> -> {<stmt>}
        Stmts ss = new Stmts();
        while ((token != Token.RBRACE) && (token != Token.END) && (token != Token.EOF))
            ss.stmts.add(stmt());
        return ss;
    }

    private Let letStmt () {
    // <letStmt> -> let <decls> [<functions>] in <stmts> end;
        match(Token.LET);
        Decls ds = decls();
        Functions fs = null;
        // Lab 6 (선택): if (token == Token.FUN) fs = functions();
        match(Token.IN);
        Stmts ss = stmts();
        match(Token.END);
        match(Token.SEMICOLON);
        return new Let(ds, fs, ss);
    }

    private Read readStmt() {
    // <readStmt> -> read id;
        match(Token.READ);
        Identifier id = new Identifier(match(Token.ID));
        match(Token.SEMICOLON);
        return new Read(id);
    }

    private Print printStmt() {
    // <printStmt> -> print <expr>;
        match(Token.PRINT);
        Expr e = expr();
        match(Token.SEMICOLON);
        return new Print(e);
    }


    private Stmt assignment() {
    // <assignment> -> id = <expr>;
    //               | id[<expr>] = <expr>;    (array)
    //               | id(<args>);             (call)
        Identifier id = new Identifier(match(Token.ID));
        // Lab 6: if (token == Token.LPAREN) return call(id);
        Array element = token == Token.LBRACKET ? arrayElement(id) : null;
        match(Token.ASSIGN);
        Expr e = expr();
        match(Token.SEMICOLON);
        return element == null ? new Assignment(id, e) : new Assignment(element, e);
    }

    private Array arrayElement(Identifier id) {
        match(Token.LBRACKET);
        Expr index = expr();
        match(Token.RBRACKET);
        return new Array(id, index);
    }

    private Call call(Identifier id) {
    // <call> -> id(<args>);
        //
        // Lab 6: 함수 호출문을 파싱하여 Call AST를 리턴한다.
        //
        error("함수 호출문 미구현 (Lab 6)");
        return null;
    }

    private If ifStmt () {
    // <ifStmt> -> if (<expr>) then <stmt> [else <stmt>]
        match(Token.IF);
        match(Token.LPAREN);
        Expr e = expr();
        match(Token.RPAREN);
        match(Token.THEN);
        Stmt s1 = stmt();
        Stmt s2 = new Empty();
        if (token == Token.ELSE) {
            match(Token.ELSE);
            s2 = stmt();
        }
        return new If(e, s1, s2);
    }

    private While whileStmt () {
    // <whileStmt> -> while (<expr>) <stmt>
        match(Token.WHILE);
        match(Token.LPAREN);
        Expr condition = expr();
        match(Token.RPAREN);
        Stmt body = stmt();
        return new While(condition, body);
    }

    private Stmts doWhileStmt () {
    // <doWhileStmt> -> do <stmt> while (<expr>);
        match(Token.DO);
        Stmt body = stmt();
        match(Token.WHILE);
        match(Token.LPAREN);
        Expr condition = expr();
        match(Token.RPAREN);
        match(Token.SEMICOLON);

        Stmts loop = new Stmts(body);
        loop.stmts.add(new While(condition, body));
        return loop;
    }

    private Let forStmt () {
    // <forStmt> -> for (<type> id = <expr>; <expr>; id = <expr>) <stmt>
        match(Token.FOR);
        match(Token.LPAREN);
        Type t = type();
        String id = match(Token.ID);
        match(Token.ASSIGN);
        Decl init = new Decl(id, t, expr());
        match(Token.SEMICOLON);

        Expr condition = expr();
        match(Token.SEMICOLON);
        Identifier target = new Identifier(match(Token.ID));
        match(Token.ASSIGN);
        Assignment update = new Assignment(target, expr());
        match(Token.RPAREN);

        Stmts body = new Stmts(stmt());
        body.stmts.add(update);
        While loop = new While(condition, body);
        return new Let(new Decls(init), new Stmts(loop));
    }

    private Raise raiseStmt() {
    // <raiseStmt> -> raise id;
        //
        // Lab 7: raise 문을 파싱하여 Raise AST를 리턴한다.
        //
        error("raise 문 미구현 (Lab 7)");
        return null;
    }

    private Try tryStmt() {
    // <tryStmt> -> try <stmt> catch (id) <stmt>
        //
        // Lab 7: try 문을 파싱하여 Try AST를 리턴한다.
        //
        error("try 문 미구현 (Lab 7)");
        return null;
    }

    private Expr expr () {
    // <expr> -> <bexp> { & <bexp> | '|' <bexp> }
        Expr e = bexp();
        while (token == Token.AND || token == Token.OR) {
            Operator op = new Operator(match(token));
            Expr right = bexp();
            e = new Binary(op, e, right);
        }
        return e;
    }

    private Expr bexp() {
    // <bexp> -> <aexp> [ <relop> <aexp> ]
        Expr e = aexp();
        if (token == Token.EQUAL || token == Token.NOTEQ ||
            token == Token.LT || token == Token.GT ||
            token == Token.LTEQ || token == Token.GTEQ) {
            Operator op = new Operator(match(token));
            Expr right = aexp();
            e = new Binary(op, e, right);
        }
        return e;
    }

    private Expr aexp () {
    // <aexp> -> <term> { + <term> | - <term> }
        Expr e = term();
        while (token == Token.PLUS || token == Token.MINUS) {
            Operator op = new Operator(match(token));
            Expr t = term();
            e = new Binary(op, e, t);
        }
        return e;
    }

    private Expr term () {
    // <term> -> <factor> { * <factor> | / <factor> }
        Expr t = factor();
        while (token == Token.MULTIPLY || token == Token.DIVIDE) {
            Operator op = new Operator(match(token));
            Expr f = factor();
            t = new Binary(op, t, f);
        }
        return t;
    }

    private Expr factor() {
    // <factor> -> - <factor> | ! <factor> | <primary>
        if (token == Token.MINUS || token == Token.NOT) {
            Operator op = new Operator(match(token));
            return new Unary(op, factor());
        }
        return primary();
    }

    private Expr primary() {
    // <primary> -> number | strliteral | true | false
    //            | id | id(<args>) | id[<expr>] | ( <expr> )
        Expr e = null;
        switch (token) {
        case ID:
            Identifier v = new Identifier(match(Token.ID));
            e = token == Token.LBRACKET ? arrayElement(v) : v;
            break;
        case NUMBER: case STRLITERAL:
            e = literal();
            break;
        case TRUE: case FALSE:
            e = new Value(token == Token.TRUE);
            match(token);
            break;
        case LPAREN:
            match(Token.LPAREN);
            e = expr();
            match(Token.RPAREN);
            break;
        default:
            error("Identifier | Literal");
        }
        return e;
    }

    private Exprs arguments() {
    // <args> -> [ <expr> {, <expr> } ]
        Exprs es = new Exprs();
        while (token != Token.RPAREN) {
            es.add(expr());
            if (token == Token.COMMA)
                match(Token.COMMA);
            else if (token != Token.RPAREN) {
                error("Exprs");
                break;
            }
        }
        return es;
    }

    private Value literal( ) {
        String s = null;
        switch (token) {
        case NUMBER:
            s = match(Token.NUMBER);
            return new Value(Integer.parseInt(s));
        case STRLITERAL:
            s = match(Token.STRLITERAL);
            return new Value(s);
        default:
            throw new IllegalArgumentException("no literal");
        }
    }

    private boolean isType( ) {
        switch(token) {
        case INT: case BOOL: case STRING:
            return true;
        default:
            return false;
        }
    }

    public static void main(String args[]) {
        Parser parser;
        Command command = null;
        if (args.length == 0) {
            System.out.print(">> ");
            Lexer.interactive = true;
            parser = new Parser(new Lexer());
            do {
                if (parser.token == Token.EOF)
                    parser.token = parser.lexer.getToken();

                try {
                    command = parser.command();
                    if (command != null) command.display(0);    // display AST
                } catch (Exception e) {
                    System.err.println(e);
                }
                System.out.print("\n>> ");
            } while (true);
        }
        else {
            System.out.println("Begin parsing... " + args[0]);
            parser = new Parser(new Lexer(args[0]));
            do {
                if (parser.token == Token.EOF)
                    break;

                try {
                    command = parser.command();
                    if (command != null) command.display(0);    // display AST
                } catch (Exception e) {
                    System.err.println(e);
                }
            } while (command != null);
            System.out.println();
        }
    } // main
} // Parser
