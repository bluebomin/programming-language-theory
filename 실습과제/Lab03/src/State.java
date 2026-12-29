// State.java
// State of language S: a stack of <identifier, value> pairs
import java.util.*;

class Pair {
    Identifier id;
    Value val;

    Pair (Identifier id, Value v) {
        this.id = id;
        this.val = v;
    }
}

class State extends Stack<Pair> {
    public State( ) { }

    public State(Identifier id, Value val) {
        push(id, val);
    }

    public State push(Identifier id, Value val) {
        super.push(new Pair(id, val));
        return this;
    }

    // index of the topmost entry for id, or -1
    public int lookup (Identifier v) {
        for (int i = size() - 1; i >= 0; i--)
            if (v.equals(get(i).id))
                return i;
        return -1;
    }

    // get the value of a variable in a State
    public Value get (Identifier id) {
        int i = lookup(id);
        if (i == -1)
            return null;
        return get(i).val;
    }

    // set the value of a variable in a State
    public State set(Identifier id, Value val) {
        int i = lookup(id);
        if (i != -1)
            super.set(i, new Pair(id, val));
        return this;
    }
}
