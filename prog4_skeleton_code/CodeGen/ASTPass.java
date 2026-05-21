package CodeGen;

import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lower Absyn AST -> CodeGen IR.
 *
 * Important:
 * - All AST classes are written as Absyn.X
 * - All IR classes are written as CodeGen.X
 *
 * This avoids collisions because your AST and IR have many classes
 * with the same names.
 */
public class ASTPass {

    private final CodeGen.Program irProgram = new CodeGen.Program();
    private final Deque<Map<String, CodeGen.Var>> scopes = new ArrayDeque<>();
    private CodeGen.Function currentFunction = null;

    // ------------------------------------------------------------
    // Entry point
    // ------------------------------------------------------------

    public CodeGen.Program lower(Absyn.DeclList root) {
        pushScope();
        visitDeclList(root);
        popScope();
        return irProgram;
    }

    // ------------------------------------------------------------
    // Scope helpers
    // ------------------------------------------------------------

    private void pushScope() {
        scopes.push(new HashMap<>());
    }

    private void popScope() {
        scopes.pop();
    }

    // ------------------------------------------------------------
    // Other helpers
    // ------------------------------------------------------------

    private CodeGen.Var findSingleArrayVar() {
        CodeGen.Var found = null;

        for (Map<String, CodeGen.Var> scope : scopes) {
            for (CodeGen.Var v : scope.values()) {
                if (v.type == CodeGen.Type.INTARRAY) {
                    if (found != null) {
                        throw new RuntimeException(
                            "alloc(size) is ambiguous because more than one array variable exists"
                        );
                    }
                    found = v;
                }
            }
        }

        if (found == null) {
            throw new RuntimeException("alloc(size) could not find an array variable to allocate");
        }

        return found;
    }

    private void emit(CodeGen.IRNode node) {
        if (currentFunction == null) {
            throw new RuntimeException("No current function selected");
        }
        currentFunction.instr.add(node);
    }

    private void declareVar(String sourceName, CodeGen.Type irType) {
        String uniqueName = irProgram.getUniqueVarName();
        CodeGen.Var v = new CodeGen.Var(uniqueName, irType);
        scopes.peek().put(sourceName, v);
        irProgram.globals.add(v);
    }

    private CodeGen.Var resolveVar(String sourceName) {
        for (Map<String, CodeGen.Var> scope : scopes) {
            CodeGen.Var v = scope.get(sourceName);
            if (v != null) return v;
        }
        throw new RuntimeException("Undefined variable: " + sourceName);
    }

    // ------------------------------------------------------------
    // Top-level declaration visitors
    // ------------------------------------------------------------

    private void visitDeclList(Absyn.DeclList dl) {
        if (dl == null) return;

        for (Absyn.Decl d : dl.list) {
            visitDecl(d);
        }
    }

    private void visitDecl(Absyn.Decl d) {
        if (d instanceof Absyn.FunDecl f) {
            visitFunDecl(f);
        } else if (d instanceof Absyn.VarDecl v) {
            visitVarDecl(v);
        } else if (d instanceof Absyn.Type) {
            // type declaration / alias — ignore for now
        } else if (d instanceof Absyn.StructDecl || d instanceof Absyn.UnionDecl || d instanceof Absyn.Typedef) {
            // not needed for this first lowering pass
        } else {
            throw new RuntimeException("Unhandled Decl: " + d.getClass().getSimpleName());
        }
    }

    private void visitFunDecl(Absyn.FunDecl f) {
        String funName = f.name;
        String retType = lowerReturnType(f.type);

        currentFunction = new CodeGen.Function(funName, retType);
        irProgram.funcs.add(currentFunction);

        pushScope();

        // Parameters are declared into the global-variable model used by the IR.
        if (f.params != null) {
            for (Absyn.Decl d : f.params.list) {
                if (d instanceof Absyn.VarDecl p) {
                    declareVar(p.name, lowerIRType(p.type));
                } else {
                    throw new RuntimeException("Function parameter is not a VarDecl");
                }
            }
        }

        visitStmt(f.body);

        popScope();
        currentFunction = null;
    }

    private void visitVarDecl(Absyn.VarDecl v) {
        CodeGen.Type irType = lowerIRType(v.type);
        declareVar(v.name, irType);

        if (v.init != null) {
            emit(new CodeGen.Assign(resolveVar(v.name), lowerExpr(v.init)));
        }
    }

    // ------------------------------------------------------------
    // Statement visitors
    // ------------------------------------------------------------

