# 软件工程实践一报告

## 原版运行验证

- 开发环境为 Windows PowerShell，使用 JDK 23.0.2。
- 使用 `javac` 编译原版源码，通过 `cn.edu.whut.sept.zuul.Main` 启动游戏。
- 游戏从大学主入口外开始，可向东、南、西三个方向移动。
- 输入 `help`，游戏列出 `go`、`quit` 和 `help`。
- 输入 `go south`，从大学主入口外进入计算机实验室。
- 输入 `go east`，从实验室进入计算机管理办公室。
- 输入 `go north`，游戏提示 `There is no door!`。
- 输入 `quit`，游戏显示告别信息并返回 PowerShell。

## 原版工程结构

`Main` 负责启动游戏。`Game` 创建地图、保存当前房间并运行游戏循环。
`Parser` 读取输入并生成 `Command`，使用 `CommandWords` 判断命令是否合法。
`Room` 保存房间描述，并通过方向和相邻房间建立出口关系。

```mermaid
classDiagram
    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : 当前房间
    Parser --> CommandWords : 校验命令
    Parser ..> Command : 生成
    Room --> Room : 通过出口关联
```

## 三天开发计划

| 日期 | 任务 | 当天验证 |
|---|---|---|
| 第 1 天 | 运行原版、分析类结构、绘制 UML、补充 JavaDoc | 原版命令可运行，报告能在 GitHub 上显示 |
| 第 2 天 | 重构命令分派、添加回归测试 | 原有命令行为通过测试 |
| 第 3 天 | 实现房间物品与观察、多步回退、限重背包 | 新旧功能通过测试，报告记录实际结果 |
