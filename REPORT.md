# 软件工程实践一实验报告

## 一、项目简介

World of Zuul是一款基于Java语言开发的文本探险游戏。
玩家通过控制台输入命令，在不同房间之间移动和探索。

本次实践主要围绕原有工程进行代码分析、规范标注、
软件设计改进、功能扩充及单元测试，
并使用Git和GitHub进行项目版本管理。

- 开发语言：Java
- 开发环境：IntelliJ IDEA、JDK 23
- 构建工具：Maven
- 测试框架：JUnit 5
- 版本管理：Git、GitHub
- 个人仓库：https://github.com/cx330chen/world-of-zuul-1-template

## 二、项目开发计划

采用分阶段开发、分次提交的方式进行项目管理，
每完成一项独立的开发任务后进行版本提交和远程同步。

| 提交次数 | 开发内容 | 提交类型 | 完成情况 |
|---|---|---|---|
| 第1次 | 原版工程分析、UML类图绘制、JavaDoc注释 | docs | 已完成 |
| 第2次 | 重构命令处理机制、配置Maven环境 | refactor | 已完成 |
| 第3次 | 编写自动化测试用例、完善实验报告 | test | 已完成 |
| 第4次 | 实现房间物品管理及look命令 | feat | 已完成 |
| 第5次 | 实现多步回退back命令 | feat | 已完成 |
| 第6次 | 实现玩家背包、负重管理及物品操作 | feat | 开发完成 |
| 第7次 | 完善功能测试、更新UML类图及最终报告 | test/docs | 待完成 |

## 三、原版工程结构分析

### 3.1 原版功能

原版游戏包含五个房间，分别为大学主入口、阶梯教室、
校园酒吧、计算机实验室和计算机管理办公室。

游戏支持以下基本命令：

| 命令 | 功能 |
|---|---|
| help | 显示帮助信息 |
| go | 向指定方向移动 |
| quit | 退出游戏 |

### 3.2 核心类及其职责

| 类名 | 主要职责 |
|---|---|
| Main | 程序入口，创建并启动游戏 |
| Game | 初始化地图、控制游戏流程、执行玩家命令 |
| Room | 保存房间描述及出口关系 |
| Parser | 读取并解析玩家输入 |
| Command | 封装命令词及命令参数 |
| CommandWords | 管理合法命令并进行命令校验 |

