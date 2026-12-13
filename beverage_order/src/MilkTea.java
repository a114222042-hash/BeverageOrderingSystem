// 飲料店點餐管理系統 SDD 範例（組員 B）
// 對應規格：菜單的「奶茶類」（M-01 珍珠奶茶、M-02 鮮奶茶）；AC-1.2

// 類別：MilkTea（奶茶類飲料，Drink 的子類別）
// 意義：加了奶的茶，例如珍珠奶茶、鮮奶茶。
// 作用：和 Tea 一樣只回答「我是哪一類」；差別只在回傳的類別名稱不同。

public class MilkTea extends Drink {
    // 建構子：把編號、名稱、單價交給父類別 Drink 保存。
    public MilkTea(String id, String name, int unitPrice) {
        super(id, name, unitPrice);
    }

    // getCategoryName：奶茶類飲料的類別名稱固定是「奶茶類」。覆寫自 Drink。
    @Override
    public String getCategoryName() {
        return "奶茶類";
    }
}
