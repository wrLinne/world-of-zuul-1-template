package cn.edu.whut.sept.zuul;

/**
 * 该类表示游戏中的一个物品。
 * 
 * 物品有名称、描述和重量三个属性。名称用于玩家在命令中指代该物品，描述用于向玩家展示，重量供后续背包容量判定使用。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Item
{
    /**
     * 物品名称，玩家在命令中用该名称指代它.
     */
    private String name;

    /**
     * 物品的文字描述.
     */
    private String description;

    /**
     * 物品重量，用于背包容量判定.
     */
    private int weight;

    /**
     * 创建一个物品.
     *
     * @param name 物品名称
     * @param description 物品的文字描述
     * @param weight 物品重量
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称.
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述.
     *
     * @return 物品的文字描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量.
     *
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }
}
