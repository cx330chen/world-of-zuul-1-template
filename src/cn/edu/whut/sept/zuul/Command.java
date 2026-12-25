package cn.edu.whut.sept.zuul;

/**
 * 记录解析后的命令词以及可选的第二个词。
 */
public class Command
{
    /** 解析器识别到的命令名，未知命令用 null 表示。 */
    private String commandWord;
    /** 方向或物品名等可选参数。 */
    private String secondWord;

    /**
     * 使用命令词和第二个词创建命令对象。
     *
     * @param firstWord 命令词，未知命令使用 {@code null} 表示
     * @param secondWord 第二个词，缺少时为 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取解析得到的命令词。
     *
     * @return 命令词，未知命令时为 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个词。
     *
     * @return 第二个词，缺少时为 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断输入是否未被识别为有效命令。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个词。
     *
     * @return 存在第二个词时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
