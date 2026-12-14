package mutation.mutators;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.CastExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.type.PrimitiveType;
import com.github.javaparser.ast.type.Type;

public class TypeMutator implements Mutator{

    private static final Type[] PRIMITIVE_TYPES = {
        PrimitiveType.intType(), PrimitiveType.longType(), PrimitiveType.doubleType(),
        PrimitiveType.floatType(), PrimitiveType.byteType(), PrimitiveType.shortType(),
        PrimitiveType.charType(), PrimitiveType.booleanType()
    };
    @Override
    public void mutate(CompilationUnit cu) {
        // Find all variable declaration statements
        List<NameExpr> nameExprs = cu.findAll(NameExpr.class);

        if (!nameExprs.isEmpty()) {
            Random random = new Random();
            // Randomly select a variable name expression
            NameExpr nameExpr = nameExprs.get(random.nextInt(nameExprs.size()));
            // Randomly select a new type
            Type newType = getRandomType();
            // Create a new cast expression
            CastExpr castExpr = new CastExpr(newType, nameExpr.clone());
            // Replace the variable name expression with the cast expression
            nameExpr.replace(castExpr);
        }
    }
    
    private Type getRandomType() {
        Random random = new Random();
        return PRIMITIVE_TYPES[random.nextInt(PRIMITIVE_TYPES.length)];
    }
}
