package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 该类表示游戏地图中的一个房间。
 * 
 * 每个房间有一句文字描述，并保存与其他房间之间的连接关系。
 * 出口以“方向 → 相邻房间”的映射形式保存在{@link #exits}中，方向使用"north"、"south"、"east"、"west"等字符串表示。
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
     * 创建一个具有指定描述、且暂时没有任何出口的房间.
     *
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为房间增加一个出口.
     * 
     * 若该方向已有出口，则原有的相邻房间会被覆盖。
     *
     * @param direction 出口方向，例如 "north"、"east"
     * @param neighbor 该方向上的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述.
     *
     * @return 房间的描述文字，例如 "in the campus pub"
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回进入房间时显示的完整描述.
     * 
     * 完整描述由两部分组成：房间自身的描述，以及当前可用的出口列表。
     *
     * @return 形如"You are in a campus pub.\nExits: east"的多行字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成房间出口列表的字符串表示.
     * 
     * 遍历 {@link #exits} 的全部键，将其依次拼接在"Exits:"之后，各方向之间以一个空格分隔。
     *
     * @return 形如"Exits: north east"的字符串；房间无出口时仅返回 "Exits:"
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
     * 返回指定方向上的相邻房间.
     *
     * @param direction 出口方向，例如 "north"、"east"
     * @return 该方向上的相邻房间；若该方向没有出口则返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
