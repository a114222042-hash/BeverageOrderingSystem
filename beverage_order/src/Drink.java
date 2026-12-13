// 飲料店點餐管理系統 SDD 範例（組員 A）
// 對應規格：spec.md 規則 R1（只可訂購菜單內的飲料）；AC-1.1、AC-1.2

// 類別：Drink（飲料的共同父類別，抽象類別）
// 意義：菜單上每一種飲料都有編號、名稱和單價，例如 T-01 紅茶 30 元。
// 作用：把三項共同資料寫在這裡一次；每種飲料屬於哪個「類別」（茶類、奶茶類）不同，
//       所以 getCategoryName 宣告成抽象方法，交給子類別 Tea、MilkTea 各自回答。
//       OrderSystem 只認得 Drink，不必知道手上拿的是紅茶還是珍珠奶茶，這就是多型。
public abstract class Drink {
    // id：飲料編號，例如 "T-01"。建立後不會改變，所以加上 final。
    private final String id;
    // name：飲料名稱，例如「紅茶」。
    private final String name;
    // unitPrice：單價，單位是新臺幣元／杯。
    private final int unitPrice;

    // 建構子：建立一種飲料，記下編號、名稱與單價。
    public Drink(String id, String name, int unitPrice) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
    }

    // getId：回傳飲料編號。OrderSystem 用它比對顧客要訂的編號。
    public String getId() {
        return id;
    }

    // getName：回傳飲料名稱，查詢輸出用。
    public String getName() {
        return name;
    }

    // getUnitPrice：回傳每杯單價。
    public int getUnitPrice() {
        return unitPrice;
    }

    // getCategoryName：回傳飲料類別的中文名稱，例如「茶類」。每個子類別回傳自己的名稱（覆寫）。
    public abstract String getCategoryName();
}
