package CodeGen;

import java.util.ArrayList;
import java.util.List;

/**
 * Type system for the IR.
 */
enum Type {
    INT, STRING, INTARRAY;

    @Override
    public String toString() {
        return switch (this) {
            case INT -> "int";
            case STRING -> "char*";
            case INTARRAY -> "int*";
        };
    }
}

/**
 * Base class for all IR nodes.
 * Renamed from GOTO to avoid the Windows GOTO/Goto collision.
 */
abstract class IRNode {
    public <T> T accept(Visitor<T> v) {
        return v.visitIRNode(this);
    }
}

/**
 * Expressions in IR.
 */
abstract class IRExpr extends IRNode {
    public Type type;
}

/**
 * Statements in IR.
 */
abstract class IRStmt extends IRNode {}

/**
 * Builtin operations.
 */
abstract class Builtin extends IRStmt {}

/**
 * Top-level GOTO program.
 */
class Program {
    private int unique_name_counter;
    private int unique_label_counter;

    public ArrayList<Var> globals;
    public ArrayList<Function> funcs;

    public Program() {
        this.unique_name_counter = 0;
        this.unique_label_counter = 0;
        this.globals = new ArrayList<>();
        this.funcs = new ArrayList<>();
    }

    public String getUniqueVarName() {
        return "_x" + (++this.unique_name_counter);
    }

    public String getUniqueLabelName() {
        return "LABEL" + (++this.unique_label_counter);
    }
}

/**
 * Represents a function in IR.
 */
class Function {
    public ArrayList<IRNode> instr;
    public String name;
    public String returntype;

    public Function(String name, String ret) {
        this.name = name;
        this.instr = new ArrayList<>();
        this.returntype = ret;
    }
}

/**
 * Printf statement.
 */
class Printf extends Builtin {
    public final String format;
    public final List<IRExpr> args;

    public Printf(String format, List<IRExpr> args) {
        this.format = format;
        this.args = args;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitPrintf(this);
    }
}

/**
 * Builtins to implement later.
 */
class ReadFromFile extends Builtin {
    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitReadFromFile(this);
    }
}

class WriteToFile extends Builtin {
    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitWriteToFile(this);
    }
}

class Input extends Builtin {
    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitInput(this);
    }
}

/**
 * Variable reference.
 */
class Var extends IRExpr {
    public final String name;

    public Var(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitVar(this);
    }
}

/**
 * Literal constant.
 */
class Literal extends IRExpr {
    public final Object value;

    public Literal(Object value, Type type) {
        this.value = value;
        this.type = type;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitLiteral(this);
    }
}

/**
 * Binary operation.
 */
class BinOp extends IRExpr {
    public final String op;
    public final IRExpr left, right;

    public BinOp(String op, IRExpr left, IRExpr right, Type type) {
        this.op = op;
        this.left = left;
        this.right = right;
        this.type = type;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitBinOp(this);
    }
}

/**
 * Unary operation.
 */
class UnaryOp extends IRExpr {
    public final String op;
    public final IRExpr expr;

    public UnaryOp(String op, IRExpr expr, Type type) {
        this.op = op;
        this.expr = expr;
        this.type = type;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitUnaryOp(this);
    }
}

/**
 * Function call.
 */
class Call extends IRExpr {
    public final String func;

    public Call(String func, Type rettype) {
        this.func = func;
        this.type = rettype;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitCall(this);
    }
}

/**
 * Array load.
 */
class ArrayLoad extends IRExpr {
    public final Var array;
    public final IRExpr index;

    public ArrayLoad(Var array, IRExpr index, Type type) {
        this.array = array;
        this.index = index;
        this.type = type;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitArrayLoad(this);
    }
}

/**
 * Assignment.
 */
class Assign extends IRStmt {
    public final Var target;
    public final IRExpr value;

    public Assign(Var target, IRExpr value) {
        this.target = target;
        this.value = value;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitAssign(this);
    }
}

/**
 * Array store.
 */
class ArrayStore extends IRStmt {
    public final Var array;
    public final IRExpr index;
    public final IRExpr value;

    public ArrayStore(Var array, IRExpr index, IRExpr value) {
        this.array = array;
        this.index = index;
        this.value = value;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitArrayStore(this);
    }
}

/**
 * Array allocation.
 */
class ArrayAlloc extends IRStmt {
    public final Var array;
    public final IRExpr size;

    public ArrayAlloc(Var array, IRExpr size) {
        this.array = array;
        this.size = size;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitArrayAlloc(this);
    }
}

/**
 * If statement.
 */
class IfStmt extends IRStmt {
    public final IRExpr cond;
    public final String trueLabel;
    public final String falseLabel;

    public IfStmt(IRExpr cond, String trueLabel, String falseLabel) {
        this.cond = cond;
        this.trueLabel = trueLabel;
        this.falseLabel = falseLabel;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitIfStmt(this);
    }
}

/**
 * Goto statement.
 */
class Goto extends IRStmt {
    public final String label;

    public Goto(String label) {
        this.label = label;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitGoto(this);
    }
}

/**
 * Label definition.
 */
class Label extends IRStmt {
    public final String name;

    public Label(String name) {
        this.name = name;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitLabel(this);
    }
}

/**
 * Return statement.
 */
class ReturnStmt extends IRStmt {
    public final IRExpr value;

    public ReturnStmt(IRExpr value) {
        this.value = value;
    }

    @Override
    public <T> T accept(Visitor<T> v) {
        return v.visitReturnStmt(this);
    }
}