package mutation;

import java.io.File;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import mutation.mutators.BooleanSubexprReplacementMutator;
import mutation.mutators.ControlFlowMutator;
import mutation.mutators.MethodBodyRemovalMutator;
import mutation.mutators.StmtDeletionMutator;
import mutation.mutators.TypeMutator;

public class MutationTest {
    public static void main(String args[]) {
        String code = "public class Test {\n" +
                      "    public static void main(String[] args) {\n" +
                      "        int number = 0;\n" +
                      "        double a = number;\n" +
                      "        System.out.println(number);\n" +
                      "    }\n" +
                      "}";
        CompilationUnit parseResult = StaticJavaParser.parse(code);
        new ControlFlowMutator().mutate(parseResult);
        System.out.println(parseResult.toString());
    }
}
