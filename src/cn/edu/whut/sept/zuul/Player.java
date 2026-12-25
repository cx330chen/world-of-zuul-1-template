package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/** 管理玩家的位置、移动历史和随身物品。 */
public final class Player
{
    /** 拾取结果，用于区分物品不存在和背包超重。 */
    public enum TakeResult {
        /** 物品已移入背包。 */
        TAKEN,
        /** 当前房间没有该名称的物品。 */
        NOT_FOUND,
        /** 剩余容量不足，物品留在原处。 */
        TOO_HEAVY
    }

    /** 显示在背包清单标题中的玩家名。 */
    private final String name;
    /** 玩家可携带的最大总重量，单位为克。 */
    private final int capacityGrams;
    /** 移动和回退时随玩家携带的物品。 */
    private final Inventory backpack = new Inventory();
    /** 栈顶是最近一次成功移动前所在的房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();
    /** 当前执行移动和物品操作的房间。 */
    private Room currentRoom;

    /**
     * 在起点创建一名背包和历史记录均为空的玩家。
     * @param name 玩家姓名
     * @param startRoom 初始房间
     * @param capacityGrams 最大负重（克）
     * @throws IllegalArgumentException 负重上限为负数时抛出
     */
    public Player(String name, Room startRoom, int capacityGrams)
    {
        if (capacityGrams < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        this.name = name;
        this.currentRoom = startRoom;
        this.capacityGrams = capacityGrams;
    }

    /**
     * 获取当前位置以显示房间信息。
     * @return 玩家所在的房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 根据背包内现有物品计算负重。
     * @return 玩家当前携带的总重量（克）
     */
    public long getCarriedWeightGrams()
    {
        return backpack.getWeightGrams();
    }

    /**
     * 仅在指定出口有相邻房间时记录原位置并移动。
     * @param direction 移动方向
     * @return 出口有效并完成移动时返回 true
     */
    public boolean move(String direction)
    {
        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom == null) {
            return false;
        }
        roomHistory.push(currentRoom);
        currentRoom = nextRoom;
        return true;
    }

    /**
     * 取出最近一条移动记录并回到该位置。
     * @return 成功回到上一个房间时返回 true
     */
    public boolean goBack()
    {
        if (roomHistory.isEmpty()) {
            return false;
        }
        currentRoom = roomHistory.pop();
        return true;
    }

    /**
     * 检查物品和剩余容量后再执行转移，允许恰好达到上限。
     * @param itemName 房间中的物品名称
     * @return 拾取结果
     */
    public TakeResult take(String itemName)
    {
        Inventory roomItems = currentRoom.getItems();
        Item item = roomItems.find(itemName);
        if (item == null) {
            return TakeResult.NOT_FOUND;
        }
        if (item.getWeightGrams() > capacityGrams - getCarriedWeightGrams()) {
            return TakeResult.TOO_HEAVY;
        }
        roomItems.moveTo(item, backpack);
        return TakeResult.TAKEN;
    }

    /**
     * 将背包中最先匹配的物品放入当前房间。
     * @param itemName 背包中的物品名称
     * @return 成功放入当前房间时返回 true
     */
    public boolean drop(String itemName)
    {
        Item item = backpack.find(itemName);
        if (item == null) {
            return false;
        }
        backpack.moveTo(item, currentRoom.getItems());
        return true;
    }

    /**
     * 在当前位置放下全部随身物品。
     * @return 从背包放入当前房间的物品数量
     */
    public int dropAll()
    {
        return backpack.moveAllTo(currentRoom.getItems());
    }

    /**
     * 生成 items 命令的输出。
     * @return 房间和背包的物品明细、总重量与负重上限
     */
    public String describeItems()
    {
        Inventory roomItems = currentRoom.getItems();
        return roomItems.describe("Room items")
                + "\nRoom weight: " + roomItems.getWeightGrams() + " g\n"
                + backpack.describe(name + "'s backpack")
                + "\nCarried: " + getCarriedWeightGrams() + " / " + capacityGrams + " g";
    }
}
