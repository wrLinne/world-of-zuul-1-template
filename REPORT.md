# 软件工程实践一 实验报告

* 姓名：林婉如　　
* 学号：4002610044
* 专业班级：软件工程2401

## 一、样例工程概述
* World-of-Zuul是一个在终端里运行的文本冒险游戏。
* 程序没有图形界面，启动后打印欢迎语，然后等待用户输入命令。
* 可用的命令只有三个：go用来朝某个方向走，help查看帮助，quit退出。
* 地图上一共5个房间：校门口（outside）、教室（theater）、酒吧（pub）、机房（lab）和机房办公室（office），房间之间按东南西北互相连接。
* 走到没有出口的方向时会提示 "There is no door!"。
* 源码在“src/cn/edu/whut/sept/zuul/”下，初始共6个Java文件，有入口类、主控类、输入解析、命令数据对象，房间之间还构成了一个互相指向的图。本次实践在此基础上新增了Item、Player两个类与CommandHandler接口，另外补充package-info.java记录包级说明，最终为10个源文件。

## 二、代码结构分析
1. UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)$
    }
    class CommandHandler {
        <<interface>>
        +execute(Command command) boolean
    }
    class Game {
        -Parser parser
        -Room currentRoom
        -Player player
        -Room previousRoom
        -Map~String,CommandHandler~ handlers
        +Game()
        -createRooms()
        +play()
        -printWelcome()
        -initHandlers()
        -processCommand(Command command) boolean
        -runHelp(Command command) boolean
        -runGo(Command command) boolean
        -runLook(Command command) boolean
        -runBack(Command command) boolean
        -runTake(Command command) boolean
        -runDrop(Command command) boolean
        -runItems(Command command) boolean
        -runExamine(Command command) boolean
        -printHelp()
        -goRoom(Command command)
        -quit(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String aString) boolean
        +showAll()
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        -List~Item~ items
        +Room(String description)
        +setExit(String direction, Room neighbor)
        +getExit(String direction) Room
        +addItem(Item item)
        +getItem(String name) Item
        +removeItem(String name) Item
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        -getItemString() String
    }
    class Item {
        -String name
        -String description
        -int weight
        +Item(String name, String description, int weight)
        +getName() String
        +getDescription() String
        +getWeight() int
    }
    class Player {
        -List~Item~ items
        -int maxWeight
        +Player(int maxWeight)
        +canTake(Item item) boolean
        +takeItem(Item item)
        +dropItem(String name) Item
        +getItem(String name) Item
        +getItems() List~Item~
        +getCurrentWeight() int
        +getMaxWeight() int
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : currentRoom / previousRoom
    Game --> Player : player
    Game o-- CommandHandler : handlers 登记
    Game ..> CommandHandler : 方法引用构造
    CommandHandler ..> Command : 接收
    Parser --> CommandWords : 使用
    Parser ..> Command : 创建
    Game ..> Command : 执行
    Room --> Room : exits 关联
    Room o-- Item : 房间内存放
    Player o-- Item : 背包内携带
```

2. 各类的职责
* Main：只有main方法，new一个Game再调 play()。
* Game：字段有parser、currentRoom、player、previousRoom和handlers，构造方法里先调createRooms()把5个房间建出来并互相连接，再创建Parser与玩家Player(8)，最后调用initHandlers()登记命令处理映射，play()是一个while循环，反复读命令、执行命令，直到 processCommand()返回true后才退出。
* Parser：负责读输入，用Scanner读一整行，再用另一个Scanner把这一行切成最多两个单词，第一个单词在CommandWords里查找，查到就new Command(word1, word2)，查不到就new Command(null, word2)，命令合法性是在Parser里判定的，Game只接收结果。
* Command：纯数据对象，两个字段，命令词和第二个单词，都只有getter，没有setter，isUnknown()看命令词是否为null，hasSecondWord()看第二个单词是否为null。
* CommandWords：用静态数组存了九个命令词，isCommand()遍历比对，showAll()进行打印。
* Room：一个描述字符串、一个HashMap和一个List<Item>，setExit()往映射里放“方向 → 房间”，getExit()按方向取，addItem()、getItem()、removeItem()管理房间物品，getLongDescription()把房间描述、出口列表和物品清单拼成一段文字返回，房间没有物品时不输出物品行。
* Item：纯数据对象，三个字段name、description、weight，构造时赋值，只提供getter。weight用于背包负重判断。
* Player：持有物品列表items 和负重上限 maxWeight，canTake() 先遍历背包累加已有重量，再加上待取物品重量与上限比较，未超限才允许放入，判断逻辑集中在该方法内，Game不再重复计算。
* CommandHandler：只有一个方法execute(Command)，返回boolean表示是否结束游戏。Game内部的runHelp、runGo等方法签名与之完全一致，因此可以用this::runHelp这样的方法引用直接注册进handlers映射，不用为每个命令单独写实现类。

3. 类之间的关系
* Main创建Game然后启动，Game创建Parser，用createRooms()把5个房间建出来用setExit()连上，currentRoom记录玩家的位置。
* Parser里有CommandWords用来判断命令合不合法，还有Scanner负责读键盘，最后生成Command对象交给Game。
* Command是中间产物，Parser创建，Game使用后舍弃。
* Room的exits里存的是其他Room，房间指向房间的自关联。
* Game通过Map把命令名映射到CommandHandler，方法引用是接口的实现方式之一，Game只依赖execute这一约定，不依赖具体的命令实现。

## 三、代码标注
1. 标注范围
* 初始工程的6个源文件全部完成javadoc标注，后续扩充新增的Item、Player两个类与CommandHandler接口，在编写时即按同一规范标注，另外新增了package-info.java 补充包级注释，现共10个源文件。
* Game原本已有注释，其余5个，Command、Main、CommandWords、Room、Parser原先没有任何注释，从零开始添加。

2. 标注层次
* 类注释：说明该类职责、与哪些类协作、创建与使用方式，并标注@author与@version。
* 字段注释：说明该字段保存什么内容，特别是可能为null的字段需说明null的含义。
* 方法注释：说明方法功能与边界情况，有参数补@param，有返回值补@return。
* 除public方法外，带业务逻辑的private方法同样标注，例如Room.getExitString()，该方法需遍历映射拼接字符串，不注明不易理解。

3. 标注过程中发现的问题
* Parser类注释中出现提示符 “> ”，直接写入会破坏javadoc生成的HTML，需转义为&gt;。

4. 验证方式
* 每个文件修改后均执行编译，javac无报错、无警告。
* 编译后运行程序，依次执行go south、help、go north、quit，输出与修改前完全一致。
* 注释不应改变程序行为，若行为发生变化，说明代码被误改。


## 四、功能改进与扩充
* 修改之前先对照代码梳理了一遍可改进之处，一共有五处，第一是processCommand()用if-else链分派命令，新增命令必须改主控类，第二是Room.exits声明为HashMap而非Map，依赖具体实现，第三是CommandWords.showAll()直接打印，把输出格式写死在数据类里，第四是Parser中切词用的Scanner未关闭，第五是命令词以字面量分散在数组和equals判断两处。

1. 重构命令分派结构
* 原processCommand()内是三个if/else if分支，现改为在initHandlers()中把“命令名 → 处理逻辑”逐条登记进Map<String, CommandHandler>handlers，processCommand()只做一次查表，取到处理逻辑就调用execute()，取不到就提示未知命令。
* 处理逻辑本身是Game的私有方法，借助方法引用满足CommandHandler接口。
* 新增命令只需在initHandlers()中增加一行，processCommand()的方法体不再变动。
* 九个命令词统一登记在 CommandWords 的数组中，命令词表只在这一处集中维护。

2. 功能扩充一：房间物品与look命令
* Room 增加List<Item> items字段与addItem、getItem、removeItem方法，getLongDescription() 在描述与出口之外追加一行物品清单，房间为空时不输出该行。
* 新增look命令，随时重新打印当前房间的完整描述，解决了原先进入房间后无法再查看环境的问题。
* 房间内布置了五件物品，分别是notice（1）、book（2）、mug（1）、computer（5）、key（1），总重10，用于演示负重上限。

3. 功能扩充二：back命令
* Game增加previousRoom字段，每次go成功移动前先把当前房间存入，back命令把currentRoom恢复为previousRoom并把previousRoom置空，因此只能回退一步，不能连续往返。

4. 功能扩充三：Player类与take/drop/items 命令
* 新增Player类管理玩家背包，负重上限设为 8，canTake()用“<=”判定，恰好等于上限时仍可取，超出才拒绝。
* take从当前房间移除物品并放入背包，drop反向操作，items列出背包内容与当前负重。
* 之所以把判断放在Player而不是Game，是为了让能否拿走这一规则只有一个实现处，测试时可以直接针对Player编写用例。

5. 功能扩充四：examine命令
* 按名称查看物品的详细描述，先查背包，找不到再查当前房间，与items只列名称形成层次区分。

## 五、单元测试
1. 测试框架与组织
* 使用JUnit 5，以 junit-platform-console-standalone 单文件版在命令行运行。
* 测试源码放在"test/cn/edu/whut/sept/zuul/"，与src目录结构平行，包名相同，便于直接访问被测类的公开方法。
* 一共三个测试类、十六个用例：
    * RoomTest：用例数为7，包括出口的设置与读取、未知方向返回null、重复设置覆盖旧值、物品的增删查、空房间不输出物品行、描述中包含物品名
    * PlayerTest：用例数为6，包括新玩家背包为空、限内可取、超限不可取、恰好等于上限可取、丢弃物品、丢弃不存在的物品返回null
    * CommandTest：用例数为3，包括双词命令的解析、未知命令的isUnknown()、只有命令词时hasSecondWord() 为false

2. 边界用例的选取
* PlayerTest中的恰好等于上限可取是针对canTake()的边界专门设计的，测试中直接构造new Player(10)，先放入两个各重4的物品，再取重量为2的物品，此时总重正好10（游戏运行时Game给玩家传入的上限是8，与测试中的10互不影响），若实现写成“<”而非 “<=”，该用例会失败，而普通用例（背包很空、严重超重）都发现不了这个问题，这说明边界值应当单独设一个用例，不能靠相似的用例顺带覆盖。

3. 运行方式与结果
* 先将src与test分别编译到out与out-test，编译时把junit的jar加入classpath，再用“java -jar junit-platform-console-standalone-1.9.3.jar --class-path "out;out-test" --select-package cn.edu.whut.sept.zuul”运行。
* 结果为16个用例全部通过，0失败、0跳过，耗时66毫秒。

4. 测试之外的验证
* 单元测试只覆盖类的行为，命令之间的配合仍然需要验证，重构后（当时还没有编写CommandTest）曾出现secondWord判空写反、把“!=”误写为“==”的问题，编译完全通过，但运行时go north提示“Go where?”、quit提示“Quit what?”，程序功能实质已失效。
* 这一问题当时由实际运行发现而非测试发现，后来补写的CommandTest已经覆盖了hasSecondWord()，说明编译通过不等于功能正确，改动后仍应跑一遍完整交互流程。

## 六、总结
本次实践在一个规模不大的样例工程上完整走了一遍“读懂—标注—分析—改进—验证”的流程。

我最直接的体会是，读懂代码比写代码更花时间，初始工程只有六个类，但Game里createRooms()用二十多行硬编码了房间之间的连接，必须对照着在纸上画出房间图，才能确认东南西北的对应关系没有理解错，标注javadoc的过程实际上就是逐行读代码的过程，凡是写不出注释的地方，往往就是没真正看懂的地方。

其次是重构的有利之处在下一次修改时才显现，把 if-else 链换成映射表之后，processCommand() 从十几行缩到六七行，但真正的重要性不在行数，而在于后续增加back、take、drop等命令时，改动只发生在新方法内部和initHandlers()的一行登记上，原有分支逻辑一行没动，如果仍是if-else链，每加一个命令都要在一长串分支里找插入位置，风险随分支数量上升。

然后就是测试的价值集中在边界上，十六个用例里真正能拦住实现错误的是“恰好等于上限”这一个，其余用例主要是防止后续改动破坏既有行为，而那次secondWord判空写反的问题出现在还没有编写CommandTest的时候，当时没有单元测试可以依靠，只能在实际运行游戏时发现，后来补写的CommandTest里也专门保留了只有命令词、没有第二个单词的用例，由此得到的结论是，编译通过、单元测试通过、手工运行通过，三者互相不可替代。

不足之处也很清楚，Room与Player的物品操作目前靠字符串名称匹配，重名时只能取到第一个，Game类仍偏大，房间构造与命令分派混在一起，若继续扩充应把房间地图抽成独立的数据配置，这些问题在本次规模下不影响使用，但属于已知的隐患问题。
