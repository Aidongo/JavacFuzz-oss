package enums;

public enum MessageFormatEnum {
    ERROR("red","\033[1;31m","[ERROR]"),
    INFO("purple","\033[1;35m","[INFO]"),
    COMMAND("blue","\033[1;34m","[CMD]"),
    SUCCESS("yellow","\033[1;33m","[SUCCESS]"),
    EXECUTION_INFO("light gray","\033[1;30m",""),
    STAGE_INFO("yellow","\033[1;33m","================================"),
    RESET("nc","\033[0m",""); // no color

    private final String color;
    private final String ansi;
    private final String mark;

    MessageFormatEnum(String color, String ansi, String mark){
        this.color = color;
        this.ansi = ansi;
        this.mark = mark;
    }

    public String getColor() {
        return color;
    }

    public String getAnsi() {
        return ansi;
    }

    public String getMark() {
        return mark;
    }
}
