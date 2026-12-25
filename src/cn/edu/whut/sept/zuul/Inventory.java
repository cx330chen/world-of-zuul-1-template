package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/** 房间与背包共用的物品清单。按放入顺序显示和查找物品。 */
final class Inventory
{
    private final List<Item> items = new ArrayList<>();

    /** @param item 要加入清单的物品 */
    void add(Item item)
    {
        items.add(item);
    }

    /**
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
     */
    void moveTo(Item item, Inventory destination)
    {
        if (!items.remove(item)) {
            throw new IllegalArgumentException("Item not in inventory");
        }
        destination.add(item);
    }

    /**
     * @param destination 接收全部物品的清单
     * @return 实际转移的物品数量
     */
    int moveAllTo(Inventory destination)
    {
        int count = items.size();
        destination.items.addAll(items);
        items.clear();
        return count;
    }

    /** @return 清单内所有物品的总重量（克） */
    long getWeightGrams()
    {
        return items.stream().mapToLong(Item::getWeightGrams).sum();
    }

    /**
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
