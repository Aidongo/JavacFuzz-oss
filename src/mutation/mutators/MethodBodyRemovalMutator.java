package mutation.mutators;

import java.util.Optional;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.BlockStmt;

public class MethodBodyRemovalMutator implements Mutator{
    
    @Override
    public void mutate(CompilationUnit cu) {
        // Find the first method that is not the main method
        Optional<MethodDeclaration> methodOpt = cu.findFirst(MethodDeclaration.class, method -> 
            !isMainMethod(method));

        if (methodOpt.isPresent()) {
            MethodDeclaration method = methodOpt.get();
            // Set the body of the method to an empty block
            method.setBody(new BlockStmt());
        }
    }

    private boolean isMainMethod(MethodDeclaration method) {
        return method.getNameAsString().equals("main") &&
               method.getType().asString().equals("void") &&
               method.isStatic() &&
               method.isPublic() &&
               method.getParameters().size() == 1 &&
               method.getParameters().get(0).getType().asString().equals("String[]");
    }


}
