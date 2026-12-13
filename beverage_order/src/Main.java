// 飲料店點餐管理系統 SDD 範例（組員 C 整合）
// 對應規格：US-1、US-2、US-3 的展示情境；成果展示時照這個劇本操作

public class Main {
    // main：依序執行劇本。每個動作印一行「動作說明 → 結果訊息」。
    public static void main(String[] args) {
        OrderSystem system = new OrderSystem();

        System.out.println("=== 飲料店點餐管理系統 展示情境 ===");
        show("王小明新增 O-01，T-01，1 杯", system.addOrder("O-01", "王小明", "T-01", 1));
        show("李小華新增 O-02，M-01，2 杯", system.addOrder("O-02", "李小華", "M-01", 2));
        show("王小明新增 O-03，T-01，0 杯", system.addOrder("O-03", "王小明", "T-01", 0));

        System.out.println();
        System.out.println("--- 全部訂單 ---");
        system.printOrders();

        System.out.println();
        show("取消 O-01", system.cancelOrder("O-01"));
        show("再次取消 O-01", system.cancelOrder("O-01"));
        show("取消 XX-99", system.cancelOrder("XX-99"));

        System.out.println();
        System.out.println("--- 查詢 O-01 ---");
        system.printOrders("O-01");

        System.out.println();
        System.out.println("--- 查詢 XX-99 ---");
        system.printOrders("XX-99");

        System.out.println();
        System.out.println("--- 查詢王小明 ---");
        system.printOrdersByCustomer("王小明");
    }

    // show：印出一行「動作說明 → 系統回覆的訊息」。
    private static void show(String action, OrderResult result) {
        System.out.println(action + " → " + result.getMessage());
    }
}