    private void visitStmtList(Absyn.StmtList sl) {
        if (sl == null) return;

        for (Absyn.Stmt s : sl.list) {
            visitStmt(s);
        }
    }

    private void visitStmt(Absyn.Stmt s) {
        if (s instanceof Absyn.CompStmt c) {
            visitCompStmt(c);
        } else if (s instanceof Absyn.IfStmt i) {
            visitIfStmt(i);
        } else if (s instanceof Absyn.WhileStmt w) {
            visitWhileStmt(w);
        } else if (s instanceof Absyn.ReturnStmt r) {
            visitReturnStmt(r);
        } else if (s instanceof Absyn.ExprStmt e) {
            visitExprStmt(e);
        } else if (s instanceof Absyn.EmptyStmt) {
            // no-op
        } else if (s instanceof Absyn.BreakStmt) {
            throw new RuntimeException("BreakStmt not implemented yet");
        } else {
            throw new RuntimeException("Unhandled Stmt: " + s.getClass().getSimpleName());
        }
    }

    private void visitCompStmt(Absyn.CompStmt c) {
        pushScope();

        visitDeclList(c.decl_list);
        visitStmtList(c.stmt_list);

        popScope();
    }

    private void visitIfStmt(Absyn.IfStmt i) {
        String trueLabel = irProgram.getUniqueLabelName();
        String falseLabel = irProgram.getUniqueLabelName();
        String endLabel = irProgram.getUniqueLabelName();

        emit(new CodeGen.IfStmt(lowerExpr(i.expression), trueLabel, falseLabel));

        emit(new CodeGen.Label(trueLabel));
        visitStmt(i.if_statement);
        emit(new CodeGen.Goto(endLabel));

        emit(new CodeGen.Label(falseLabel));
        if (i.else_statement != null) {
            visitStmt(i.else_statement);
        }

        emit(new CodeGen.Label(endLabel));
    }

    private void visitWhileStmt(Absyn.WhileStmt w) {
        String startLabel = irProgram.getUniqueLabelName();
        String bodyLabel = irProgram.getUniqueLabelName();
        String endLabel = irProgram.getUniqueLabelName();

        emit(new CodeGen.Label(startLabel));
        emit(new CodeGen.IfStmt(lowerExpr(w.expression), bodyLabel, endLabel));

        emit(new CodeGen.Label(bodyLabel));
        visitStmt(w.statement);
        emit(new CodeGen.Goto(startLabel));

        emit(new CodeGen.Label(endLabel));
    }

    private void visitReturnStmt(Absyn.ReturnStmt r) {
        emit(new CodeGen.ReturnStmt(lowerExpr(r.expression)));
    }

    private void visitExprStmt(Absyn.ExprStmt e) {
        if (e.expression instanceof Absyn.AssignExp a) {
            lowerAssignExp(a);
            return;
        }

        lowerExpr(e.expression);
    }

    // ------------------------------------------------------------
    // Expression lowering
    // ------------------------------------------------------------

    private CodeGen.IRExpr lowerExpr(Absyn.Exp e) {
        if (e == null) return null;

        if (e instanceof Absyn.DecLit d) {
            return new CodeGen.Literal(d.value, CodeGen.Type.INT);
        }

        if (e instanceof Absyn.StrLit s) {
            return new CodeGen.Literal(s.value, CodeGen.Type.STRING);
        }

        if (e instanceof Absyn.ID id) {
            return resolveVar(id.value);
        }

        if (e instanceof Absyn.BinOp b) {
            CodeGen.IRExpr left = lowerExpr(b.left);
            CodeGen.IRExpr right = lowerExpr(b.right);
            return new CodeGen.BinOp(b.oper, left, right, CodeGen.Type.INT);
        }

        if (e instanceof Absyn.UnaryExp u) {
            return new CodeGen.UnaryOp(((Absyn.UnaryExp)e).prefix, lowerExpr(((Absyn.UnaryExp)e).exp), CodeGen.Type.INT);
        }

        if (e instanceof Absyn.FunExp f) {
            return lowerFunExp(f);
        }

        if (e instanceof Absyn.ArrayExp a) {
            return lowerArrayLoad(a);
        }

        if (e instanceof Absyn.AssignExp a) {
            // Lower as a side effect and return the RHS value.
            lowerAssignExp(a);
            return lowerExpr(a.right);
        }

        throw new RuntimeException("Unhandled Exp: " + e.getClass().getSimpleName());
    }

