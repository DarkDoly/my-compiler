
package Parse;
import java.util.ArrayList;
import Absyn.*;
import java.util.Optional;

import Parse.antlr_build.*;
import org.antlr.v4.runtime.ParserRuleContext;


public class ASTBuilder extends gParserBaseVisitor<Absyn> {

   @Override
    public Absyn visitProgram(gParser.ProgramContext ctx) {
        DeclList decls = new DeclList(0);
        for (gParser.DeclarationContext dctx : ctx.declaration()) {
            Decl d = (Decl) visit(dctx);
            if (d == null) {
                System.out.println("NULL DECLARATION FOUND");
                continue;
            }
            decls.list.add(d);
        }
        return decls;
    }


   // temp removed
   // @Override
   // public Absyn visit__(gParser.__Context ctx) {
   //    return IfStmt(
   //          0,
   //          visit(ctx.expr()),
   //          visit(ctx.statement()),
   //          new EmptyStmt(0)
   //    );
   // }

   /*
From statement:

visitCompStmt
visitIfStmt
visitIfElseStmt
visitWhileStmt
visitExprStmt
visitReturnStmt
visitBreakStmt


From declaration:

visitVarDecl
visitFunDecl
visitTypedefDecl
visitStructOrUnionDecl

From brackets_list:

visitEmptyArrayBrackets
visitExprArrayBrackets


From expr:

visitParenExp
visitBinOp
visitFunExp
visitArrayExp
visitUnaryExp
visitAssignExp
visitDecLit
visitID
visitStrLit
*/

@Override
public Absyn visitCompStmt(gParser.CompStmtContext ctx) {
    DeclList decls = new DeclList(ctx.start.getLine());
    StmtList stmts = new StmtList(ctx.start.getLine());

    for (gParser.DeclarationContext dctx : ctx.declaration()) {
        Decl d = (Decl) visit(dctx);
        if (d == null) {
            System.out.println("NULL DECLARATION FOUND");
        }
        decls.list.add(d);
    }

    for (gParser.StatementContext sctx : ctx.statement()) {
        Stmt s = (Stmt) visit(sctx);
        if (s == null) {
            System.out.println("NULL STATEMENT FOUND");
        }
        stmts.list.add(s);
    }

    return new CompStmt(ctx.start.getLine(), decls, stmts);
}

@Override
public Absyn visitIfStmt(gParser.IfStmtContext ctx) {
    return new IfStmt(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr()),
        (Stmt) visit(ctx.statement()),
        new EmptyStmt(ctx.start.getLine())
    );
}

@Override
public Absyn visitIfElseStmt(gParser.IfElseStmtContext ctx) {
    return new IfStmt(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr()),
        (Stmt) visit(ctx.statement(0)),
        (Stmt) visit(ctx.statement(1))
    );
}

@Override
public Absyn visitWhileStmt(gParser.WhileStmtContext ctx) {
    return new WhileStmt(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr()),
        (Stmt) visit(ctx.statement())
    );
}

@Override
public Absyn visitExprStmt(gParser.ExprStmtContext ctx) {
    return new ExprStmt(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr())
    );
}

@Override
public Absyn visitReturnStmt(gParser.ReturnStmtContext ctx) {
    return new ReturnStmt(
        ctx.start.getLine(),
        (Exp) visit(ctx.initializer())
    );
}

@Override
public Absyn visitBreakStmt(gParser.BreakStmtContext ctx) {
    return new BreakStmt(ctx.start.getLine());
}

@Override
public Absyn visitVarDecl(gParser.VarDeclContext ctx) {
    return new VarDecl(
        ctx.start.getLine(),
        (Type) visit(ctx.type()),
        ctx.ID().getText(),
        ctx.initialization() == null ? null : (Exp) visit(ctx.initialization())
    );
}

@Override
public Absyn visitFunDecl(gParser.FunDeclContext ctx) {
    //test
    System.out.println("FunDecl children:");
        for (int i = 0; i < ctx.getChildCount(); i++) {
            System.out.println(i + ": " + ctx.getChild(i).getText());
        }

    DeclList params = new DeclList(ctx.start.getLine());

    // Only use this if you actually have parameters
    // and your visit(parameters) returns something useful.
    // For your current test (main with no params), this stays empty.
    if (ctx.parameters() != null) {
        Absyn p = visit(ctx.parameters());
        if (p instanceof DeclList dl) {
            params = dl;
        } else if (p instanceof Decl d) {
            params.list.add(d);
        }
    }

    String name;
    if (ctx.ID() != null) {
        name = ctx.ID().getText();
    } else {
        // fallback for parser-recovery cases
        name = ctx.getChild(2).getText();
    }

    Type retType = (Type) visit(ctx.type());
    Stmt body = (Stmt) visit(ctx.statement());

    return new FunDecl(
        ctx.start.getLine(),
        retType,
        name,
        params,
        body
    );
}

