// 飲料店點餐管理系統 SDD 範例（組員 C）
// 對應規格：訂單資料；R3（金額）、R6（狀態）；AC-2.1、AC-2.3、AC-3.1、AC-3.2

// 類別：Order（一筆訂單，實作 Cancellable 介面）
// 意義：「誰、訂了哪種飲料、幾杯、單價多少、金額多少、目前狀態」合起來就是一筆訂單。
// 作用：新增成功時由 OrderSystem 建立；取消時只改狀態，不刪除，所以取消後仍能查詢（R6）。
//       單價在建立時就記下來，之後菜單怎麼變都不影響這筆訂單。
//       toLine 負責把訂單排成一行顯示的格式。

public class Order implements Cancellable {
    // orderId：訂單編號，例如 "O-01"。建立後不會改變，所以加上 final。
    private final String orderId;
    // customerName：顧客姓名，例如「王小明」。
    private final String customerName;
    // drink：訂購的飲料。型態是 Drink，所以茶類、奶茶類都能放進來（多型）。
    private final Drink drink;
    // quantity：杯數，一定大於 0（R3）。OrderSystem 在建立訂單前已檢查過。
    private final int quantity;
    // unitPrice：建立訂單當下的單價（元／杯）。
    private final int unitPrice;
    // amount：訂單金額 = 單價 × 杯數。用 long，因為 int 乘法在杯數很大時會溢位。
    private final long amount;
    // cancelled：true 代表已取消，false 代表有效。新訂單一開始一定是 false。
    private boolean cancelled;

    // 建構子：建立一筆有效訂單，並立刻算出金額。
    // 例：紅茶 30 元、1 杯 → amount = 30；珍珠奶茶 60 元、2 杯 → amount = 120。
    public Order(String orderId, String customerName, Drink drink, int quantity) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.drink = drink;
        this.quantity = quantity;
        this.unitPrice = drink.getUnitPrice();
        // 先把單價轉成 long 再相乘，乘法才不會在 int 範圍溢位。
        this.amount = (long) unitPrice * quantity;
        this.cancelled = false;
    }

    // getOrderId：回傳訂單編號。OrderSystem 用它判斷編號是否重複、找出要取消或查詢的訂單。
    public String getOrderId() {
        return orderId;
    }

    // getCustomerName：回傳顧客姓名。OrderSystem 用它做「依顧客查詢」。
    public String getCustomerName() {
        return customerName;
    }

    // getAmount：回傳訂單金額。新增成功的訊息「成功：O-01，金額 30 元」用它。
    public long getAmount() {
        return amount;
    }

    // isActive：回傳這筆訂單是不是「有效」。實作自 Cancellable。
    @Override
    public boolean isActive() {
        return !cancelled;
    }

    // cancel：把訂單改成已取消。實作自 Cancellable。只有有效訂單能取消（R6）：
    // 成功改變狀態回傳 true；本來就已取消則什麼都不改，回傳 false，OrderSystem 據此回報「已取消」。
    @Override
    public boolean cancel() {
        if (cancelled) {
            return false;
        }
        cancelled = true;
        return true;
    }

    // getStatus：回傳狀態文字，「有效」或「已取消」。實作自 Cancellable。
    @Override
    public String getStatus() {
        if (cancelled) {
            return "已取消";
        }
        return "有效";
    }

    // toLine：把訂單排成規格規定的一行格式。
    // 例：「O-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 有效」
    public String toLine() {
        return orderId + " | " + customerName + " | " + drink.getId() + " | " + drink.getName()
                + " | " + quantity + "杯 | " + unitPrice + "元/杯 | " + amount + "元 | " + getStatus();
    }
}
