package model;

// Store the information in every run command executation 
public class Outcome {
    private double execTime = 0.0;
    private long fileSize = 0;
    private long mapSize = 0;
    

    private boolean compilerException = false;
    private boolean normalException = false;

    private boolean compilationError = false;

    private boolean pass = false;

    public Outcome() {}

    @Override
    public String toString() {
        return "[exec time = " + execTime + "ms , file size = " + fileSize + "B]";
    }

    public long getFileSize() {
        return fileSize;
    }
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    public long getMapSize() {
        return mapSize;
    }

    public void setMapSize(long mapSize) {
        this.mapSize = mapSize;
    }
    
    public void setExecTime(double execTime){
        this.execTime = execTime;
    }

    public double getExecTime() {
        return execTime;
    }

    public boolean isCompilerException() {
        return compilerException;
    }

    public void setCompilerException(boolean compilerException) {
        this.compilerException = compilerException;
    }

    public boolean isNormalException() {
        return normalException;
    }

    public void setNormalException(boolean normalException) {
        this.normalException = normalException;
    }

    public boolean isCompilationError() {
        return compilationError;
    }

    public void setCompilationError(boolean compilationError) {
        this.compilationError = compilationError;
    }

    public boolean isPass() {
        return pass;
    }

    public void setPass(boolean pass) {
        this.pass = pass;
    }
}