@Override
public Absyn visitTypedefDecl(gParser.TypedefDeclContext ctx) {
    return new Typedef(
        ctx.start.getLine(),
        (Type) visit(ctx.type()),
        ctx.ID().getText()
    );
}

@Override
public Absyn visitStructOrUnionDecl(gParser.StructOrUnionDeclContext ctx) {
    String kind = ctx.getStart().getText(); // "struct" or "union"
    String name = ctx.ID(0).getText();

    DeclList fields = new DeclList(ctx.start.getLine());
    for (gParser.TypeContext tctx : ctx.type()) {
        // field names come from ctx.ID(i)
        // each pair is a type + ID + ';'
    }

    if ("struct".equals(kind)) {
        return new StructDecl(ctx.start.getLine(), name, fields);
    } else {
        return new UnionDecl(ctx.start.getLine(), name, fields);
    }
}

@Override
public Absyn visitEmptyArrayBrackets(gParser.EmptyArrayBracketsContext ctx) {
    return new DeclList(ctx.start.getLine());
}

@Override
public Absyn visitExprArrayBrackets(gParser.ExprArrayBracketsContext ctx) {
    ExpList list = new ExpList(ctx.start.getLine());
    list.list.add((Exp) visit(ctx.expr(0)));
    return list;
}

@Override
public Absyn visitParenExp(gParser.ParenExpContext ctx) {
    return visit(ctx.expr());
}

@Override
public Absyn visitBinOp(gParser.BinOpContext ctx) {
    return new BinOp(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr(0)),
        ctx.op.getText(),
        (Exp) visit(ctx.expr(1))
    );
}

@Override
public Absyn visitFunExp(gParser.FunExpContext ctx) {
    java.util.List<gParser.ExprContext> exprs = ctx.expr();
    Exp name = (Exp) visit(exprs.get(0));

    ExpList args = new ExpList(ctx.start.getLine());
    for (int i = 1; i < exprs.size(); i++) {
        args.list.add((Exp) visit(exprs.get(i)));
    }

    return new FunExp(ctx.start.getLine(), name, args);
}

@Override
public Absyn visitArrayExp(gParser.ArrayExpContext ctx) {
    ExpList idx = new ExpList(ctx.start.getLine());

    // base expression is ctx.expr(0)
    // all following expressions are indices
    for (int i = 1; i < ctx.expr().size(); i++) {
        idx.list.add((Exp) visit(ctx.expr(i)));
    }

    return new ArrayExp(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr(0)),
        idx
    );
}

@Override
public Absyn visitUnaryExp(gParser.UnaryExpContext ctx) {
    return new UnaryExp(
        ctx.start.getLine(),
        ctx.unary_operator().getText(),
        (Exp) visit(ctx.expr())
    );
}

@Override
public Absyn visitAssignExp(gParser.AssignExpContext ctx) {
    return new AssignExp(
        ctx.start.getLine(),
        (Exp) visit(ctx.expr()),
        (Exp) visit(ctx.initializer())
    );
}

@Override
public Absyn visitDecLit(gParser.DecLitContext ctx) {
    return new DecLit(
        ctx.start.getLine(),
        Integer.parseInt(ctx.DECIMAL_LITERAL().getText())
    );
}

@Override
public Absyn visitID(gParser.IDContext ctx) {
    return new ID(ctx.start.getLine(), ctx.getText());
}

@Override
public Absyn visitStrLit(gParser.StrLitContext ctx) {
    return new StrLit(ctx.start.getLine(), ctx.getText());
}

@Override
public Absyn visitInitialization(gParser.InitializationContext ctx) {
    if (ctx == null) return null;
    return ctx.initializer() == null ? null : (Exp) visit(ctx.initializer());
}

@Override
public Absyn visitParameters(gParser.ParametersContext ctx) {
    DeclList params = new DeclList(ctx.start.getLine());

    for (gParser.TypeContext tctx : ctx.type()) {
        // You will need matching IDs here
        // Example:
        // params.list.add(new VarDecl(...));
    }

    return params;
}

@Override
public Absyn visitType(gParser.TypeContext ctx) {
    boolean constant = ctx.CONST() != null;

    int pointerCount = ctx.STAR() == null ? 0 : ctx.STAR().size();
    String raw = ctx.getText();

    String name;
    if (raw.contains("string")) {
        name = "string";
    } else if (raw.contains("void")) {
        name = "void";
    } else {
        name = "int";
    }

    DeclList brackets = new DeclList(ctx.start.getLine());
    if (ctx.brackets_list() != null) {
        brackets = (DeclList) visit(ctx.brackets_list());
    }

    return new Type(ctx.start.getLine(), constant, name, pointerCount, brackets);
}

}

