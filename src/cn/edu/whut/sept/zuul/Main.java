package cn.edu.whut.sept.zuul;

/**
 * 文本冒险游戏的程序入口。
 */
public class Main {
    /** 创建入口对象。游戏由静态方法 {@link #main(String[])} 启动。 */
    public Main() {
    }


    /**
     * 创建游戏对象并启动游戏循环。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
