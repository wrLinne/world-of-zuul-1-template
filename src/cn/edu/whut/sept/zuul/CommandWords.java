package cn.edu.whut.sept.zuul;

/**
 * 该类维护游戏中的合法命令词表。
 * 
 * 所有被游戏认可的命令词都登记在{@link #validCommands}数组中。
 * {@link Parser}借助{@link #isCommand(String)}判断用户输入的第一个单词是否为合法命令。
 * 若要为游戏新增命令，必须同时在本类的命令表中登记，否则该命令会被当作无法识别而丢弃。
 *
 * @author 林婉如
 * @version 1.0
 */
public class CommandWords
{
    /**
     * 全部合法命令词。数组内容在类加载时初始化，之后不再改变。
     */
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "back", "take", "drop", "items", "examine"
    };


    /**
     * 创建一个命令词表对象。
     * 
     * 命令词已由静态数组初始化，因此构造方法中无需做任何额外工作。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定单词是否为合法命令词。
     * 
     * 逐个比对{@link #validCommands}中的每一项，只要有一个相同即认为合法。
     *
     * @param aString 待检查的单词，可能为null.
     * @return 该单词属于合法命令词时返回true，否则返回false.
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 将所有合法命令词打印到标准输出，以两个空格分隔。
     * 
     * 该方法由{@link Game#printHelp()}间接调用，用于在玩家输入"help" 时列出可用命令。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
