package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /**
     * 命令处理接口，统一不同命令的执行方式。
     */
    @FunctionalInterface
    private interface CommandHandler
    {
        /**
         * 执行指定命令。
         *
         * @param command 待处理的命令
         * @return 需要结束游戏时返回true
         */
        boolean execute(Command command);
    }

    /**
     * 命令注册表，保存命令名称与处理方法的对应关系。
     */
    private final Map<String, CommandHandler> commandHandlers =
            new LinkedHashMap<>();
    /** 单局游戏的背包负重上限，单位为克。 */
    private static final int CAPACITY_GRAMS = 1850;
    /** 读取输入并按本局已注册的命令名进行校验。 */
    private final Parser parser;
    /** 保存本局的位置、移动历史及背包。 */
    private final Player player;

    /**
     * 初始化游戏地图、命令注册表和命令解析器。
     */
    public Game()
    {
        player = new Player("Explorer", createRooms(), CAPACITY_GRAMS);

        // 注册移动命令
        commandHandlers.put("go", command -> {
            goRoom(command);
            return false;
        });

        // 注册退出命令
        commandHandlers.put("quit", this::quit);

        // 注册帮助命令
        commandHandlers.put("help", command -> {
            printHelp();
            return false;
        });

        // 注册观察命令，显示房间信息及物品列表
        commandHandlers.put("look", command -> {
            Room currentRoom = player.getCurrentRoom();
            System.out.println(currentRoom.getLongDescription());
            System.out.println(currentRoom.getItemDescription());
            return false;
        });

        // 注册回退命令
        commandHandlers.put("back", this::goBack);
        commandHandlers.put("take", this::takeItem);
        commandHandlers.put("drop", this::dropItem);
        commandHandlers.put("items", this::showItems);

        // 将注册的命令名称传递给解析器
        parser = new Parser(commandHandlers.keySet());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     * @return 玩家出发的大学主入口
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 初始化大学主入口的物品
        outside.addItem(new Item("map", "Campus map", 50));
        outside.addItem(new Item("key", "Brass key", 20));

        // 初始化计算机实验室的物品
        lab.addItem(new Item("laptop", "Lab computer", 1800));

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        return outside;
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 通过命令注册表执行用户输入的指令。
     *
     * @param command 解析后的游戏命令
     * @return 游戏需要结束时返回true，否则返回false
     */
    private boolean processCommand(Command command)
    {
        // 根据命令名称查找对应处理方法
        CommandHandler handler =
                commandHandlers.get(command.getCommandWord());

        // 未找到对应的命令
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        // 执行命令并返回执行结果
        return handler.execute(command);
    }


    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
        System.out.println("Inventory: take <item>, drop <item>, drop all, items");
    }

    /**
     * 将方向交给玩家对象处理，移动成功后显示新房间的信息。
     *
     * @param command 待执行的移动命令，第二个词指定方向
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        if (!player.move(command.getSecondWord())) {
            System.out.println("There is no door!");
        }
        else {
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 检查回退命令的参数，调用玩家的回退操作并显示结果。
     *
     * @param command 玩家输入的回退命令
     * @return 始终返回 false，游戏继续运行
     */
    private boolean goBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Usage: back");
        } else if (!player.goBack()) {
            System.out.println("No previous room.");
        } else {
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
        return false;
    }

    /**
     * 拾取当前房间的指定物品。
     * @param command 携带物品名称的 take 命令
     * @return false，继续游戏
     */
    private boolean takeItem(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Usage: take <item>");
            return false;
        }
        String name = command.getSecondWord();
        switch (player.take(name)) {
            case TAKEN:
                System.out.println("Taken: " + name);
                break;
            case NOT_FOUND:
                System.out.println("No such item here: " + name);
                break;
            case TOO_HEAVY:
                System.out.println("Too heavy: " + name + ". Use items to check your load.");
                break;
        }
        return false;
    }

    /**
     * 将一件或全部随身物品放入当前房间。
     * @param command 携带物品名称或 all 的 drop 命令
     * @return false，继续游戏
     */
    private boolean dropItem(Command command)
    {
        String name = command.getSecondWord();
        if (!command.hasSecondWord()) {
            System.out.println("Usage: drop <item> or drop all");
        } else if ("all".equals(name)) {
            int count = player.dropAll();
            System.out.println(count == 0 ? "Backpack is empty." : "Dropped all items: " + count);
        } else if (player.drop(name)) {
            System.out.println("Dropped: " + name);
        } else {
            System.out.println("Not in backpack: " + name);
        }
        return false;
    }

    /**
     * 显示房间物品及背包负重。
     * @param command 不带参数的 items 命令
     * @return false，继续游戏
     */
    private boolean showItems(Command command)
    {
        System.out.println(command.hasSecondWord() ? "Usage: items" : player.describeItems());
        return false;
    }

    /**
     * 处理退出命令。只有未携带额外参数的退出命令才会结束游戏。
     *
     * @param command 待处理的退出命令
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}