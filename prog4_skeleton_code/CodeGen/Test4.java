package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Test4 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Var x = new Var("x", Type.INT);
        Var y = new Var("y", Type.INT);
        p.globals.add(x);
        p.globals.add(y);

        Function main = new Function("main", "int");

        main.instr.add(new Assign(x, new Literal(3, Type.INT)));
        main.instr.add(new IfStmt(
                new BinOp("<", x, new Literal(5, Type.INT), Type.INT),
                "LABEL_TRUE",
                "LABEL_FALSE"
        ));

        main.instr.add(new Label("LABEL_TRUE"));
        main.instr.add(new Assign(y, new Literal(1, Type.INT)));
        main.instr.add(new Goto("LABEL_END"));

        main.instr.add(new Label("LABEL_FALSE"));
        main.instr.add(new Assign(y, new Literal(0, Type.INT)));

        main.instr.add(new Label("LABEL_END"));
        main.instr.add(new Printf("%d\\n", List.of(y)));
        main.instr.add(new ReturnStmt(y));

        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test4.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test4.c");
    }
}