### 3.3 原版工程UML类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -processCommand(Command command) boolean
        -printHelp() void
        -goRoom(Command command) void
        -quit(Command command) boolean
    }

    class Room {
        -String description
        -HashMap exits
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getShortDescription() String
        +getLongDescription() String
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -String[] validCommands
        +isCommand(String word) boolean
        +showAll() void
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : 当前房间
    Game ..> Command : 执行命令
    Parser --> CommandWords : 校验命令
    Parser ..> Command : 生成命令
    Room --> Room : 出口关联
```

### 3.4 游戏运行逻辑

Main类创建Game对象并启动游戏，Game类完成地图初始化后，
通过Parser读取玩家输入并生成Command对象。

Parser调用CommandWords判断命令是否合法，
Game根据解析结果执行相应操作，
通过Room获取目标房间并完成移动，
直到玩家输入有效的退出命令。

## 四、代码规范与注释

参照JavaDoc规范，对原版工程中的源代码进行标注。

主要完成以下工作：

- 使用package-info.java添加软件包说明。
- 为各个类添加功能及职责说明。
- 为构造方法和主要方法添加功能注释。
- 使用@param和@return说明参数及返回值。
- 对关键业务逻辑添加必要的行内注释。
- 统一代码命名及缩进规范。

通过规范代码注释，提高代码的可读性和可维护性。

## 五、软件设计改进

### 5.1 原有设计缺陷

原版Game类中的processCommand()方法通过多个
if-else分支判断并执行玩家命令，
同时CommandWords类单独使用数组维护合法命令。

该设计存在以下问题：

1. 每增加一个命令都需要修改原有判断逻辑。
2. 随着命令数量增加，代码复杂度不断提高。
3. 命令名称需要在多处维护，容易产生遗漏。
4. Parser直接依赖控制台输入，自动化测试较为困难。

### 5.2 改进方案

采用命令注册表与函数式接口相结合的方式进行重构。

- 定义CommandHandler接口，统一命令执行方式。
- 使用LinkedHashMap保存命令名称与处理方法的映射关系。
- 使用Lambda表达式和方法引用注册命令。
- 使用LinkedHashSet管理合法命令集合。
- 通过构造方法向Parser注入输入读取器，提高可测试性。

### 5.3 核心代码实现

建立命令注册表：

```java
private final Map<String, CommandHandler> commandHandlers =
        new LinkedHashMap<>();
```

注册游戏命令：

```java
commandHandlers.put("go", command -> {
    goRoom(command);
    return false;
});

commandHandlers.put("quit", this::quit);

commandHandlers.put("help", command -> {
    printHelp();
    return false;
});

parser = new Parser(commandHandlers.keySet());
```

重构命令处理方法：

```java
private boolean processCommand(Command command)
{
    CommandHandler handler =
            commandHandlers.get(command.getCommandWord());

    if (handler == null) {
        System.out.println("I don't know what you mean...");
        return false;
    }

    return handler.execute(command);
}
```

### 5.4 改进效果

| 对比项目 | 重构前 | 重构后 |
|---|---|---|
| 命令分派 | 多个条件判断 | Map注册表查找 |
| 命令管理 | 字符串数组 | 集合管理 |
| 新增命令 | 修改判断分支及命令数组 | 注册新的命令处理方法 |
| 输入方式 | 依赖控制台 | 支持模拟输入 |
| 可扩展性 | 较低 | 得到改善 |

通过本次重构，简化了命令分派逻辑，
减少了新增命令时对已有代码的修改范围，
为后续功能扩充提供了基础。

## 六、软件测试

### 6.1 手动功能测试

对重构后的游戏进行功能回归测试。

| 编号 | 输入命令 | 实际结果 | 结论 |
|---|---|---|---|
| T01 | help | 正确显示命令列表 | 通过 |
| T02 | go south | 进入计算机实验室 | 通过 |
| T03 | go east | 进入管理办公室 | 通过 |
| T04 | go north | 提示没有出口 | 通过 |
| T05 | go | 提示缺少方向 | 通过 |
| T06 | abc | 提示未知命令 | 通过 |
| T07 | quit extra | 提示参数错误并继续运行 | 通过 |
| T08 | quit | 正常退出游戏 | 通过 |

### 6.2 自动化测试

使用Maven管理项目依赖，引入JUnit 5测试框架，
建立独立的test目录，编写两个测试类。

- ParserTest：通过模拟输入验证命令解析及注册机制。
- GameTest：通过重定向输入输出流验证游戏功能及异常处理。

| 编号 | 测试内容 | 预期结果 | 结果 |
|---|---|---|---|
| UT01 | 正常命令解析 | 正确识别命令及参数 | 通过 |
| UT02 | 命令注册机制 | 仅识别已注册命令 | 通过 |
| UT03 | 空白输入处理 | 判定为未知命令 | 通过 |
| GT01 | 帮助命令 | 显示已注册命令 | 通过 |
| GT02 | 房间移动 | 正确处理有效及无效移动 | 通过 |
| GT03 | 未知命令及退出处理 | 正确提示并控制游戏结束 | 通过 |

### 6.3 测试结果

执行测试命令：

```bash
mvn clean test
```

实际运行结果：

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 2.599 s
```

本阶段共完成8项手动功能测试和6项自动化测试，
所有测试均通过。

测试结果表明，在已覆盖的测试场景下，
命令解析、命令分派、房间移动及异常处理功能均正常运行。

## 七、项目版本管理

本项目通过Git和GitHub进行版本管理。

在开发过程中，根据不同功能划分开发任务，
每完成一个阶段的开发和验证后，
使用Git提交代码并同步至个人远程仓库。

主要采用以下提交规范：

| 提交类型 | 用途 |
|---|---|
| docs | 文档及代码注释 |
| refactor | 代码重构 |
| feat | 功能扩充 |
| test | 测试用例 |
| fix | 缺陷修复 |

通过.gitignore忽略out、target及IDE配置文件，
避免提交无关的编译产物。

项目的具体开发过程及代码变更记录可通过
GitHub仓库的Commits页面查看。

## 八、游戏功能扩充

### 8.1 房间物品管理与look命令（已完成）

#### 功能设计

新增Item类，用于表示游戏中的物品，
每个物品具有名称、描述和重量三个属性。

在Room类中使用ArrayList集合保存房间内的物品，
支持一个房间存放多个物品。

新增look命令，玩家可以查看当前房间的描述、
出口方向及所有物品信息。

#### 功能实现

- 新建Item类，实现物品信息的封装。
- 在Room类中增加items集合。
- 增加addItem()方法，实现物品添加。
- 增加getItemDescription()方法，实现物品信息展示。
- 在Game类中初始化房间物品并注册look命令。

通过复用之前建立的命令注册表，
新增look命令时无需修改processCommand()方法，
验证了命令处理机制的可扩展性。

#### 初始物品配置

| 房间 | 物品 | 描述 | 重量 |
|---|---|---|---|
| 大学主入口 | map | 校园地图 | 50g |
| 大学主入口 | key | 黄铜钥匙 | 20g |
| 计算机实验室 | laptop | 实验室电脑 | 1800g |

#### 功能测试

| 测试编号 | 测试内容 | 测试结果 |
|---|---|---|
| GT04 | 查看包含多个物品的房间 | 通过 |
| GT05 | 查看空房间 | 通过 |
| GT06 | 验证观察操作不改变玩家位置 | 通过 |

本次新增3个自动化测试用例，
累计执行9个测试用例，全部通过。

### 8.2 多步回退功能（已完成）

在 `Game` 中注册 `back` 命令，用 `ArrayDeque<Room>` 保存移动历史。
每次 `go` 确认出口有效后，先用 `push()` 保存当前房间，再进入目标房间。
执行 `back` 时，用 `pop()` 取出最近离开的房间，使玩家能沿原路逐步返回。

从主入口执行 `go south`、`go east` 到达管理办公室后，连续两次执行
`back`，依次返回实验室和主入口。用 `look` 验证位置时，先看到了电脑，
再看到了地图和钥匙。再次回退时，游戏提示 `No previous room.`。

| 编号 | 测试内容 | 结果 |
|---|---|---|
| GT07 | 连续回退两次后，历史记录耗尽 | 通过 |
| GT08 | 在起点回退时提示无历史记录，位置保持不变 | 通过 |
| GT09 | 无效方向和缺少方向的移动均不增加历史记录 | 通过 |
| GT10 | 输入 `back extra` 提示用法，位置和历史记录保持不变 | 通过 |

本次新增 4 个自动化测试。运行 `mvn clean test` 后，GameTest 的 10 个用例
和 ParserTest 的 3 个用例全部通过，失败、错误和跳过均为 0。

### 8.3 玩家背包与负重管理

`Player` 保存玩家姓名、当前房间、移动历史和背包。房间与背包共用
`Inventory` 管理物品，按物品实际重量求和。拾取时先检查剩余容量，
只有物品存在且总重量不超过 1850 克时，才将物品从房间移入背包。

| 命令 | 功能 |
|---|---|
| `take map` | 从当前房间拾取地图 |
| `drop key` | 将背包中的钥匙放在当前房间 |
| `drop all` | 将全部随身物品放在当前房间 |
| `items` | 显示房间与背包的物品明细、各自总重量和负重上限 |

在主入口拾取地图和钥匙后，负重为 70 克。进入实验室尝试拾取
1800 克的电脑，总重量将达到 1870 克。游戏提示超重，电脑仍在实验室。
放下 20 克的钥匙后再次拾取电脑，负重恰好为 1850 克，拾取成功。

| 编号 | 验证内容 | 结果 |
|---|---|---|
| UT04–UT06 | 满载与零重量物品、超重一克后重试、同名物品逐件转移 | 通过 |
| GT11–GT13 | 超重前后清单、回退后全部放下、错误输入与物品缺失 | 通过 |

新增 3 个玩家单元测试和 3 个游戏流程测试。执行 `mvn clean test`，
共 19 个用例全部通过，失败、错误和跳过均为 0。