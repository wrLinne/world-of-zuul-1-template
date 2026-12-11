package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”游戏的程序入口类。
 * 
 * 本类只负责启动程序：创建 {@link Game} 类的实例，并调用其{@code play()} 方法开始游戏。
 * 游戏的初始化、房间创建和命令循环均由 {@link Game} 类完成，因此本类不包含任何游戏逻辑。
 *
 * @author 林婉如
 * @version 1.0
 */
public class Main
{
    /**
     * 程序启动入口。
     * 
     * 创建游戏对象并开始运行，程序在该方法返回后结束。
     *
     * @param args 命令行参数，本程序不接收也不使用任何命令行参数
     */
    public static void main(String[] args)
    {
        Game game = new Game();
        game.play();
    }
}
