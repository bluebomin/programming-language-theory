// TypeEnv.java
// Type environment for S: a stack of <identifier, type> entries
import java.util.*;

class Entry {
    Identifier id;
    Type type;

    Entry (Identifier id, Type t) {
        this.id = id;
        this.type = t;
    }
}

class TypeEnv extends Stack<Entry> {
    public TypeEnv() { }

    public TypeEnv(Identifier id, Type t) {
        push(id, t);
    }

    public TypeEnv push(Identifier id, Type t) {
        super.push(new Entry(id, t));
        return this;
    }

    public boolean contains (Identifier v) {
        for (int i = size() - 1; i >= 0; i--)
            if (v.equals(get(i).id))
                return true;
        return false;
    }

    // get the type of an identifier, searching from the top
    public Type get (Identifier v) {
        for (int i = size() - 1; i >= 0; i--)
            if (v.equals(get(i).id))
                return get(i).type;
        return null;
    }
}
