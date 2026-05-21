package CodeGen;

import Absyn.CompStmt;
import Absyn.DeclList;
import Absyn.DecLit;
import Absyn.FunDecl;
import Absyn.ReturnStmt;
import Absyn.StmtList;
import Absyn.VarDecl;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestAST2 {
    public static void main(String[] args) throws Exception {
        DeclList params = new DeclList(0);

        DeclList bodyDecls = new DeclList(0);
        bodyDecls.list.add(new VarDecl(0, new Absyn.Type(0, false, "int", 0, new DeclList(0)), "x", new DecLit(0, 5)));

        StmtList bodyStmts = new StmtList(0);
        bodyStmts.list.add(new ReturnStmt(0, new Absyn.ID(0, "x")));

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

        Files.writeString(Path.of("ast_test2.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote ast_test2.c");
    }
}