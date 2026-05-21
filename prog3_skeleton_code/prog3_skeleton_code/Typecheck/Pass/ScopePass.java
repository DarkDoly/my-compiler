package Typecheck.Pass;
import Absyn.*;
import Typecheck.SymbolTable.*;

public class ScopePass<T> extends Pass<T> {

   protected Scope currentscope;
	protected T defaultReturn = null;

    // Hint: Save scope → switch to node.scope → visit children → restore scope.

   public ScopePass(Scope s) {
      this.currentscope = s;
   }

//testing
	@Override
	public T visitFunDecl(FunDecl node) {
		System.out.println("Entering function: " + node.name);
		Scope old = this.currentscope;

		// switch to function scope (already created earlier)
		this.currentscope = node.scope;

		// visit children
		visit(node.type);
		visit(node.params);
		visit(node.body);

		// restore scope
		this.currentscope = old;

		return defaultReturn;
	}

   @Override
	public T visitStructDecl(StructDecl node) {
		//temp
      return null;
	}

	@Override
	public T visitUnionDecl(UnionDecl node) {
		//temp
      return null;
	}

	@Override
	public T visitIfStmt(IfStmt node) {
		//temp
      return null;
	}

   @Override
	public T visitWhileStmt(WhileStmt node) {
		//temp
      return null;
	}

}
