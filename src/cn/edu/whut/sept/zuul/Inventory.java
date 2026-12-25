package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/** 房间与背包共用的物品清单。按放入顺序显示和查找物品。 */
final class Inventory
{
    /** 同名物品按加入顺序存放，查找时优先匹配最早放入的物品。 */
    private final List<Item> items;

    /** 为一个房间或一个玩家创建独立的空清单。 */
    Inventory()
    {
        items = new ArrayList<>();
    }

    /**
     * 追加一件物品。
     * @param item 要加入清单的物品
     */
    void add(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称查找物品，查找后物品仍在原处。
     * @param name 物品名称
     * @return 第一个同名物品，找不到时返回 null
     */
    Item find(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 将指定物品转移至另一份清单。
     * @param item 待转移的物品
     * @param destination 目标清单
     * @throws IllegalArgumentException 当指定物品不在本清单中时抛出
     */
    void moveTo(Item item, Inventory destination)
    {
        if (!items.remove(item)) {
            throw new IllegalArgumentException("Item not in inventory");
        }
        destination.add(item);
    }

    /**
     * 按原顺序转移全部物品并清空当前清单。
     * @param destination 接收全部物品的另一份清单
     * @return 实际转移的物品数量
     */
    int moveAllTo(Inventory destination)
    {
        int count = items.size();
        destination.items.addAll(items);
        items.clear();
        return count;
    }

    /**
     * 用 long 累加每件物品的重量。
     * @return 清单内所有物品的总重量（克）
     */
    long getWeightGrams()
    {
        return items.stream().mapToLong(Item::getWeightGrams).sum();
    }

    /**
     * 按存放顺序生成多行物品信息。
     * @param heading 清单标题
     * @return 每件物品的描述，空清单显示 none
     */
    String describe(String heading)
    {
        if (items.isEmpty()) {
            return heading + ": none";
        }
        StringBuilder result = new StringBuilder(heading).append(':');
        for (Item item : items) {
            result.append("\n- ").append(item);
        }
        return result.toString();
    }
}
