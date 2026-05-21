package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Test7 {
    public static void main(String[] args) throws Exception {
        Program p = new Program();

        Var arr = new Var("arr", Type.INTARRAY);
        Var x = new Var("x", Type.INT);
        p.globals.add(arr);
        p.globals.add(x);

        Function main = new Function("main", "int");

        main.instr.add(new ArrayAlloc(arr, new Literal(3, Type.INT)));
        main.instr.add(new ArrayStore(arr, new Literal(0, Type.INT), new Literal(11, Type.INT)));
        main.instr.add(new ArrayStore(arr, new Literal(1, Type.INT), new Literal(22, Type.INT)));
        main.instr.add(new Assign(x, new ArrayLoad(arr, new Literal(1, Type.INT), Type.INT)));
        main.instr.add(new Printf("%d\\n", List.of(x)));
        main.instr.add(new ReturnStmt(x));

        p.funcs.add(main);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(p.globals, p.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("test7.c"), cCode);
        System.out.println(cCode);
        System.out.println("Wrote test7.c");
    }
}