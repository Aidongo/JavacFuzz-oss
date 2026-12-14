package mutation.mutators;

import java.util.List;
import java.util.Random;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.WhileStmt;

public class StmtDeletionMutator implements Mutator{

    public void mutate(CompilationUnit cu) {
        // Get all the loop statements
        List<Node> loopStmts = cu.findAll(Node.class, n -> 
            n instanceof WhileStmt || n instanceof ForStmt || n instanceof ForEachStmt);

        // if loop statement exists
        if (!loopStmts.isEmpty()) {
            for (Node loopStmt : loopStmts) {
                if (loopStmt instanceof WhileStmt) {
                    WhileStmt whileStmt = (WhileStmt) loopStmt;
                    if (whileStmt.getBody().isBlockStmt()) {
                        BlockStmt block = whileStmt.getBody().asBlockStmt();
                        if (!block.getStatements().isEmpty()) {
                            block.getStatement(0).remove();
                            return;
                        }
                    }
                } else if (loopStmt instanceof ForStmt) {
                    ForStmt forStmt = (ForStmt) loopStmt;
                    if (forStmt.getBody().isBlockStmt()) {
                        BlockStmt block = forStmt.getBody().asBlockStmt();
                        if (!block.getStatements().isEmpty()) {
                            block.getStatement(0).remove();
                            return;
                        }
                    }
                } else if (loopStmt instanceof ForEachStmt) {
                    ForEachStmt forEachStmt = (ForEachStmt) loopStmt;
                    if (forEachStmt.getBody().isBlockStmt()) {
                        BlockStmt block = forEachStmt.getBody().asBlockStmt();
                        if (!block.getStatements().isEmpty()) {
                            block.getStatement(0).remove();
                            return;
                        }
                    }
                }
            }
        }

        // If no loop body exists or there is no statement inside the loop body, a random statement is deleted.
        List<Statement> statements = cu.findAll(Statement.class);
        if (!statements.isEmpty()) {
            Random random = new Random();
            Statement randomStatement = statements.get(random.nextInt(statements.size()));
            randomStatement.remove();
        }
    }
}
