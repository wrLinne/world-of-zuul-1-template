/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.Map;
import java.util.HashMap;

public class Game
{
    private Parser parser;
    private Room currentRoom;

    /**
     * 玩家对象，保存玩家携带的物品与重量上限.
     */
    private Player player;

    /**
     * 上一个进入的房间，供 back 命令回退使用；游戏开始时为null.
     */
    private Room previousRoom;

    /**
     * 命令处理器映射表，键为命令词，值为该命令对应的处理逻辑.
     */
    private Map<String, CommandHandler> handlers;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
        player = new Player(8);
        initHandlers();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // create the items
        outside.addItem(new Item("notice", "a small notice board", 1));
        theater.addItem(new Item("book", "a worn textbook", 2));
        pub.addItem(new Item("mug", "a beer mug", 1));
        lab.addItem(new Item("computer", "a desktop computer", 5));
        office.addItem(new Item("key", "an office key", 1));

        currentRoom = outside;  // start game outside
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and execute them until the game is over.
        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 初始化命令处理器映射表.
     * 
     * 每条命令在此登记一次，代替原先 processCommand() 中的 if-else 链。
     * 新增命令时只需在表中增加一行，不用再修改命令分派方法。
     */
    private void initHandlers()
    {
        handlers = new HashMap<>();

        handlers.put("help", this::runHelp);
        handlers.put("go", this::runGo);
        handlers.put("quit", this::quit);
        handlers.put("look", this::runLook);
        handlers.put("back", this::runBack);
        handlers.put("take", this::runTake);
        handlers.put("drop", this::runDrop);
        handlers.put("items", this::runItems);
        handlers.put("examine", this::runExamine);
    }

    /**
     * 执行用户输入的游戏指令.
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束指令，则返回 true，否则返回 false
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = handlers.get(command.getCommandWord());
        if(handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        return handler.execute(command);
    }

    /**
     * help 命令的处理逻辑.
     *
     * @param command 待处理的命令，本方法不使用其内容
     * @return 恒返回 false，表示不结束游戏
     */
    private boolean runHelp(Command command)
    {
        printHelp();
        return false;
    }

    /**
     * go 命令的处理逻辑.
     *
     * @param command 携带移动方向的命令
     * @return 恒返回 false，表示不结束游戏
     */
    private boolean runGo(Command command)
    {
        goRoom(command);
        return false;
    }

    /**
     * look 命令的处理逻辑：重新输出当前房间的完整描述.
     *
     * @param command 待处理的命令，本方法不使用其内容
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runLook(Command command)
    {
        System.out.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * back 命令的处理逻辑：返回上一次进入的房间。
     * 
     * 只支持回退一步：回退后清空记录，需再次移动才能继续使用 back。
     *
     * @param command 待处理的命令，本方法不使用其内容
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runBack(Command command)
    {
        if(previousRoom == null) {
            System.out.println("You have not been anywhere else yet.");
            return false;
        }

        currentRoom = previousRoom;
        previousRoom = null;
        System.out.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * take 命令的处理逻辑：把当前房间中的物品放入背包。
     * 
     * 需要检查物品是否存在、重量是否超出上限，两者都通过才真正移动物品。
     *
     * @param command 携带物品名称的命令
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runTake(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Item item = currentRoom.getItem(itemName);

        if(item == null) {
            System.out.println("There is no " + itemName + " here.");
            return false;
        }

        if(!player.canTake(item)) {
            System.out.println("The " + itemName + " is too heavy. You are carrying "
                    + player.getCurrentWeight() + " of at most " + player.getMaxWeight() + ".");
            return false;
        }

        currentRoom.removeItem(itemName);
        player.takeItem(item);
        System.out.println("You take the " + itemName + ". (" + item.getDescription() + ")");
        return false;
    }

    /**
     * drop 命令的处理逻辑：把背包中的物品放回当前房间。
     *
     * @param command 携带物品名称的命令
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runDrop(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Item item = player.dropItem(itemName);

        if(item == null) {
            System.out.println("You are not carrying a " + itemName + ".");
            return false;
        }

        currentRoom.addItem(item);
        System.out.println("You drop the " + itemName + ".");
        return false;
    }

    /**
     * items 命令的处理逻辑：列出背包中的物品与当前总重量。
     *
     * @param command 待处理的命令，本方法不使用其内容
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runItems(Command command)
    {
        if(player.getItems().isEmpty()) {
            System.out.println("You are not carrying anything.");
            return false;
        }

        System.out.println("You are carrying:");
        for(Item item : player.getItems()) {
            System.out.println("  " + item.getName() + " ("
                    + item.getDescription() + ", " + item.getWeight() + ")");
        }
        System.out.println("Total weight: " + player.getCurrentWeight()
                + " of at most " + player.getMaxWeight() + ".");
        return false;
    }

    /**
     * examine 命令的处理逻辑：查看指定物品的详细描述。
     * 
     * 先在玩家背包中查找，再在当前房间中查找，因此携带的物品和房间地上的物品都能查看。
     *
     * @param command 携带物品名称的命令
     * @return 恒返回false，表示不结束游戏
     */
    private boolean runExamine(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Examine what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Item item = player.getItem(itemName);
        if(item == null) {
            item = currentRoom.getItem(itemName);
        }

        if(item == null) {
            System.out.println("There is no " + itemName + " here or in your bag.");
            return false;
        }

        System.out.println(item.getName() + ": " + item.getDescription()
                + " (weight " + item.getWeight() + ")");
        return false;
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，否则打印输出错误信息.
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            previousRoom = currentRoom;   // 记录来源房间，供back使用
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
