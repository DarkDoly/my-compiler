package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;

public class Test1 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Function main = new Function("main", "int");
        main.instr.add(new ReturnStmt(new Literal(5, Type.INT)));
        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test1.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test1.c");
    }
}