package mutation.mutators;

import java.util.List;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.stmt.*;

public class BooleanSubexprReplacementMutator implements Mutator{
        public void mutate(CompilationUnit cu) {
        // Get all the boolean subexpressions
        List<BinaryExpr> booleanExpressions = cu.findAll(BinaryExpr.class, expr -> 
            expr.getOperator() == BinaryExpr.Operator.AND || 
            expr.getOperator() == BinaryExpr.Operator.OR);

        for (BinaryExpr expr : booleanExpressions) {
            // Check if the expression is part of a loop condition
            if (isPartOfLoopCondition(expr)) {
                continue; // if so, skip it
            }

            // Replace the expression with a boolean literal
            BooleanLiteralExpr replacement = new BooleanLiteralExpr(true);
            expr.replace(replacement);
        }
    }

    private boolean isPartOfLoopCondition(BinaryExpr expr) {
        return expr.findAncestor(WhileStmt.class).isPresent() ||
               expr.findAncestor(DoStmt.class).isPresent() ||
               expr.findAncestor(ForStmt.class).isPresent();
    }
}
