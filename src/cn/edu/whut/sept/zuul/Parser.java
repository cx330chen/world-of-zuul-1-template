package cn.edu.whut.sept.zuul;

import java.util.Scanner;
import java.util.Set;
/**
 * 读取玩家输入并将其解析为游戏命令。
 */
public class Parser
{
    /** 校验输入和展示帮助共用的命令词表。 */
    private CommandWords commands;
    /** 从控制台或测试脚本中依次读取命令。 */
    private Scanner reader;

    /**
     * 创建命令解析器，从控制台读取用户输入。
     *
     * @param commandNames 游戏支持的命令集合
     */
    public Parser(Set<String> commandNames)
    {
        this(commandNames, new Scanner(System.in));
    }

    /**
     * 创建支持指定输入源的命令解析器。
     * 便于在单元测试中模拟用户输入。
     *
     * @param commandNames 游戏支持的命令集合
     * @param reader 输入读取器
     */
    Parser(Set<String> commandNames, Scanner reader)
    {
        commands = new CommandWords(commandNames);
        this.reader = reader;
    }

    /**
     * 读取一行输入，并识别前两个词作为命令词和参数。
     *
     * @return 解析后的命令。未知命令使用空的命令词表示
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 打印玩家可以输入的命令词。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
