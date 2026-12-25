package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/** 管理玩家的位置、移动历史和随身物品。 */
public final class Player
{
    /** 拾取结果，用于区分物品不存在和背包超重。 */
    public enum TakeResult { TAKEN, NOT_FOUND, TOO_HEAVY }

    private final String name;
    private final int capacityGrams;
    private final Inventory backpack = new Inventory();
    private final Deque<Room> roomHistory = new ArrayDeque<>();
    private Room currentRoom;

    /**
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

    /** @return 玩家所在的房间 */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /** @return 玩家当前携带的总重量（克） */
    public long getCarriedWeightGrams()
    {
        return backpack.getWeightGrams();
    }

    /**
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

    /** @return 成功回到上一个房间时返回 true */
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

    /** @return 从背包放入当前房间的物品数量 */
    public int dropAll()
    {
        return backpack.moveAllTo(currentRoom.getItems());
    }

    /** @return 房间和背包的物品明细、总重量与负重上限 */
    public String describeItems()
    {
        Inventory roomItems = currentRoom.getItems();
        return roomItems.describe("Room items")
                + "\nRoom weight: " + roomItems.getWeightGrams() + " g\n"
                + backpack.describe(name + "'s backpack")
                + "\nCarried: " + getCarriedWeightGrams() + " / " + capacityGrams + " g";
    }
}
