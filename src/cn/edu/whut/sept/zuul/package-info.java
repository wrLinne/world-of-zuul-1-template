/**
 * 本包实现World-of-Zuul文本冒险游戏的全部逻辑。
 *
 * 程序由{@link Main}启动{@link Game}，Game 借助 {@link Parser}读取并解析玩家输入，得到 {@link Command} 后按命令词分派执行。
 * 玩家与场景分别由 {@link Player} 和 {@link Room} 表示，物品统一建模为 {@link Item}，命令处理逻辑统一约定为{@link CommandHandler}。
 * 命令分派采用映射表实现，Game在initHandlers()中把命令词与CommandHandler 逐条对应，新增命令只需追加一条映射，无需修改分派方法本身，符合开闭原则。
 *
 * @author 林婉如
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
