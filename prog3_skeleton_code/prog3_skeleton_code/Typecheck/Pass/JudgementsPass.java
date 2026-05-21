package Typecheck.Pass;

//imports may cause errors
import Absyn.*;
import Absyn.Type;
import Typecheck.SymbolTable.*;
import Typecheck.TypeCheckException;
import Typecheck.Types.*;

// This pass implements the type rules.
// Some of the logic has been implemented for you in the Types.
// Check out the "canAccept" functions.

// Changed ScopePass<Void>, to ScopePass<Typecheck.Types.Type>
// This prevents collision with Absyn.Type

//seeing duplicates, add a print statement to see what is duplicating.
public class JudgementsPass extends ScopePass<Typecheck.Types.Type> {

   

   public JudgementsPass(Scope s) {
      super(s);
      System.out.println("=== Starting JudgementsPass ===");
   }

   @Override
   public Typecheck.Types.Type visitDecLit(DecLit node) {
      System.out.println("Visiting DecLit: " + node);
      return new INT();
   }

   @Override
   public Typecheck.Types.Type visitStrLit(StrLit node) {
      System.out.println("Visiting StrLit: " + node);
      return new STRING();
   }

   @Override
   public Typecheck.Types.Type visitID(ID node) {
      System.out.println("Visiting ID: " + node.value);

      if (!currentscope.hasVar(node.value)) {
         throw new TypeCheckException("Undefined variable: " + node.value);
      }

      VarSymbol var = currentscope.getVar(node.value);

      return var.type;
   }

   @Override
   public Typecheck.Types.Type visitVarDecl(VarDecl node) {
      System.out.println("Visiting VarDecl: " + node.name);

      Typecheck.Types.Type declaredType = node.type.accept(this);
      Typecheck.Types.Type initType = node.init.accept(this);

      System.out.println("Declared: " + declaredType + ", Init: " + initType);

      if (!declaredType.canAccept(initType)) {
         throw new TypeCheckException(
               "Cannot assign " + initType + " to " + declaredType
         );
      }

      return declaredType;
   }

//Type by itself should be Absyn.Type
   @Override
   public Typecheck.Types.Type visitType(Type node) {
      System.out.println("Visiting Type: " + node.name);

      switch (node.name) {
         case "int":
               return new Typecheck.Types.INT();

         case "string":
               return new Typecheck.Types.STRING();

         case "void":
               return new Typecheck.Types.VOID();

         default:
               throw new TypeCheckException("Unknown type: " + node.name);
      }
   }
}
