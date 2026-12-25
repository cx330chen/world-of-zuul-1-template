package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一个物品。
 * 每个物品具有名称、描述和重量。
 * 重量单位为克。
 */
public final class Item
{
    /** 拾取、丢弃时使用的命令参数。 */
    private final String name;
    /** 观察房间或查看清单时展示的说明。 */
    private final String description;
    /** 计入背包负重的克数，允许为零。 */
    private final int weightGrams;

    /**
     * 创建一个物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weightGrams 物品重量，单位为克
     * @throws IllegalArgumentException 重量为负数时抛出异常
     */
    public Item(String name, String description, int weightGrams)
    {
        if (weightGrams < 0) {
            throw new IllegalArgumentException(
                    "Weight cannot be negative");
        }

        this.name = name;
        this.description = description;
        this.weightGrams = weightGrams;
    }

    /**
     * 获取物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品重量。
     *
     * @return 物品重量，单位为克
     */
    public int getWeightGrams()
    {
        return weightGrams;
    }

    /**
     * 返回物品的完整信息。
     *
     * @return 包含物品名称、描述和重量的字符串
     */
    @Override
    public String toString()
    {
        return name + " - " + description
                + " (" + weightGrams + " g)";
    }
}