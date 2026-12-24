package cn.edu.whut.sept.zuul;

/**
 * 保存游戏支持的命令词，并负责校验和显示。
 */
public class CommandWords
{
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建一个命令词表对象。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定的词是否是游戏支持的命令。
     *
     * @param aString 待检查的命令词
     * @return 命令词有效时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 按注册顺序打印全部可用的命令词。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
