package Typecheck;

import Parse.ASTBuilder;
import Parse.antlr_build.gLexer;
import Parse.antlr_build.gParser;
import CodeGen.Driver;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

public class Main {
    public static void main(String[] args) throws Exception {
        CharStream input = CharStreams.fromFileName(args[0]);

        gLexer lexer = new gLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        gParser parser = new gParser(tokens);
        //right after parser is created
        parser.removeErrorListeners();
        parser.setErrorHandler(new BailErrorStrategy());
        //test
        ParseTree tree = parser.program();
        System.out.println(tree.toStringTree(parser));
        

        ASTBuilder astBuilder = new ASTBuilder();
        Absyn.Absyn asttree = astBuilder.visit(tree);

        Driver.emit(asttree);
    }
}