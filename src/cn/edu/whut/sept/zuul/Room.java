package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * 表示游戏中的一个房间，保存房间描述和各个方向通往的相邻房间。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 保存当前房间中的所有物品。
     */
    private final List<Item> items = new ArrayList<>();

   /**
     * 创建一个房间，并初始化空的出口表。
     *
     * @param description 用于描述房间位置的文字
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向通往的房间。如果该方向已有出口，则更新它的目的地。
     *
     * @param direction 出口方向，例如 {@code north}
     * @param neighbor 该方向通往的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 创建房间时传入的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回适合在玩家进入房间时显示的完整说明。
     *
     * @return 房间位置说明和出口列表，两者以换行分隔
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 将已设置的出口方向拼接成一行文字。
     *
     * @return 以 {@code Exits:} 开头的出口列表
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 根据方向查找相邻的房间。
     *
     * @param direction 要查询的出口方向
     * @return 该方向通往的房间。如果没有对应的出口，则返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向当前房间添加一个物品。
     *
     * @param item 需要添加的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 获取当前房间中所有物品的描述信息。
     *
     * @return 当前房间的物品列表
     */
    public String getItemDescription()
    {
        // 判断房间中是否存在物品
        if (items.isEmpty()) {
            return "Items: none";
        }

        StringBuilder result = new StringBuilder("Items:");

        // 遍历并拼接所有物品信息
        for (Item item : items) {
            result.append("\n- ").append(item);
        }

        return result.toString();
    }
}


