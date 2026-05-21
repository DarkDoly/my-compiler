package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Test2 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Var x = new Var("x", Type.INT);
        p.globals.add(x);

        Function main = new Function("main", "int");
        main.instr.add(new Assign(x, new Literal(5, Type.INT)));
        main.instr.add(new Printf("%d\\n", List.of(x)));
        main.instr.add(new ReturnStmt(x));
        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test2.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test2.c");
    }
}