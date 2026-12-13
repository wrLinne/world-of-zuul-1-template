package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Room 类的单元测试：出口管理、物品管理与描述生成。
 *
 * @author 林婉如
 * @version 1.0
 */
public class RoomTest
{
    @Test
    public void testSetAndGetExit()
    {
        Room a = new Room("room a");
        Room b = new Room("room b");
        a.setExit("north", b);
        assertSame(b, a.getExit("north"));
    }

    @Test
    public void testGetExitReturnsNullForUnknownDirection()
    {
        Room a = new Room("room a");
        assertNull(a.getExit("south"));
    }

    @Test
    public void testSetExitOverwritesExistingDirection()
    {
        Room a = new Room("room a");
        Room b = new Room("room b");
        Room c = new Room("room c");
        a.setExit("north", b);
        a.setExit("north", c);
        assertSame(c, a.getExit("north"));
    }

    @Test
    public void testAddAndGetItem()
    {
        Room a = new Room("room a");
        Item apple = new Item("apple", "a red apple", 1);
        a.addItem(apple);
        assertSame(apple, a.getItem("apple"));
        assertNull(a.getItem("pear"));
    }

    @Test
    public void testRemoveItem()
    {
        Room a = new Room("room a");
        Item apple = new Item("apple", "a red apple", 1);
        a.addItem(apple);
        assertSame(apple, a.removeItem("apple"));
        assertNull(a.getItem("apple"));
        assertNull(a.removeItem("apple"));
    }

    @Test
    public void testLongDescriptionHasNoItemsLineWhenEmpty()
    {
        Room a = new Room("in a lab");
        assertFalse(a.getLongDescription().contains("Items:"));
    }

    @Test
    public void testLongDescriptionContainsItemNames()
    {
        Room a = new Room("in a lab");
        a.addItem(new Item("computer", "a computer", 5));
        a.addItem(new Item("key", "a key", 1));
        String text = a.getLongDescription();
        assertTrue(text.contains("Items:"));
        assertTrue(text.contains("computer"));
        assertTrue(text.contains("key"));
    }
}
