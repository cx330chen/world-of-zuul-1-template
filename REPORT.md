# 软件工程实践一 · World of Zuul

在原版校园探险游戏的基础上，重构命令分派，增加房间物品、多步回退和限重背包。最终版本支持 8 个命令，24 个自动化测试全部通过。

## 一、开发记录

在[个人仓库](https://github.com/cx330chen/world-of-zuul-1-template)中按功能分 7 次开发。各阶段的代码和测试可通过提交记录查看。

| 次数 | 主要工作 | 版本记录 |
|---|---|---|
| 1 | 运行原版、分析类关系、绘制 UML、补充 Javadoc | [eee2712](https://github.com/cx330chen/world-of-zuul-1-template/commit/eee27123d514d9f5b501d6f9def39cdd79c177a5) |
| 2 | 集中注册命令，引入 Maven 和 JUnit 5 | [c5cbe0f](https://github.com/cx330chen/world-of-zuul-1-template/commit/c5cbe0f541b45635d01753e82d64d1d4321381a7) |
| 3 | 验证命令解析和原有游戏流程，建立 6 个测试 | [7e4bcde](https://github.com/cx330chen/world-of-zuul-1-template/commit/7e4bcde3ba231146aae22dfb7da694e8024a2dcf) |
| 4 | 实现房间物品和 `look`，累计 9 个测试 | [be8d360](https://github.com/cx330chen/world-of-zuul-1-template/commit/be8d36086e3c24a581186590529206acbd37b66a) |
| 5 | 实现多步 `back`，累计 13 个测试 | [c163759](https://github.com/cx330chen/world-of-zuul-1-template/commit/c163759573b8d1477097f51aca2e02b611d220c0) |
| 6 | 实现背包、负重和物品转移，累计 19 个测试 | [9150dfe](https://github.com/cx330chen/world-of-zuul-1-template/commit/9150dfeeb20033176f2a3b28d867c7442943fedf) |
| 7 | 补充 5 个边界与回归测试，检查 Javadoc，更新类图和报告 | 本次验收 |

## 二、原版工程结构

`Main` 启动 `Game`。游戏从大学主入口开始，向东到阶梯教室，向西到校园酒吧，向南到实验室，从实验室向东可到管理办公室。

原版 `Game` 持有当前房间并控制游戏循环。`Parser` 读取输入，借助 `CommandWords` 校验第一个词，把命令和可选参数封装为 `Command`。`Game` 根据命令执行 `help`、`go` 或 `quit`。每个 `Room` 按方向记录相邻房间。

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Room currentRoom
        +play() void
        -processCommand(Command command) boolean
        -goRoom(Command command) void
    }
    class Parser {
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String word) boolean
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class Room {
        -HashMap exits
        +getExit(String direction) Room
    }
    Main ..> Game : 创建
    Game --> Parser : 读取输入
    Game --> Room : 当前位置
    Game ..> Command : 处理
    Parser --> CommandWords : 校验
    Parser ..> Command : 创建
    Room --> Room : 出口
```

## 三、设计改进

原版每增加一个命令，都要同步修改 `CommandWords` 的数组和 `Game.processCommand()` 的条件分支。两处漏改一处，就可能出现命令无法识别或识别后无法执行的问题。

现在 `Game` 使用 `LinkedHashMap` 将命令名与处理方法配对。全部注册完成后，`Parser` 把命令名交给 `CommandWords` 按注册顺序保存，用于校验输入和展示帮助。以回退功能为例，注册代码只有一行：

```java
commandHandlers.put("back", this::goBack);
```

`processCommand()` 按名称查找处理方法。找不到时给出提示，找到后执行 `handler.execute(command)`。返回值决定是否退出游戏。后续增加的 5 个命令共用这段分派逻辑。

### 最终版本 UML 类图

图中保留主要职责和关联。`CommandHandler` 是 `Game` 的内部接口。玩家持有背包，每个房间也有自己的物品清单。

```mermaid
classDiagram
    class Game {
        -Map commandHandlers
        +play() void
        -processCommand(Command command) boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Command command) boolean
    }
    class Player {
        -Room currentRoom
        -Deque roomHistory
        -int capacityGrams
        +move(String direction) boolean
        +goBack() boolean
        +take(String name) TakeResult
        +drop(String name) boolean
        +dropAll() int
    }
    class Room {
        +getExit(String direction) Room
        +getItemDescription() String
    }
    class Inventory {
        ~find(String name) Item
        ~moveTo(Item item, Inventory target) void
        ~getWeightGrams() long
    }
    class Item {
        -String name
        -String description
        -int weightGrams
    }
    Main ..> Game : 启动
    Game --> Parser : 读取输入
    Parser --> CommandWords : 校验
    Parser ..> Command : 创建
    Game --> CommandHandler : 注册与分派
    CommandHandler ..> Command : 接收
    Game *-- Player : 本局玩家
    Player --> Room : 当前位置与历史
    Room --> Room : 出口
    Player *-- Inventory : 背包
    Room *-- Inventory : 房间物品
    Inventory "1" o-- "0..*" Item : 存放
```

## 四、三项功能扩充

| 功能 | 实现思路 | 验证方法 |
|---|---|---|
| 房间物品与观察 | `Item` 记录名称、描述和克数。`look` 显示位置、出口和物品，空房间显示 `Items: none`。 | 主入口有地图和钥匙，阶梯教室为空，实验室有电脑。 |
| 多步回退 | `Player` 使用 `ArrayDeque` 保存历史。只有移动成功才将原房间压栈，`back` 弹出最近一条记录。 | 从入口向南、向东，连续回退两次，依次到实验室和入口。再次回退提示历史为空。 |
| 限重背包 | `take` 先检查剩余容量，`drop` 放下一件，`drop all` 放下全部。`items` 分别列出房间和背包明细及总重量。 | 携带地图和钥匙时拾取电脑会超重。放下钥匙后再试，恰好达到 1850 克上限。 |

拾取、丢弃都在两份 `Inventory` 之间转移同一个物品对象。回退只改变玩家位置，已经放下的物品会留在原房间。

## 五、测试与验收

使用 JDK 23、Maven 3.9.11 和 JUnit 5.11.4，编译目标为 Java 11。在仓库根目录先执行测试，再启动游戏。

```powershell
mvn clean test
java -cp target/classes cn.edu.whut.sept.zuul.Main
```

### 自动化测试

| 测试类 | 类型 | 主要覆盖场景 | 通过数 |
|---|---|---|---:|
| [ParserTest](test/cn/edu/whut/sept/zuul/ParserTest.java) | 单元测试 | 注册命令、空输入、方向参数、连续输入与空白符 | 4/4 |
| [PlayerTest](test/cn/edu/whut/sept/zuul/PlayerTest.java) | 单元测试 | 满载、超重一克、同名物品、回退后改道、重量累加溢出边界 | 5/5 |
| [GameTest](test/cn/edu/whut/sept/zuul/GameTest.java) | 游戏流程回归测试 | 8 个命令、异常输入、跨房间取回物品、不同局之间的状态隔离 | 15/15 |

```text
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 游戏入口验收

从新游戏开始，按表中顺序逐条输入。前后两次拾取电脑验证了同一个负重边界的两侧。

| 输入顺序 | 实际结果 |
|---|---|
| `help` → `look` | 显示 8 个命令，入口有 50 克地图和 20 克钥匙。 |
| `take map` → `take key` → `go south` → `take laptop` → `items` | 预计负重 1870 克，超过上限。电脑留在实验室，背包仍为 70 克。 |
| `drop key` → `take laptop` → `items` | 电脑拾取成功。背包重 1850 克，实验室剩下 20 克的钥匙。 |
| `go east` → `back` → `back` → `drop all` → `items` | 从办公室经实验室回到主入口，放下地图和电脑，背包归零。 |
| `go south` → `look` → `quit` | 实验室仍有钥匙，游戏正常退出。 |

## 六、实践总结

命令由一处注册后，解析、帮助和执行就能共用同一组命令名。将位置和历史记录移到 `Player` 后，可以直接测试移动和负重规则，再通过控制台脚本验证多个命令组合时的行为。项目用 Javadoc 标注包、类、方法及关键状态，使用 `.gitignore` 排除编译产物和本地开发环境配置。