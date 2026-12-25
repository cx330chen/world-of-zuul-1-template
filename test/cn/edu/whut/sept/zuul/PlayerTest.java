package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 验证物品转移、负重边界及跨房间移动后的状态。 */
class PlayerTest
{
    private final Room entrance = new Room("at the entrance");
    private final Player player = new Player("Explorer", entrance, 50);

    /** 满载时仍可携带零重量物品，重复拾取不会复制物品。 */
    @Test
    void exactCapacityAllowsWeightlessItems()
    {
        entrance.addItem(new Item("map", "Map", 50));
        entrance.addItem(new Item("note", "Note", 0));
        assertEquals(Player.TakeResult.TAKEN, player.take("map"));
        assertEquals(Player.TakeResult.TAKEN, player.take("note"));
        assertEquals(Player.TakeResult.NOT_FOUND, player.take("map"));
        assertEquals(50, player.getCarriedWeightGrams());
        assertEquals("Items: none", entrance.getItemDescription());
        assertEquals(2, player.dropAll());
    }

    /** 超出上限一克时保留原物品，释放容量后可以重试。 */
    @Test
    void oneGramOverCapacityLeavesItemInRoom()
    {
        Item book = new Item("book", "Book", 50);
        entrance.addItem(book);
        entrance.addItem(new Item("pin", "Pin", 1));
        assertEquals(Player.TakeResult.TAKEN, player.take("pin"));
        assertEquals(Player.TakeResult.TOO_HEAVY, player.take("book"));
        assertSame(book, entrance.getItems().find("book"));
        assertEquals(1, player.getCarriedWeightGrams());
        assertTrue(player.drop("pin"));
        assertEquals(Player.TakeResult.TAKEN, player.take("book"));
    }

    /** 同名物品逐件操作，丢弃时放入玩家所在的房间。 */
    @Test
    void duplicateNamesTransferOneItemAtATime()
    {
        Room lab = new Room("in the lab");
        entrance.setExit("south", lab);
        Item first = new Item("key", "Small key", 10);
        Item second = new Item("key", "Large key", 20);
        entrance.addItem(first);
        entrance.addItem(second);
        assertEquals(Player.TakeResult.TAKEN, player.take("key"));
        assertSame(second, entrance.getItems().find("key"));
        assertEquals(Player.TakeResult.TAKEN, player.take("key"));
        assertTrue(player.move("south"));
        assertTrue(player.drop("key"));
        assertSame(first, lab.getItems().find("key"));
        assertEquals(20, player.getCarriedWeightGrams());
        assertTrue(player.goBack());
        assertEquals(1, player.dropAll());
        assertSame(second, entrance.getItems().find("key"));
        assertFalse(player.drop("key"));
        assertEquals(0, player.getCarriedWeightGrams());
    }

    /** 回退后改走另一条路，再次回退应沿着实际走过的路径。 */
    @Test
    void backtrackingFollowsTheNewBranch()
    {
        Room lab = new Room("lab");
        Room office = new Room("office");
        Room library = new Room("library");
        entrance.setExit("south", lab);
        lab.setExit("east", office);
        lab.setExit("west", library);

        assertTrue(player.move("south"));
        assertTrue(player.move("east"));
        assertTrue(player.goBack());
        assertTrue(player.move("west"));
        assertSame(library, player.getCurrentRoom());
        assertTrue(player.goBack());
        assertSame(lab, player.getCurrentRoom());
        assertTrue(player.goBack());
        assertSame(entrance, player.getCurrentRoom());
        assertFalse(player.goBack());
    }

    /** 拾取前先判断剩余容量，避免两个正整数相加溢出后错误放行。 */
    @Test
    void oversizedItemCannotBypassCapacity()
    {
        Item heavy = new Item("crate", "Heavy crate", Integer.MAX_VALUE);
        entrance.addItem(heavy);
        entrance.addItem(new Item("pin", "Pin", 1));
        assertEquals(2147483648L, entrance.getItems().getWeightGrams());
        assertEquals(Player.TakeResult.TAKEN, player.take("pin"));
        assertEquals(Player.TakeResult.TOO_HEAVY, player.take("crate"));
        assertSame(heavy, entrance.getItems().find("crate"));
        assertEquals(1, player.getCarriedWeightGrams());
    }
}
