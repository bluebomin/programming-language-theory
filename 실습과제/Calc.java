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
        //
        // 논리 연산 &, | 를 추가한다.
        //
        return result;
    }

    Object bexp( ) {
    // <bexp> -> <aexp> [ <relop> <aexp> ]
        Object result = aexp();
        //
        // 관계 연산 ==, !=, <, >, <=, >= 를 추가한다.
        //
        return result;
    }

    Object aexp( ) {
    // <aexp> -> <term> { + <term> | - <term> }
        Object result = term();
        while (token == '+'
               ) {
            match('+');
            result = (Integer) result + (Integer) term();
            // 뺄셈(-)을 추가한다.
        }
        return result;
    }

    Object term( ) {
    // <term> -> <factor> { * <factor> | / <factor> }
        Object result = factor();
        while (token == '*'
               ) {
            match('*');
            result = (Integer) result * (Integer) factor();
            // 나눗셈(/)을 추가한다.
        }
        return result;
    }

    Object factor( ) {
    // <factor> -> - <factor> | ! <factor> | <number> | true | false | ( <expr> )
        Object result = null;
        //
        // - <factor>, ! <factor>, true, false 를 추가한다.
        //
        if (token == '(') {
            match('(');
            result = aexp();     // ( <expr> ) 로 바꾼다.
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
