// 飲料店點餐管理系統 SDD 範例
// 對應規格：US-1 新增訂單（組員 A）、US-2 取消訂單（組員 B）、US-3 查詢訂單（組員 C）；規則 R1～R5

import java.util.ArrayList;

// 類別：OrderSystem（點餐櫃台）
// 意義：整個系統的櫃台，管理「菜單上有哪些飲料」與「目前有哪些訂單」。
// 作用：提供新增、取消、查詢三個功能，並負責檢查規格裡的每一條規則。
//       它只透過 Drink 這個型態處理飲料，所以以後新增飲料種類時，這個類別不必修改。
public class OrderSystem {
    // menu：菜單。建立系統時放入四種飲料。
    private final ArrayList<Drink> menu = new ArrayList<>();
    // orders：全部訂單（有效與已取消都在這裡），依建立順序排列。
    private final ArrayList<Order> orders = new ArrayList<>();

    // 建構子：建立初始菜單（四種飲料），此時沒有任何訂單。
    public OrderSystem() {
        menu.add(new Tea("T-01", "紅茶", 30));
        menu.add(new Tea("T-02", "綠茶", 30));
        menu.add(new MilkTea("M-01", "珍珠奶茶", 60));
        menu.add(new MilkTea("M-02", "鮮奶茶", 65));
    }

    // addDrink：把一種飲料加進菜單。參數型態是 Drink，所以任何 Drink 的子類別都能傳進來。
    public void addDrink(Drink drink) {
        menu.add(drink);
    }

    // getMenuSize：回傳菜單上有幾種飲料。驗收檢查用它確認「被拒絕時菜單沒有改變」。
    public int getMenuSize() {
        return menu.size();
    }

    // getOrderCount：回傳目前訂單總筆數（含已取消）。驗收檢查用它確認「被拒絕時沒有新增訂單」。
    public int getOrderCount() {
        return orders.size();
    }

