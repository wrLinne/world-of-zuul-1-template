# 软件工程实践一 实验报告

> 姓名：林婉如　　学号：4002610044
> 仓库地址：https://github.com/wrLinne/world-of-zuul-1-template

## 一、样例工程概述

World-of-Zuul是一个在终端里运行的文本冒险游戏。
程序没有图形界面，启动后打印欢迎语，然后等待用户输入命令。
可用的命令只有三个：go用来朝某个方向走，help查看帮助，quit退出。

地图上一共 5 个房间：校门口（outside）、教室（theater）、酒吧（pub）、机房（lab）和机房办公室（office），房间之间按东南西北互相连接。走到没有出口的方向时会提示 "There is no door!"。

源码在“src/cn/edu/whut/sept/zuul/”下，共6个Java文件，有入口类、主控类、输入解析、命令数据对象，房间之间还构成了一个互相指向的图。

## 二、代码结构分析

1. UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        -createRooms()
        +play()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -quit(Command) boolean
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
        +isCommand(String) boolean
        +showAll()
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : currentRoom
    Parser --> CommandWords : 使用
    Parser ..> Command : 创建
    Game ..> Command : 执行
    Room --> Room : exits 关联
```

2. 各类的职责

* Main：只有main方法，new一个Game再调 play()。

* Game：字段有parser和currentRoom,构造方法里先调createRooms()把5个房间建出来并互相连接，再创建Parser，play()是一个while循环，反复读命令、执行命令，直到 processCommand()返回true后才退出。

* Parser：负责读输入，用Scanner读一整行，再用另一个Scanner把这一行切成最多两个单词，第一个单词在CommandWords里查找，查到就new Command(word1, word2)，查不到就 new Command(null, word2)，命令合法性是在Parser里判定的，Game只接收结果。

* Command：纯数据对象，两个字段，命令词和第二个单词，都只有getter，没有setter，isUnknown()看命令词是否为null，hasSecondWord()看第二个单词是否为null。

* CommandWords：用静态数组存了三个命令词，isCommand()遍历比对，showAll()进行打印。

* Room：一个描述字符串加一个HashMap，setExit()往映射里放“方向 → 房间”，getExit()按方向取，getLongDescription()把房间描述和出口列表拼成一段文字返回。

3. 类之间的关系

* Main创建Game然后启动，Game创建Parser，用createRooms()把5个房间建出来用setExit()连上，currentRoom记录玩家的位置。

* Parser里有CommandWords用来判断命令合不合法，还有Scanner负责读键盘，最后生成Command对象交给Game。

* Command是中间产物，Parser创建，Game使用后丢弃。

* Room的exits里存的是其他Room，房间指向房间的自关联。

## 三、代码标注

1. 标注范围

* 一共6个源文件，全部完成javadoc标注。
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

## 四、设计缺陷分析

1. Game.processCommand()使用if-else链分派命令

* 现状：该方法内为三个 if / else if，分别判断 help、go、quit。
* 问题：后续需新增 back、take、drop、items、look 等命令，分支将增至七八个；每新增一个命令都必须修改主控类，命令与处理逻辑分散在两个位置，修改时容易漏改或改错分支。
* 改进思路：改为“命令名 → 处理逻辑”的映射结构，新增命令只需在映射中增加一条，不再修改processCommand()的方法体，符合开闭原则。

2. Room.exits声明为HashMap而非Map

* 现状：字段类型为 HashMap<String, Room>。
* 问题：实际只使用 put、get、keySet，均为 Map 接口定义的方法，无需在字段类型中写死实现类。依赖具体实现，后续替换实现或在单元测试中注入替身对象时，必须修改字段声明。
* 改进思路：字段类型改为 Map<String, Room>，构造时仍以 HashMap 实例化，即面向接口编程。

3. CommandWords.showAll() 直接向标准输出打印

* 现状：该方法遍历命令词数组并直接调用 System.out.print。
* 问题：数据持有与结果输出集中在同一方法内，输出格式被该类固定，Game 若需调整提示格式（如增加前缀、改为每行一个）必须修改 CommandWords，与其“维护命令词表”的职责不符。
* 改进思路：showAll() 改为返回拼接好的字符串，由 Game 决定输出方式。

4. Parser.getCommand() 中的 Scanner 未关闭

* 现状：每读取一行输入即新建一个 Scanner 用于切分单词，使用后未调用 close()。
* 问题：对本规模程序无实际影响，但属于资源未释放，使用代码检查工具扫描时会提示该问题。
* 改进思路：切词后关闭该 Scanner；该类为局部对象，不影响标准输入的读取。

5. 命令词以字符串字面量分散定义

* 现状：“go”“help”“quit” 在 CommandWords 的数组中定义一次，又在 Game.processCommand() 的 equals 判断中各出现一次。
* 问题：修改命令名或新增命令时需同步修改两处，漏改一处会出现“命令能被识别但无法执行”的情况，且编译期不会报错。
* 改进思路：集中定义为 public static final 常量，使命令词只有唯一来源。

## 五、功能改进与扩充



计划实现的内容：

1. 重构命令分派结构。
2. 功能扩充三项：房间物品与 look 命令、back 命令、Player 类与 take/drop/items 命令。
3. 配套调整：Room.exits 改为 Map 接口、showAll() 返回字符串、命令词抽取为常量。

## 六、单元测试


## 七、总结


