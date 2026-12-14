package mutation.mutators;

import com.github.javaparser.ast.CompilationUnit;

public interface Mutator {
    void mutate(CompilationUnit cu);
}