    // clean：處理文字輸入。null 當成空字串，其餘去掉前後空白。
    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }

    // indexOfDrink：用編號找飲料在菜單裡的位置。找到回傳索引，找不到回傳 -1。
    // 編號以完整文字比對，英文大小寫須一致，所以用 equals。
    private int indexOfDrink(String drinkId) {
        for (int i = 0; i < menu.size(); i++) {
            if (menu.get(i).getId().equals(drinkId)) {
                return i;
            }
        }
        return -1;
    }

    // indexOfOrder：用訂單編號找訂單在 orders 裡的位置。找到回傳索引，找不到回傳 -1。
    private int indexOfOrder(String orderId) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equals(orderId)) {
                return i;
            }
        }
        return -1;
    }

    // addOrder：新增一筆訂單（US-1）。
    // 規則 R4 規定一次只回報一個原因，依下列順序檢查，第一個不通過就拒絕並結束：
    //   1. 訂單編號空白 → 2. 顧客姓名空白 → 3. 訂單編號重複（含已取消）
    //   4. 飲料編號空白 → 5. 飲料不存在 → 6. 杯數不大於 0
    // 全部通過才建立 Order。被拒絕時不改變任何資料（R5）。
    public OrderResult addOrder(String orderId, String customerName, String drinkId, int quantity) {
        String id = clean(orderId);
        String name = clean(customerName);
        String drinkKey = clean(drinkId);

        if (id.isEmpty()) {
            return new OrderResult(false, "拒絕：訂單編號不可空白");
        }
        if (name.isEmpty()) {
            return new OrderResult(false, "拒絕：顧客姓名不可空白");
        }
        if (indexOfOrder(id) != -1) {
            return new OrderResult(false, "拒絕：訂單編號 " + id + " 已存在");
        }
        if (drinkKey.isEmpty()) {
            return new OrderResult(false, "拒絕：飲料編號不可空白");
        }
        int drinkIndex = indexOfDrink(drinkKey);
        if (drinkIndex == -1) {
            return new OrderResult(false, "拒絕：查無飲料 " + drinkKey);
        }
        if (quantity <= 0) {
            return new OrderResult(false, "拒絕：數量錯誤");
        }

        Order order = new Order(id, name, menu.get(drinkIndex), quantity);
        orders.add(order);
        return new OrderResult(true, "成功：" + id + "，金額 " + order.getAmount() + " 元");
    }

    // cancelOrder：取消一筆訂單（US-2）。依序檢查：訂單編號空白 → 訂單不存在 → 訂單已取消。
    // 取消只改狀態、不刪除（R6），所以訂單筆數不變、仍可查詢。
    public OrderResult cancelOrder(String orderId) {
        String id = clean(orderId);
        if (id.isEmpty()) {
            return new OrderResult(false, "拒絕：訂單編號不可空白");
        }
        int index = indexOfOrder(id);
        if (index == -1) {
            return new OrderResult(false, "拒絕：查無訂單 " + id);
        }
        Order order = orders.get(index);
        if (!order.cancel()) {
            return new OrderResult(false, "拒絕：訂單 " + id + " 已取消");
        }
        return new OrderResult(true, "成功：" + id + " 已取消");
    }

    // queryAll：查詢全部訂單（US-3），依建立順序，有效與已取消都列出。
    // 回傳的訊息一筆一行；沒有任何訂單時是「目前沒有訂單紀錄」。查詢不改變任何資料。
    public OrderResult queryAll() {
        if (orders.isEmpty()) {
            return new OrderResult(true, "目前沒有訂單紀錄");
        }
        ArrayList<Order> all = new ArrayList<>(orders);
        return new OrderResult(true, joinLines(all));
    }

    // queryOrder：查詢指定編號的訂單（US-3），最多一筆。編號空白或查無此單時拒絕。
    public OrderResult queryOrder(String orderId) {
        String id = clean(orderId);
        if (id.isEmpty()) {
            return new OrderResult(false, "拒絕：訂單編號不可空白");
        }
        int index = indexOfOrder(id);
        if (index == -1) {
            return new OrderResult(false, "拒絕：查無訂單 " + id);
        }
        return new OrderResult(true, orders.get(index).toLine());
    }

    // queryByCustomer：查詢某位顧客的全部訂單，依建立順序，含已取消。
    // 姓名空白時拒絕；這位顧客沒有訂單時回「<姓名> 目前沒有訂單紀錄」。
    public OrderResult queryByCustomer(String customerName) {
        String name = clean(customerName);
        if (name.isEmpty()) {
            return new OrderResult(false, "拒絕：顧客姓名不可空白");
        }
        ArrayList<Order> matched = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomerName().equals(name)) {
                matched.add(order);
            }
        }
        if (matched.isEmpty()) {
            return new OrderResult(true, name + " 目前沒有訂單紀錄");
        }
        return new OrderResult(true, joinLines(matched));
    }

    // printOrders（不帶參數）：印出全部訂單。
    public void printOrders() {
        System.out.println(queryAll().getMessage());
    }

    // printOrders（帶訂單編號）：和上一個方法同名、參數不同，這就是「過載」：
    // 呼叫端有沒有傳訂單編號，決定執行哪一個版本。只印這一筆訂單，或印拒絕訊息。
    public void printOrders(String orderId) {
        System.out.println(queryOrder(orderId).getMessage());
    }

    // printOrdersByCustomer：印出某位顧客的全部訂單，或印拒絕／查無資料的訊息。
    public void printOrdersByCustomer(String customerName) {
        System.out.println(queryByCustomer(customerName).getMessage());
    }

    // joinLines：把一串訂單轉成多行文字，每筆一行，用換行字元 "\n" 隔開，最後一行後面不加換行。
    private String joinLines(ArrayList<Order> list) {
        String text = "";
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                text = text + "\n";
            }
            text = text + list.get(i).toLine();
        }
        return text;
    }
}
