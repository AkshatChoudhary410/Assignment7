package src.main.java.com.chefswar;

import src.main.java.com.chefswar.core.SystemController;

public class Main {
    public static void main(String[] args) {
        SystemController controller = new SystemController();
        controller.seedDemoData();
        controller.run();
    }
}