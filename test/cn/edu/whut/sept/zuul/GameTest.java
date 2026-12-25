package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 游戏功能回归测试类。
 * 验证命令分派、房间移动及游戏退出功能。
 */
class GameTest
{
    /**
     * 测试用例4：验证帮助命令。
     */
    @Test
    void helpListsRegisteredCommands()
    {
        String text = play("help\nquit\n");

        // 统一处理空格和换行符
        String normalized = text.replaceAll("\\s+", " ");

        // 验证帮助信息包含已注册的命令
        assertTrue(normalized.contains(
                "Your command words are: go quit help look back take drop items"), text);
    }

    /**
     * 测试用例5：验证错误移动和正常移动。
     */
    @Test
    void invalidMovesLeavePlayerAtEntrance()
    {
        String text = play("go\ngo north\ngo south\nquit\n");

        // 验证缺少方向参数
        assertTrue(text.contains("Go where?"), text);

        // 验证不存在的出口
        assertTrue(text.contains("There is no door!"), text);

        // 验证仍然可以正常进入实验室
        assertTrue(text.contains("in a computing lab"), text);
    }

    /**
     * 测试用例6：验证未知命令和退出命令。
     */
    @Test
    void unknownCommandAndQuitWithArgumentKeepGameRunning()
    {
        String text = play("fly\nquit extra\ngo south\nquit\n");

        // 验证未知命令提示
        assertTrue(text.contains(
                "I don't know what you mean..."), text);

        // 验证带参数的退出命令
        assertTrue(text.contains("Quit what?"), text);

        // 验证游戏能够继续运行
        assertTrue(text.contains("in a computing lab"), text);

        // 验证游戏能够正常退出
        assertTrue(text.contains("Good bye."), text);
    }

    /**
     * 测试用例7：验证房间可以显示多个物品。
     */
    @Test
    void lookListsAllItems()
    {
        String text = play("look\nquit\n");

        // 验证地图信息
        assertTrue(text.contains(
                "map - Campus map (50 g)"), text);

        // 验证钥匙信息
        assertTrue(text.contains(
                "key - Brass key (20 g)"), text);
    }

    /**
     * 测试用例8：验证空房间的物品提示。
     */
    @Test
    void lookShowsEmptyRoom()
    {
        String text = play("go east\nlook\nquit\n");

        assertTrue(text.contains("Items: none"), text);
    }

    /**
     * 测试用例9：验证观察命令不会改变玩家位置。
     */
    @Test
    void lookKeepsPlayerInLab()
    {
        String text = play(
                "go south\nlook\ngo east\nquit\n");

        // 验证实验室物品
        assertTrue(text.contains(
                "laptop - Lab computer (1800 g)"), text);

        // 验证观察后仍可以从实验室进入办公室
        assertTrue(text.contains(
                "in the computing admin office"), text);
    }

    /** 测试用例10：按相反顺序返回实验室和主入口，随后历史记录耗尽。 */
    @Test
    void backRetracesTwoMoves()
    {
        String text = play("go south\ngo east\nback\nlook\nback\nlook\nback\nquit\n");
        int lab = text.indexOf("laptop - Lab computer");
        int entrance = text.indexOf("map - Campus map");
        int empty = text.indexOf("No previous room.");
        assertTrue(lab >= 0 && entrance > lab && empty > entrance, text);
    }

    /** 测试用例11：在起点回退时给出提示并保留当前位置。 */
    @Test
    void backAtStartKeepsPlayerAtEntrance()
    {
        String text = play("back\nlook\nquit\n");
        assertTrue(text.contains("No previous room."), text);
        assertTrue(text.contains("map - Campus map"), text);
    }

    /** 测试用例12：无效方向和缺少方向的移动都不会产生历史记录。 */
    @Test
    void failedMovesDoNotAddHistory()
    {
        String text = play("go south\ngo south\ngo\nback\nlook\nquit\n");
        assertTrue(text.contains("There is no door!"), text);
        assertTrue(text.contains("Go where?"), text);
        assertTrue(text.contains("map - Campus map"), text);
    }

    /** 测试用例13：带参数的回退命令不会改变位置或消耗历史记录。 */
    @Test
    void backWithArgumentKeepsHistory()
    {
        String text = play("go south\nback extra\nlook\nback\nlook\nquit\n");
        int usage = text.indexOf("Usage: back");
        int lab = text.indexOf("laptop - Lab computer");
        int entrance = text.indexOf("map - Campus map");
        assertTrue(usage >= 0 && lab > usage && entrance > lab, text);
    }

