package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 读取玩家输入并将其解析为游戏命令。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 初始化命令词表和标准输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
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
