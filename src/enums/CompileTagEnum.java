package enums;

public enum CompileTagEnum {

    COMPILER_EXCEPTION("an exception has occurred in the compiler"),
    COMPILATION_ERROR("error"),
    NORMAL_EXCEPTION("exception");

    private final String tagStr;

    CompileTagEnum(String value) {
       this.tagStr = value;
    }

    public String getTag() {
        return this.tagStr;
    }

}
