package CodeGen;

import Absyn.ArrayExp;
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

public class TestAST7 {
    public static void main(String[] args) throws Exception {
        DeclList params = new DeclList(0);

        DeclList bodyDecls = new DeclList(0);

        bodyDecls.list.add(
                new VarDecl(
                        0,
                        new Absyn.Type(0, false, "int", 1, new DeclList(0)),
                        "arr",
                        null
                )
        );

        bodyDecls.list.add(
                new VarDecl(
                        0,
                        new Absyn.Type(0, false, "int", 0, new DeclList(0)),
                        "x",
                        null
                )
        );

        StmtList bodyStmts = new StmtList(0);

        ExpList allocArgs = new ExpList(0);
        allocArgs.list.add(new DecLit(0, 3));
        bodyStmts.list.add(new ExprStmt(0, new FunExp(0, new ID(0, "alloc"), allocArgs)));

        bodyStmts.list.add(
                new ExprStmt(
                        0,
                        new Absyn.AssignExp(
                                0,
                                new ArrayExp(0, new ID(0, "arr"), makeIndexList(0)),
                                new DecLit(0, 11)
                        )
                )
        );

        bodyStmts.list.add(
                new ExprStmt(
                        0,
                        new Absyn.AssignExp(
                                0,
                                new ArrayExp(0, new ID(0, "arr"), oneIndexList(1)),
                                new DecLit(0, 22)
                        )
                )
        );

        bodyStmts.list.add(
                new ExprStmt(
                        0,
                        new Absyn.AssignExp(
                                0,
                                new ID(0, "x"),
                                new ArrayExp(0, new ID(0, "arr"), oneIndexList(1))
                        )
                )
        );

        ExpList printfArgs = new ExpList(0);
        printfArgs.list.add(new Absyn.StrLit(0, "%d\\n"));
        printfArgs.list.add(new ID(0, "x"));
        bodyStmts.list.add(new ExprStmt(0, new FunExp(0, new ID(0, "printf"), printfArgs)));

        bodyStmts.list.add(new ReturnStmt(0, new ID(0, "x")));

        CompStmt body = new CompStmt(0, bodyDecls, bodyStmts);

        FunDecl mainFun = new FunDecl(
                0,
                new Absyn.Type(0, false, "int", 0, new DeclList(0)),
                "main",
                params,
                body
        );

        DeclList root = new DeclList(0);
        root.list.add(mainFun);

        ASTPass pass = new ASTPass();
        Program ir = pass.lower(root);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(ir.globals, ir.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("ast_test7.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote ast_test7.c");
    }

    private static ExpList makeIndexList(int idx) {
        ExpList list = new ExpList(0);
        list.list.add(new DecLit(0, idx));
        return list;
    }

    private static ExpList oneIndexList(int idx) {
        return makeIndexList(idx);
    }
}