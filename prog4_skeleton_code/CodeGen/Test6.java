package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Test6 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Var x = new Var("x", Type.INT);
        p.globals.add(x);

        Function helper = new Function("helper", "int");
        helper.instr.add(new ReturnStmt(new Literal(7, Type.INT)));
        p.funcs.add(helper);

        Function main = new Function("main", "int");
        main.instr.add(new Assign(x, new Call("helper", Type.INT)));
        main.instr.add(new Printf("%d\\n", List.of(x)));
        main.instr.add(new ReturnStmt(x));
        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test6.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test6.c");
    }
}