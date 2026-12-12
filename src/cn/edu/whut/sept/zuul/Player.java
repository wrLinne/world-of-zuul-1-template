package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/**
 * 该类表示玩家。
 * 
 * 玩家持有一个物品列表和携带重量上限。拾取物品前先判断总重量是否超出上限，超出则拒绝拾取。
 * 本类只负责状态与判定，不直接向终端输出，提示信息由{@link Game}根据返回值决定。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Player
{
    /**
     * 玩家当前携带的物品列表.
     */
    private List<Item> items;

    /**
     * 玩家可携带物品的总重量上限.
     */
    private int maxWeight;

    /**
     * 创建一个玩家.
     *
     * @param maxWeight 可携带物品的总重量上限
     */
    public Player(int maxWeight)
    {
        items = new ArrayList<>();
        this.maxWeight = maxWeight;
    }

    /**
     * 判断能否拾取指定物品.
     * 
     * 当前携带重量加上该物品重量不超过上限时才能拾取。
     *
     * @param item 待拾取的物品
     * @return 可以拾取时返回true，否则返回false
     */
    public boolean canTake(Item item)
    {
        return getCurrentWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 将物品放入背包.
     *
     * @param item 要拾取的物品
     */
    public void takeItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称从背包中取出物品.
     *
     * @param name 物品名称
     * @return 被取出的物品；背包中没有该物品时返回null
     */
    public Item dropItem(String name)
    {
        Item found = getItem(name);
        if(found != null) {
            items.remove(found);
        }
        return found;
    }

    /**
     * 按名称查找背包中的物品.
     *
     * @param name 物品名称
     * @return 名称匹配的物品，背包中没有该物品时返回null
     */
    public Item getItem(String name)
    {
        for(Item item : items) {
            if(item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 返回背包中的全部物品.
     *
     * @return 物品列表
     */
    public List<Item> getItems()
    {
        return items;
    }

    /**
     * 返回背包中物品的总重量.
     *
     * @return 当前携带重量
     */
    public int getCurrentWeight()
    {
        int total = 0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 返回携带重量上限.
     *
     * @return 重量上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }
}
