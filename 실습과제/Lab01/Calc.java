// Calc.java
// Recursive descent parser / calculator (Lab 1)
//
// <command> -> <expr> '\n'
// <expr>    -> <bexp> { & <bexp> | '|' <bexp> }
// <bexp>    -> <aexp> [ <relop> <aexp> ]
// <relop>   -> == | != | < | > | <= | >=
// <aexp>    -> <term> { + <term> | - <term> }
// <term>    -> <factor> { * <factor> | / <factor> }
// <factor>  -> - <factor> | ! <factor> | <number> | true | false | ( <expr> )
// <number>  -> <digit> { <digit> }
import java.io.*;

class Calc {
    int token; int value; int ch;
    private PushbackInputStream input;
    final int NUMBER = 256, TRUE = 257, FALSE = 258;
    final int EQ = 259, NE = 260, LE = 261, GE = 262;   // ==  !=  <=  >=

    Calc(PushbackInputStream is) {
        input = is;
    }

    int getToken( ) { // returns the next token
        while (true) {
            try {
                ch = input.read();
                if (ch == ' ' || ch == '\t' || ch == '\r') ;
                else if (Character.isDigit(ch)) {
                    value = number();
                    input.unread(ch);
                    return NUMBER;
                }
                else if (Character.isLetter(ch)) {   // true, false
                    String s = "";
                    while (Character.isLetter(ch)) {
                        s += (char) ch;
                        ch = input.read();
                    }
                    input.unread(ch);
                    if (s.equals("true")) return TRUE;
                    if (s.equals("false")) return FALSE;
                    return '?';
                }
                else if (ch == '=' || ch == '!' || ch == '<' || ch == '>') {
                    int c = ch;
                    ch = input.read();
                    if (ch == '=') {
                        if (c == '=') return EQ;
                        if (c == '!') return NE;
                        if (c == '<') return LE;
                        return GE;
                    }
                    input.unread(ch);
                    return c;                       // !  <  >  (or a single =)
                }
                else return ch;                     // other characters
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    private int number( ) {
    // <number> -> <digit> { <digit> }
        int result = ch - '0';
        try {
            ch = input.read();
            while (Character.isDigit(ch)) {
                result = 10 * result + ch - '0';
                ch = input.read();
            }
        } catch (IOException e) {
            System.err.println(e);
        }
        return result;
    }

    void error( ) {
        System.out.println("parse error : " + tokenName(token));
        throw new RuntimeException("parse error");
    }

    String tokenName(int t) {
        switch (t) {
        case NUMBER: return "number";
        case TRUE: return "true";
        case FALSE: return "false";
        case EQ: return "==";
        case NE: return "!=";
        case LE: return "<=";
        case GE: return ">=";
        case '\n': return "newline";
        default: return "" + (char) t;
        }
    }

    void match(int c) {
        if (token == c)
            token = getToken();
        else error();
    }

    void command( ) {
    // <command> -> <expr> '\n'
        try {
            Object result = expr();
            if (token == '\n')   // end the parse and print the result
                System.out.println(result);
            else error();
        } catch (ClassCastException e) {
            System.out.println("type error");
        } catch (RuntimeException e) {
            // parse error: already reported
        }
        while (token != '\n' && token != -1)    // skip the rest of the line
            token = getToken();
    }

    Object expr( ) {
    // <expr> -> <bexp> { & <bexp> | '|' <bexp> }
        Object result = bexp();
        while (token == '&' || token == '|') {
            int op = token;
            match(op);
            boolean right = (Boolean) bexp();
            boolean left = (Boolean) result;
            result = (op == '&') ? left & right : left | right;
        }
        return result;
    }

    Object bexp( ) {
    // <bexp> -> <aexp> [ <relop> <aexp> ]
        Object result = aexp();
        if (token == EQ || token == NE || token == '<' || token == '>'
                || token == LE || token == GE) {
            int op = token;
            match(op);
            Object right = aexp();

            // 정수끼리 또는 논리값끼리 같은지 비교한다.
            if (op == EQ || op == NE) {
                if (result.getClass() != right.getClass())
                    throw new ClassCastException();
                boolean equal = result.equals(right);
                return (op == EQ) ? equal : !equal;
            }

            int a = (Integer) result;
            int b = (Integer) right;
            switch (op) {
            case '<': return a < b;
            case '>': return a > b;
            case LE:  return a <= b;
            case GE:  return a >= b;
            }
        }
        return result;
    }

    Object aexp( ) {
    // <aexp> -> <term> { + <term> | - <term> }
        Object result = term();
        while (token == '+' || token == '-') {
            int op = token;
            match(op);
            int right = (Integer) term();
            int left = (Integer) result;
            result = (op == '+') ? left + right : left - right;
        }
        return result;
    }

    Object term( ) {
    // <term> -> <factor> { * <factor> | / <factor> }
        Object result = factor();
        while (token == '*' || token == '/') {
            int op = token;
            match(op);
            int right = (Integer) factor();
            int left = (Integer) result;
            result = (op == '*') ? left * right : left / right;
        }
        return result;
    }

    Object factor( ) {
    // <factor> -> - <factor> | ! <factor> | <number> | true | false | ( <expr> )
        Object result = null;
        if (token == '-') {
            match('-');
            result = -(Integer) factor();
        }
        else if (token == '!') {
            match('!');
            result = !(Boolean) factor();
        }
        else if (token == TRUE || token == FALSE) {
            result = (token == TRUE);
            match(token);
        }
        else if (token == '(') {
            match('(');
            result = expr();
            match(')');
        }
        else if (token == NUMBER) {
            result = value;
            match(NUMBER);
        }
        else error();
        return result;
    }

    void parse( ) {
        token = getToken();      // get the first token
        if (token == -1) System.exit(0);
        command();               // call the parsing command
    }

    public static void main(String args[]) {
        Calc calc = new Calc(new PushbackInputStream(System.in));
        while (true) {
            System.out.print(">> ");
            calc.parse();
        }
    }
}
