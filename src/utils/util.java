package utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import model.SeedInfo;

public class util {

    // Method to execute the command "afl-showmap"
    public static ArrayList<String> exec(String cmd){
        Logger.info("Attempting run: \"" + cmd + "\"");
        // Store the standard output from the command
        ArrayList<String> out = new ArrayList<>();
        try {
            Process process = Runtime.getRuntime().exec(cmd);
            // Capture the output from the command
            InputStream stdInput = process.getInputStream();
            InputStream stdError = process.getErrorStream();
            
            // 
            new Thread(()-> {
                BufferedReader brInput;
                try {
                    // Read the standard output using "gbk" encoding
                    brInput = new BufferedReader(new InputStreamReader(stdInput, "gbk"));
                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }
                try {
                    String lineInput;
                    // Read each line from the standard output and add to the ArrayList
                    while((lineInput = brInput.readLine()) != null){
                        out.add(lineInput);
                        // System.out.println(lineInput);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        brInput.close();
                        stdInput.close();
                    } catch (IOException e) {
                        System.out.println("[x] Error: brInput");
                        e.printStackTrace();
                    }
                }
            }).start();

            new Thread(()->{
                BufferedReader brError;
                try {
                    brError = new BufferedReader(new InputStreamReader(stdError, "gbk"));
                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }

                try {
                    int lineCount = 0;
                    String lineError;
                    while((lineError = brError.readLine()) != null) { 
                        // System.out.println(lineError);
                        // find the exception message in the output
                        if(lineCount == 0) {
                            if(lineError.toLowerCase().contains("an exception has occurred in the compiler")) {
                                // System.out.println(lineError);
                            }
                        }
                        out.add(lineError);
                        lineCount++;
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        brError.close();
                        stdError.close();
                    } catch (IOException e) {
                        System.out.println("[x] Error: brError");
                        e.printStackTrace();
                    }
                }
            }).start();

            // Wait for the process to complete.  Destroy if alive.
            process.waitFor(20,TimeUnit.SECONDS);
            if(process.isAlive()) {
                process.destroy();
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        return out;
    }

    public static void moveFile(String srcPath, String destPath){
        File srcFile = new File(srcPath);
        File destFile = new File(destPath);
        try {
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e){
            System.out.println("[x] Error: Move file error");
            e.printStackTrace();
        }
    }

    public static void mkdir(String directory) {
        File dir = new File(directory);

        if (!dir.exists()) {
            boolean res = dir.mkdirs();

            if (res) {
                Logger.success("Created directory: \"" + directory + "\"");
            } else {
                Logger.error("Failed to create directory " + directory);
            }
        }
    }

    // Copy the input files to corpus
    public static ArrayList<SeedInfo> prepareInputCorpus(String inputPath, String fuzzInPath){
        ArrayList<SeedInfo> seeds = new ArrayList<>();
        try {
            // Check if the input directory exists, if not, throw an exception
            File inputDirectory = new File(inputPath);
            if (!inputDirectory.exists()){
                throw new IOException("Input directory does not exist: " + inputPath);
            }
            // Check if the fuzz-in directory exists, if not, create it
            util.mkdir(fuzzInPath);

            // Clear the fuzz-in directory
            try (Stream<Path> paths = Files.walk(Paths.get(fuzzInPath))) {
                paths.filter(Files::isRegularFile)
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }
            // Copy .java files from input directory to fuzz-in directory
            try (Stream<Path> paths = Files.walk(Paths.get(inputPath))) {
                paths.filter(path -> path.toString().endsWith(".java"))
                        .forEach(path -> {
                            try {
                                Path targetPath = Paths.get(fuzzInPath, path.getFileName().toString());
                                Files.copy(path, Paths.get(fuzzInPath, path.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
                                seeds.add(new SeedInfo(targetPath.toString()));
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return seeds;
    }

    public static String getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }
}
