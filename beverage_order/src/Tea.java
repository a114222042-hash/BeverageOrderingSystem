// 飲料店點餐管理系統 SDD 範例（組員 B）
// 對應規格：菜單的「茶類」（T-01 紅茶、T-02 綠茶）；AC-1.1

// 類別：Tea（茶類飲料，Drink 的子類別）
// 意義：不加奶的茶，例如紅茶、綠茶。
// 作用：編號、名稱、單價都繼承自 Drink，這裡只需要回答「我是哪一類」。

public class Tea extends Drink {
    // 建構子：把編號、名稱、單價交給父類別 Drink 保存。
    public Tea(String id, String name, int unitPrice) {
        super(id, name, unitPrice);
    }

    // getCategoryName：茶類飲料的類別名稱固定是「茶類」。覆寫自 Drink。
    @Override
    public String getCategoryName() {
        return "茶類";
    }
}
