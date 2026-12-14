package utils;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;

import enums.MessageFormatEnum;
import enums.RuntimePropEnum;

public class Logger {
    private static String space = " ";
    private static String INDENT = "    ";

    // static {
    //     try {
    //         PrintStream fileOut = new PrintStream(new FileOutputStream("test.log", true)); // true means append to file
    //         System.setOut(fileOut);
    //     } catch (FileNotFoundException e) {
    //         e.printStackTrace();
    //     }
    // }

    private static void log(MessageFormatEnum format, String message) {
        System.out.println(format.getAnsi() + format.getMark() + MessageFormatEnum.RESET.getAnsi() + space + message);
    }

    public static void info(String message) {
        log(MessageFormatEnum.INFO, message);
    }

    public static void command(String message) {
        log(MessageFormatEnum.COMMAND, message);
    }

    public static void error(String message) {
        log(MessageFormatEnum.ERROR, message);
    }

    public static void success(String message) {
        log(MessageFormatEnum.SUCCESS, message);
    }

    public static void executionInfo(String message) {
        System.out.println(MessageFormatEnum.EXECUTION_INFO.getAnsi() + INDENT + message + MessageFormatEnum.RESET.getAnsi());
    }

    public static void stageInfo(String message) {
        System.out.println("\n"+MessageFormatEnum.STAGE_INFO.getAnsi() + MessageFormatEnum.STAGE_INFO.getMark() + space + message + space + MessageFormatEnum.STAGE_INFO.getMark() + MessageFormatEnum.RESET.getAnsi());
    }
}
