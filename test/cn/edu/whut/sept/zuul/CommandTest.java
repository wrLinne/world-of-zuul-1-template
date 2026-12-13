package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Command 类的单元测试：命令词与附加参数的判定。
 *
 * @author 林婉如
 * @version 1.0
 */
public class CommandTest
{
    @Test
    public void testCommandWithBothWords()
    {
        Command c = new Command("go", "north");
        assertFalse(c.isUnknown());
        assertEquals("go", c.getCommandWord());
        assertEquals("north", c.getSecondWord());
        assertTrue(c.hasSecondWord());
    }

    @Test
    public void testUnknownCommand()
    {
        Command c = new Command(null, null);
        assertTrue(c.isUnknown());
        assertNull(c.getCommandWord());
        assertFalse(c.hasSecondWord());
    }

    @Test
    public void testCommandWithoutSecondWord()
    {
        Command c = new Command("help", null);
        assertFalse(c.isUnknown());
        assertFalse(c.hasSecondWord());
    }
}
