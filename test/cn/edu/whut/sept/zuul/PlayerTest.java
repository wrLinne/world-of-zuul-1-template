package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Player 类的单元测试：重量上限判定与物品收放。
 *
 * @author 林婉如
 * @version 1.0
 */
public class PlayerTest
{
    @Test
    public void testNewPlayerCarriesNothing()
    {
        Player p = new Player(10);
        assertTrue(p.getItems().isEmpty());
        assertEquals(0, p.getCurrentWeight());
        assertEquals(10, p.getMaxWeight());
    }

    @Test
    public void testCanTakeWithinLimit()
    {
        Player p = new Player(10);
        Item book = new Item("book", "a book", 3);
        assertTrue(p.canTake(book));
        p.takeItem(book);
        assertEquals(3, p.getCurrentWeight());
    }

    @Test
    public void testCannotTakeWhenExceedingLimit()
    {
        Player p = new Player(10);
        p.takeItem(new Item("computer", "a computer", 8));
        assertFalse(p.canTake(new Item("book", "a book", 3)));
    }

    @Test
    public void testCanTakeWhenExactlyAtLimit()
    {
        Player p = new Player(10);
        p.takeItem(new Item("a", "item a", 4));
        p.takeItem(new Item("b", "item b", 4));
        assertTrue(p.canTake(new Item("c", "item c", 2)));
    }

    @Test
    public void testDropItem()
    {
        Player p = new Player(10);
        Item key = new Item("key", "a key", 1);
        p.takeItem(key);
        assertEquals(1, p.getCurrentWeight());
        assertSame(key, p.dropItem("key"));
        assertNull(p.getItem("key"));
        assertEquals(0, p.getCurrentWeight());
    }

    @Test
    public void testDropMissingItemReturnsNull()
    {
        Player p = new Player(10);
        assertNull(p.dropItem("key"));
    }
}