    /** 超重时保留电脑，放下钥匙后恰好满载。 */
    @Test
    void itemsReportsBothWeightsBeforeAndAfterRetry()
    {
        String text = play("take map\ntake key\ngo south\ntake laptop\nitems\n"
                + "drop key\ntake laptop\nitems\nquit\n").replace("\r", "");
        assertTrue(text.contains("Too heavy: laptop"), text);
        assertTrue(text.contains("Room items:\n- laptop - Lab computer (1800 g)\nRoom weight: 1800 g"), text);
        assertTrue(text.contains("Carried: 70 / 1850 g"), text);
        assertTrue(text.contains("Room items:\n- key - Brass key (20 g)\nRoom weight: 20 g"), text);
        assertTrue(text.contains("Explorer's backpack:\n- map - Campus map (50 g)\n"
                + "- laptop - Lab computer (1800 g)\nCarried: 1850 / 1850 g"), text);
    }

    /** 回退时携带背包，全部放下后可通过 look 查看物品。 */
    @Test
    void dropAllAfterBackLeavesItemsInCurrentRoom()
    {
        String text = play("take map\ngo south\ntake laptop\nback\ndrop all\nlook\nitems\ndrop all\nquit\n");
        assertTrue(text.contains("Dropped all items: 2"), text);
        assertTrue(text.contains("laptop - Lab computer (1800 g)"), text);
        assertTrue(text.contains("Room weight: 1870 g"), text);
        assertTrue(text.contains("Explorer's backpack: none"), text);
        assertTrue(text.contains("Carried: 0 / 1850 g"), text);
        assertTrue(text.contains("Backpack is empty."), text);
    }

    /** 错误参数或物品不存在时给出提示，游戏可以继续运行。 */
    @Test
    void invalidInventoryCommandsPreserveState()
    {
        String text = play("take\ndrop\nitems key\ntake laptop\ndrop map\nitems\nquit\n");
        assertTrue(text.contains("Usage: take <item>"), text);
        assertTrue(text.contains("Usage: drop <item> or drop all"), text);
        assertTrue(text.contains("Usage: items"), text);
        assertTrue(text.contains("No such item here: laptop"), text);
        assertTrue(text.contains("Not in backpack: map"), text);
        assertTrue(text.contains("Room weight: 70 g"), text);
        assertTrue(text.contains("Carried: 0 / 1850 g"), text);
    }

    /** 将地图留在实验室后返回主入口，再进入实验室可以重新拾取同一件物品。 */
    @Test
    void droppedItemStaysInItsRoomAcrossVisits()
    {
        String text = play("take map\ngo south\ndrop map\nback\ntake map\n"
                + "go south\nlook\ntake map\nitems\nquit\n");
        int missing = text.indexOf("No such item here: map");
        int found = text.indexOf("map - Campus map", missing);
        int pickedUp = text.indexOf("Taken: map", found);
        assertTrue(missing >= 0 && found > missing && pickedUp > found, text);
        assertTrue(text.contains("Room weight: 1800 g"), text);
        assertTrue(text.contains("Carried: 50 / 1850 g"), text);
    }

    /** 第二局应有独立的地图、背包和回退栈。 */
    @Test
    void newGameStartsWithFreshState()
    {
        play("take map\ngo south\ntake laptop\nquit\n");
        String text = play("back\nitems\nquit\n");
        assertTrue(text.contains("No previous room."), text);
        assertTrue(text.contains("Room weight: 70 g"), text);
        assertTrue(text.contains("Carried: 0 / 1850 g"), text);
        assertFalse(text.contains("laptop"), text);
    }

    /**
     * 模拟用户输入并获取游戏控制台输出。
     *
     * @param input 模拟用户输入的命令序列
     * @return 游戏运行过程中产生的输出信息
     */
    private String play(String input)
    {
        // 保存原始输入输出流
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        // 创建用于保存游戏输出的缓冲区
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try (PrintStream capture = new PrintStream(
                output, true, StandardCharsets.UTF_8)) {

            // 设置模拟输入
            System.setIn(new ByteArrayInputStream(
                    input.getBytes(StandardCharsets.UTF_8)));

            // 捕获游戏输出
            System.setOut(capture);

            // 启动游戏
            new Game().play();

        } finally {

            // 恢复原始输入输出流
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}