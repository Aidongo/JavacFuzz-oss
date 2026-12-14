package mutation.mutators;

import java.util.List;
import java.util.Random;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.TryStmt;

public class ControlFlowMutator implements Mutator{
    @Override
    public void mutate(CompilationUnit cu) {
        // Find all statements
        List<Statement> statements = cu.findAll(Statement.class);

        if (!statements.isEmpty()) {
            Random random = new Random();
            // Randomly select a statement
            Statement statement = statements.get(random.nextInt(statements.size()));
            // Create a new try-catch-finally block
            TryStmt tryStmt = new TryStmt();
            tryStmt.setTryBlock(new BlockStmt().addStatement(statement.clone()));
            tryStmt.setFinallyBlock(new BlockStmt());
            // Replace the selected statement with the try-catch-finally block
            Node parent = statement.getParentNode().orElse(null);
            if (parent != null) {
                parent.replace(statement, tryStmt);
            }
        }
    }
}
