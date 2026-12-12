package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * 该类表示游戏地图中的一个房间。
 * 
 * 每个房间有一句文字描述，并保存与其他房间之间的连接关系。
 * 出口以“方向 → 相邻房间”的映射形式保存在{@link #exits}中，方向使用"north"、"south"、"east"、"west"等字符串表示。
 * 房间内还可以存放若干物品，玩家进入房间时会在描述中看到物品列表。
 * 房间对象由{@link Game#createRooms()}创建并互相连接，玩家通过{@link #getExit(String)}获取某个方向上的相邻房间。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Room
{
    /**
     * 房间的文字描述.
     */
    private String description;

    /**
     * 房间的出口表，键为方向字符串，值为该方向上的相邻房间.
     */
    private HashMap<String, Room> exits;

    /**
     * 房间中存放的物品列表，进入房间时按列表顺序显示.
     */
    private List<Item> items;

    /**
     * 创建一个具有指定描述、且暂时没有任何出口和物品的房间.
     *
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 为房间增加一个出口.
     * 
     * 若该方向已有出口，则原有的相邻房间会被覆盖。
     *
     * @param direction 出口方向
     * @param neighbor 该方向上的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 在房间中放置一个物品.
     *
     * @param item 要放置的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称查找房间中的物品.
     *
     * @param name 物品名称
     * @return 名称匹配的物品；房间中没有该物品时返回null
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
     * 按名称从房间中取出一个物品.
     *
     * @param name 物品名称
     * @return 被取出的物品；房间中没有该物品时返回null
     */
    public Item removeItem(String name)
    {
        Item found = getItem(name);
        if(found != null) {
            items.remove(found);
        }
        return found;
    }

    /**
     * 返回房间的简短描述.
     *
     * @return 房间的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回进入房间时显示的完整描述.
     * 房间自身的描述、当前可用的出口列表，以及房间内存在的物品列表（房间中没有物品时不显示该行）。
     *
     * @return 多行字符串
     */
    public String getLongDescription()
    {
        String text = "You are " + description + ".\n" + getExitString();
        if(!items.isEmpty()) {
            text += "\n" + getItemString();
        }
        return text;
    }

    /**
     * 生成房间出口列表的字符串表示.
     * 
     * 遍历{@link #exits}的全部键，将其依次拼接在"Exits:"之后，各方向之间以一个空格分隔。
     *
     * @return 字符串，房间无出口时仅返回 "Exits:"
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
     * 生成房间物品列表的字符串表示.
     * 
     * 遍历{@link #items}，将每个物品的名称拼接在"Items:"之后，各名称之间以一个空格分隔。
     *
     * @return 字符串
     */
    private String getItemString()
    {
        String returnString = "Items:";
        for(Item item : items) {
            returnString += " " + item.getName();
        }
        return returnString;
    }

    /**
     * 返回指定方向上的相邻房间.
     *
     * @param direction 出口方向
     * @return 该方向上的相邻房间，若该方向没有出口则返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
