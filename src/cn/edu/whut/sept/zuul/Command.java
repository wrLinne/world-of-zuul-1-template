package cn.edu.whut.sept.zuul;

/**
 * 该类表示一条由用户输入解析得到的游戏命令。
 * 
 * 每个命令对象由命令词和一个可选的附加参数组成，例如用户输入"go north" 时，命令词为 "go"，附加参数为 "north"。
 * 命令对象由{@link Parser}创建，交给{@link Game}执行。
 * 
 * 命令对象一旦创建后不再被修改，因此可以在程序的不同部分之间安全地传递。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Command
{
    /**
     * 命令词，当用户输入无法识别时为null.
     */
    private String commandWord;

    /**
     * 命令的附加参数，用户未输入时为null.
     */
    private String secondWord;

    /**
     * 创建一个命令对象.
     *
     * @param firstWord 命令词，若用户输入的单词不在合法命令表中，则传入null.
     * @param secondWord 命令的附加参数，若用户只输入了一个单词，则传入null.
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回本命令的命令词.
     *
     * @return 命令词，若该命令无法被识别，则返回null.
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回本命令的附加参数.
     *
     * @return 附加参数，若用户未输入第二个单词，则返回null.
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断本命令是否无法被识别.
     * 
     * 当命令词为null时，说明用户输入的单词不在合法命令表中，该命令无法被执行.
     *
     * @return 命令词为null时返回true，否则返回false.
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断本命令是否带有附加参数.
     *
     * @return 用户输入中包含第二个单词时返回true，否则返回false.
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
