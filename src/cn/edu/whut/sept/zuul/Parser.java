package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类负责从终端读取用户输入，并将其解析为{@link Command}对象。
 * 
 * 输入的一行文本被拆分为最多两个单词：第一个单词作为命令词，第二个单词作为命令的附加参数。
 * 若第一个单词不在合法命令词表中，则生成一个“无法识别”的命令对象，其命令词为 null，供{@link Game}提示用户重新输入。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Parser
{
    /**
     * 合法命令词表，用于判断用户输入的第一个单词是否为有效命令.
     */
    private CommandWords commands;

    /**
     * 绑定到标准输入的扫描器，用于逐行读取用户键入的内容.
     */
    private Scanner reader;

    /**
     * 创建一个解析器，并初始化命令词表与标准输入扫描器.
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从标准输入读取一行内容，并解析为一条命令对象.
     * 
     * 读取前先输出提示符"&gt;"。该行被拆分为最多两个单词：第一个作为命令词，第二个作为附加参数。
     * 若第一个单词不是合法命令词，则返回一个命令词为null的命令对象，表示该输入无法识别。
     * 若用户直接回车未输入任何内容，同样返回无法识别的命令。
     *
     * @return 解析得到的命令对象，其命令词可能为null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 将所有合法命令词打印到标准输出.
     * 
     * 该方法把请求转发给内部的命令词表对象，由{@link CommandWords#showAll()} 完成实际的输出。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
