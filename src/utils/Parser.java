package utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import mutation.mutators.ArithmeticOperatorMutator;

public class Parser {

    // read the java file 
    public static CompilationUnit parseFile(String path){
        CompilationUnit parseResult = null;
        File file = new File(path);
        try {
            parseResult = StaticJavaParser.parse(file);
        } catch (Exception e) {
            Logger.error("Parse file error: " + path);
            e.printStackTrace();
        }
        return parseResult;
    }

    // write back to the java file
    public static void writeBack(String path, CompilationUnit cu){
        String mutatedCode = cu.toString();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(mutatedCode);
        } catch (IOException e) {
            Logger.error("Write back error: " + path);
            e.printStackTrace();
        }
    }
}