    private CodeGen.IRExpr lowerFunExp(Absyn.FunExp f) {
        String name = extractCallName(f.name);

        if ("alloc".equals(name)) {
            lowerArrayAllocBuiltin(f);
            return new CodeGen.Literal(0, CodeGen.Type.INT);
        }

        if ("printf".equals(name)) {
            emit(lowerPrintf(f));
            return new CodeGen.Literal(0, CodeGen.Type.INT);
        }

        return new CodeGen.Call(name, CodeGen.Type.INT);
    }

    private void lowerArrayAllocBuiltin(Absyn.FunExp f) {
        if (f.params == null || f.params.list.isEmpty()) {
            throw new RuntimeException("alloc expects at least one argument");
        }

        CodeGen.Var target;
        CodeGen.IRExpr sizeExpr;

        if (f.params.list.size() == 1) {
            // alloc(size)
            // Infer the single array variable in scope.
            target = findSingleArrayVar();
            sizeExpr = lowerExpr(f.params.list.get(0));
        } else {
            // alloc(arr, size)
            target = resolveArrayName(f.params.list.get(0));
            sizeExpr = lowerExpr(f.params.list.get(1));
        }

        emit(new CodeGen.ArrayAlloc(target, sizeExpr));
    }

    private CodeGen.Printf lowerPrintf(Absyn.FunExp f) {
        if (f.params == null || f.params.list.isEmpty()) {
            return new CodeGen.Printf("", List.of());
        }

        Absyn.Exp first = f.params.list.get(0);
        if (!(first instanceof Absyn.StrLit fmtLit)) {
            throw new RuntimeException("printf expects its first argument to be a string literal");
        }

        String format = fmtLit.value;
        List<CodeGen.IRExpr> args = new ArrayList<>();

        for (int i = 1; i < f.params.list.size(); i++) {
            args.add(lowerExpr(f.params.list.get(i)));
        }

        return new CodeGen.Printf(format, args);
    }

    private CodeGen.IRExpr lowerArrayLoad(Absyn.ArrayExp a) {
        CodeGen.Var arr = resolveArrayName(a.name);
        CodeGen.IRExpr idx = firstArrayIndex(a.index_list);
        return new CodeGen.ArrayLoad(arr, idx, CodeGen.Type.INT);
    }

    private void lowerAssignExp(Absyn.AssignExp a) {
        if (a.left instanceof Absyn.ID id) {
            emit(new CodeGen.Assign(resolveVar(id.value), lowerExpr(a.right)));
            return;
        }

        if (a.left instanceof Absyn.ArrayExp arrExp) {
            CodeGen.Var arr = resolveArrayName(arrExp.name);
            CodeGen.IRExpr idx = firstArrayIndex(arrExp.index_list);
            emit(new CodeGen.ArrayStore(arr, idx, lowerExpr(a.right)));
            return;
        }

        throw new RuntimeException("Assignment target not supported: " + a.left.getClass().getSimpleName());
    }

    private CodeGen.Var resolveArrayName(Absyn.Exp e) {
        if (e instanceof Absyn.ID id) {
            return resolveVar(id.value);
        }
        throw new RuntimeException("Array name must be an identifier");
    }

    private CodeGen.IRExpr firstArrayIndex(Absyn.ExpList list) {
        if (list == null || list.list.isEmpty()) {
            throw new RuntimeException("Array access is missing an index");
        }
        return lowerExpr(list.list.get(0));
    }

    private String extractCallName(Absyn.Exp e) {
        if (e instanceof Absyn.ID id) {
            return id.value;
        }
        throw new RuntimeException("Function call name must be an identifier");
    }

    // ------------------------------------------------------------
    // Type lowering
    // ------------------------------------------------------------

    private CodeGen.Type lowerIRType(Absyn.Type t) {
        String base = t.name;
        int pointers = t.pointerCount;

        if ("string".equals(base)) {
            return CodeGen.Type.STRING;
        }

        if ("int".equals(base)) {
            if (pointers > 0 || (t.brackets != null && !t.brackets.list.isEmpty())) {
                return CodeGen.Type.INTARRAY;
            }
            return CodeGen.Type.INT;
        }

        return CodeGen.Type.INT;
    }

    private String lowerReturnType(Absyn.Type t) {
        if (t == null) return "void";

        String base = t.name;
        if ("void".equals(base)) {
            return "void";
        }

        return lowerIRType(t).toString();
    }
}