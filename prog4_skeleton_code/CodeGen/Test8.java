package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Test8 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Var s = new Var("s", Type.STRING);
        p.globals.add(s);

        Function main = new Function("main", "int");
        main.instr.add(new Assign(s, new Literal("hello", Type.STRING)));
        main.instr.add(new Printf("%s\\n", List.of(s)));
        main.instr.add(new ReturnStmt(new Literal(0, Type.INT)));
        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test8.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test8.c");
    }
}