package CodeGen;

import java.nio.file.Files;
import java.nio.file.Path;

public class Driver {
    public static void emit(Absyn.Absyn asttree) throws Exception {
        ASTPass pass = new ASTPass();
        Program ir = pass.lower((Absyn.DeclList) asttree);

        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(ir.globals, ir.funcs);
        String cCode = emitter.emitProgram();

        Files.writeString(Path.of("output.c"), cCode);
        System.out.println("Wrote output.c");
    }
}