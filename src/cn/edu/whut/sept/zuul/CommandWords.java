package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 保存游戏支持的命令词，并负责校验和显示。
 * 使用集合管理命令，避免重复注册。
 */
public class CommandWords
{
    /** 根据注册表生成的命令名集合，同时决定帮助列表的顺序。 */
    private final Set<String> validCommands;

    /**
     * 初始化游戏命令集合。
     *
     * @param commandNames 游戏注册的命令名称
     */
    public CommandWords(Set<String> commandNames)
    {
        validCommands = new LinkedHashSet<>(commandNames);
    }

    /**
     * 判断输入的命令是否合法。
     *
     * @param word 待检查的命令词
     * @return 命令有效时返回true，否则返回false
     */
    public boolean isCommand(String word)
    {
        return validCommands.contains(word);
    }

    /**
     * 按注册顺序输出所有可用命令。
     */
    public void showAll()
    {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }

        System.out.println();
    }
}
