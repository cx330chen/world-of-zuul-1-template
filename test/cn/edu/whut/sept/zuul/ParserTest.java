package cn.edu.whut.sept.zuul;

import java.util.Scanner;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 命令解析器单元测试类。
 * 验证正常命令、命令注册和空输入的处理情况。
 */
class ParserTest
{
    /**
     * 测试用例1：验证正常移动命令的解析。
     */
    @Test
    void readsCommandAndDirection()
    {
        // 模拟用户输入go south
        try (Scanner input = new Scanner("go south\n")) {

            Parser parser = new Parser(Set.of("go"), input);

            // 获取解析结果
            Command move = parser.getCommand();

            // 验证命令词和方向参数
            assertEquals("go", move.getCommandWord());
            assertEquals("south", move.getSecondWord());
        }
    }

    /**
     * 测试用例2：验证解析器只识别已注册的命令。
     */
    @Test
    void recognizesOnlyRegisteredWords()
    {
        try (Scanner input = new Scanner("inspect\ngo south\n")) {

            // 仅注册inspect命令
            Parser parser = new Parser(Set.of("inspect"), input);

            // 验证已注册命令能够被正确识别
            assertEquals("inspect",
                    parser.getCommand().getCommandWord());

            // 验证未注册命令被判定为未知命令
            assertTrue(parser.getCommand().isUnknown());
        }
    }

    /**
     * 测试用例3：验证空白输入的处理。
     */
    @Test
    void handlesEmptyInput()
    {
        try (Scanner input = new Scanner("   \n")) {

            Parser parser = new Parser(Set.of("go"), input);

            Command blank = parser.getCommand();

            // 验证空白输入被判定为未知命令
            assertTrue(blank.isUnknown());

            // 验证空白输入没有第二个参数
            assertFalse(blank.hasSecondWord());
        }
    }

    /** 多余的空白符应被忽略，下一行命令不能沿用上一行的参数。 */
    @Test
    void separatesCommandsAcrossWhitespaceAndLines()
    {
        try (Scanner input = new Scanner("  take\t  map  \n  items  \n")) {
            Parser parser = new Parser(Set.of("take", "items"), input);
            Command take = parser.getCommand();
            assertEquals("take", take.getCommandWord());
            assertEquals("map", take.getSecondWord());
            Command items = parser.getCommand();
            assertEquals("items", items.getCommandWord());
            assertFalse(items.hasSecondWord());
        }
    }
}