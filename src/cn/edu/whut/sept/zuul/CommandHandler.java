package cn.edu.whut.sept.zuul;

/**
 * 该接口表示一条游戏命令的处理逻辑。
 * 
 * 每条命令对应一个实现该接口的对象，由{@link Game} 登记在“命令词 → 处理器”的映射表中。玩家输入命令后，{@link Game} 按命令词取出对应的处理器并调用其 {@link #execute(Command)} 方法。
 * 采用该接口后，新增命令只需实现本接口并在映射表中登记一行，不必修改命令分派方法本身。
 *
 * @author 林婉如
 * @version 1.0
 */
public interface CommandHandler
{
    /**
     * 执行一条命令.
     *
     * @param command 待执行的命令对象
     * @return 该命令要求结束游戏时返回true，否则返回false
     */
    boolean execute(Command command);
}
