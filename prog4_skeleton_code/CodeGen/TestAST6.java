package CodeGen;

import Absyn.BinOp;
import Absyn.CompStmt;
import Absyn.DeclList;
import Absyn.DecLit;
import Absyn.ExprStmt;
import Absyn.ExpList;
import Absyn.FunDecl;
import Absyn.FunExp;
import Absyn.ID;
import Absyn.ReturnStmt;
import Absyn.StmtList;
import Absyn.VarDecl;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestAST6 {
    public static void main(String[] args) throws Exception {
        DeclList noParams = new DeclList(0);

        DeclList helperDecls = new DeclList(0);
        StmtList helperStmts = new StmtList(0);
        helperStmts.list.add(new ReturnStmt(0, new DecLit(0, 7)));
        CompStmt helperBody = new CompStmt(0, helperDecls, helperStmts);

        FunDecl helperFun = new FunDecl(
                0,
                new Absyn.Type(0, false, "int", 0, new DeclList(0)),
                "helper",
                new DeclList(0),
                helperBody
        );

        DeclList mainDecls = new DeclList(0);
        mainDecls.list.add(
                new VarDecl(
                        0,
                        new Absyn.Type(0, false, "int", 0, new DeclList(0)),
                        "x",
                        new FunExp(0, new ID(0, "helper"), new ExpList(0))
                )
        );

        StmtList mainStmts = new StmtList(0);

        ExpList printfArgs = new ExpList(0);
        printfArgs.list.add(new Absyn.StrLit(0, "%d\\n"));
        printfArgs.list.add(new ID(0, "x"));
        mainStmts.list.add(new ExprStmt(0, new FunExp(0, new ID(0, "printf"), printfArgs)));

        mainStmts.list.add(new ReturnStmt(0, new ID(0, "x")));

        CompStmt mainBody = new CompStmt(0, mainDecls, mainStmts);

        FunDecl mainFun = new FunDecl(
                0,
                new Absyn.Type(0, false, "int", 0, new DeclList(0)),
                "main",
                noParams,
                mainBody
        );

        DeclList root = new DeclList(0);
        root.list.add(helperFun);
        root.list.add(mainFun);

        ASTPass pass = new ASTPass();
        Program ir = pass.lower(root);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(ir.globals, ir.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("ast_test6.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote ast_test6.c");
    }
}