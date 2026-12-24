package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void helpListsOriginalCommands()
    {
        String text = play("help\nquit\n");

        // 统一处理空格和换行符
        String normalized = text.replaceAll("\\s+", " ");

        // 验证帮助信息包含已注册的命令
        assertTrue(normalized.contains(
                "Your command words are: go quit help"), text);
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