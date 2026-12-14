package mutation.mutators;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class ArithmeticOperatorMutator implements Mutator{
    
    public ArithmeticOperatorMutator() {

    }

    @Override
    public void mutate(CompilationUnit cu) {
        new mutator().visit(cu, null);
    }
    
    class mutator extends VoidVisitorAdapter<Void> {
        @Override
        // change the operator of binary expression
        public void visit(BinaryExpr n, Void arg) {
            super.visit(n, arg);
            switch (n.getOperator()) {
                case PLUS:
                    n.setOperator(BinaryExpr.Operator.MINUS);
                    break;
                case MINUS:
                    n.setOperator(BinaryExpr.Operator.PLUS);
                    break;
                case MULTIPLY:
                    n.setOperator(BinaryExpr.Operator.DIVIDE);
                    break;
                case DIVIDE:
                    n.setOperator(BinaryExpr.Operator.MULTIPLY);
                    break;
                default:
                    break;
            }
        }
    }
}
