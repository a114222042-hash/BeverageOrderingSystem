// 飲料店點餐管理系統 SDD 範例（組員 C 整合）
// 對應規格：spec.md 第 3 節的全部驗收條件（AC）。每個 acX_Y 方法對應一條 AC（AC-2.3 → ac2_3）。

// 類別：AcceptanceCheck（驗收檢查程式）
// 意義：SDD 的最後一步是「對照規格驗收」。這支程式把 spec.md 的每一條 AC 寫成一段檢查，
//       執行後逐條印出 PASS 或 FAIL，最後印出通過幾條。
// 作用：改了程式之後，不是看「我改好了」，而是重新執行這支程式，看全部 AC 是否仍然 PASS。
//       只用 if 與 boolean 判斷，不需要任何測試工具：每條 AC 的「預期」寫成一個 true／false 條件。
// 注意：每條 AC 都建立一個全新的 OrderSystem，讓每條檢查互不影響。
//       被拒絕的 AC 還要比對「操作前後的快照」完全相同（規則 R5：資料不變）。
public class AcceptanceCheck {
    // passed、total：記錄目前通過幾條、總共檢查幾條。用 static 是因為整支程式只有一份統計。
    private static int passed = 0;
    private static int total = 0;

    // main：依規格順序執行每一條 AC 的檢查，最後印出總結。
    public static void main(String[] args) {
        System.out.println("=== 飲料店點餐管理系統 驗收檢查 ===");
        ac1_1();
        ac1_2();
        ac1_3();
        ac2_1();
        ac2_2();
        ac2_3();
        ac3_1();
        ac3_2();
        ac3_3();
        System.out.println("=== 通過 " + passed + " / " + total + " 條 ===");
    }

    // check：記錄一條 AC 的結果。condition 為 true 印 PASS，否則印 FAIL。
    // description 寫「這條 AC 在檢查什麼」，讓失敗時一眼就知道是哪一條規格沒做到。
    private static void check(String acId, String description, boolean condition) {
        total++;
        if (condition) {
            passed++;
            System.out.println("PASS " + acId + " " + description);
        } else {
            System.out.println("FAIL " + acId + " " + description);
        }
    }

    // snapshot：把系統目前的完整狀態拍成一段文字：菜單種數、訂單筆數、全部訂單內容（含順序與狀態）。
    // 操作前後各拍一次、比對相不相等，就能驗證「資料不變」。
    private static String snapshot(OrderSystem system) {
        return system.getMenuSize() + "#" + system.getOrderCount() + "#" + system.queryAll().getMessage();
    }

    // ---------- US-1 新增訂單 ----------

    // AC-1.1：成功新增茶類訂單。王小明新增 O-01，T-01 紅茶，1 杯 → 成功，金額 30 元。
    private static void ac1_1() {
        OrderSystem system = new OrderSystem();
        OrderResult result = system.addOrder("O-01", "王小明", "T-01", 1);
        check("AC-1.1", "新增茶類訂單成功、金額30元",
                result.isSuccess()
                        && result.getMessage().equals("成功：O-01，金額 30 元")
                        && system.getOrderCount() == 1
                        && system.queryOrder("O-01").getMessage()
                                .equals("O-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 有效"));
    }

    // AC-1.2：成功新增奶茶類訂單。李小華新增 O-02，M-01 珍珠奶茶，2 杯 → 成功，金額 120 元。
    private static void ac1_2() {
        OrderSystem system = new OrderSystem();
        OrderResult result = system.addOrder("O-02", "李小華", "M-01", 2);
        check("AC-1.2", "新增奶茶類訂單成功、金額120元",
                result.isSuccess()
                        && result.getMessage().equals("成功：O-02，金額 120 元")
                        && system.getOrderCount() == 1
                        && system.queryOrder("O-02").getMessage()
                                .equals("O-02 | 李小華 | M-01 | 珍珠奶茶 | 2杯 | 60元/杯 | 120元 | 有效"));
    }

    // AC-1.3：拒絕無效訂購需求。杯數為 0 → 拒絕「數量錯誤」，且資料不變。


    private static void ac1_3() {
        boolean zeroPassed = rejectAddOrder(
                new OrderSystem(), "O-01", "王小明", "T-01", 0,
                "拒絕：數量錯誤");

        boolean negativePassed = rejectAddOrder(
                new OrderSystem(), "O-01", "王小明", "T-01", -1,
                "拒絕：數量錯誤");

        boolean invalidDrinkPassed = rejectAddOrder(
                new OrderSystem(), "O-01", "王小明", "XX-99", 1,
                "拒絕：查無飲料 XX-99");

        OrderSystem system = new OrderSystem();
        OrderResult first = system.addOrder("O-01", "王小明", "T-01", 1);

        boolean duplicatePassed = first.isSuccess()
                && rejectAddOrder(
                system, "O-01", "王小明", "T-01", 1,
                "拒絕：訂單編號 O-01 已存在");

        boolean emptyIdPassed = rejectAddOrder(
                new OrderSystem(), "", "王小明", "T-01", 1,
                "拒絕：訂單編號不可空白");

        boolean emptyNamePassed = rejectAddOrder(
                new OrderSystem(), "O-01", "", "T-01", 1,
                "拒絕：顧客姓名不可空白");

        boolean emptyDrinkPassed = rejectAddOrder(
                new OrderSystem(), "O-01", "王小明", "", 1,
                "拒絕：飲料編號不可空白");

        check("AC-1.3", "七種無效訂購情況皆拒絕、資料不變",
                zeroPassed
                        && negativePassed
                        && invalidDrinkPassed
                        && duplicatePassed
                        && emptyIdPassed
                        && emptyNamePassed
                        && emptyDrinkPassed);
    }

    private static boolean rejectAddOrder(
            OrderSystem system, String id, String name,
            String drinkId, int quantity, String message) {

        String before = snapshot(system);
        OrderResult result = system.addOrder(id, name, drinkId, quantity);

        return !result.isSuccess()
                && result.getMessage().equals(message)
                && snapshot(system).equals(before);
    }


    // ---------- US-2 取消訂單 ----------

    // AC-2.1：成功取消指定訂單。O-01 有效 → 取消成功，狀態變已取消，金額與杯數保留，總筆數不變。
    private static void ac2_1() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-01", "王小明", "T-01", 1);
        OrderResult result = system.cancelOrder("O-01");
        check("AC-2.1", "取消成功、保留原資料、總筆數不變",
                result.isSuccess()
                        && result.getMessage().equals("成功：O-01 已取消")
                        && system.getOrderCount() == 1
                        && system.queryOrder("O-01").getMessage()
                                .equals("O-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 已取消"));
    }

    // AC-2.2：拒絕取消不存在的訂單。取消 XX-99 → 拒絕「查無訂單 XX-99」，O-01 仍有效，資料不變。
    private static void ac2_2() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-01", "王小明", "T-01", 1);
        String before = snapshot(system);
        OrderResult result = system.cancelOrder("XX-99");
        check("AC-2.2", "取消不存在的訂單時拒絕、資料不變",
                !result.isSuccess()
                        && result.getMessage().equals("拒絕：查無訂單 XX-99")
                        && snapshot(system).equals(before)
                        && system.queryOrder("O-01").getMessage().endsWith("有效"));
    }

    // AC-2.3：拒絕重複取消訂單。O-01 已取消，再取消一次 → 拒絕「訂單 O-01 已取消」，資料不變。
    private static void ac2_3() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-01", "王小明", "T-01", 1);
        system.cancelOrder("O-01");
        String before = snapshot(system);
        OrderResult result = system.cancelOrder("O-01");
        check("AC-2.3", "重複取消時拒絕、資料不變",
                !result.isSuccess()
                        && result.getMessage().equals("拒絕：訂單 O-01 已取消")
                        && snapshot(system).equals(before));
    }

    // ---------- US-3 查詢訂單 ----------

    // AC-3.1：先建 O-02，再建 O-01。取消後仍須按建立順序顯示兩筆訂單。
    private static void ac3_1() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-02", "李小華", "M-01", 2);
        system.addOrder("O-01", "王小明", "T-01", 1);
        system.cancelOrder("O-01");

        String before = snapshot(system);
        OrderResult result = system.queryAll();
        String expected = "O-02 | 李小華 | M-01 | 珍珠奶茶 | 2杯 | 60元/杯 | 120元 | 有效"
                + "\nO-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 已取消";

        check("AC-3.1", "依建立順序列出有效及已取消訂單，資料不變",
                result.isSuccess()
                        && result.getMessage().equals(expected)
                        && system.getOrderCount() == 2
                        && snapshot(system).equals(before));
    }

    // AC-3.2：分別查第一筆與第二筆，確認程式有依照指定編號選取訂單。
    private static void ac3_2() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-01", "王小明", "T-01", 1);
        system.addOrder("O-02", "李小華", "M-01", 2);
        String before = snapshot(system);

        OrderResult first = system.queryOrder("O-01");
        boolean firstOK = first.isSuccess()
                && first.getMessage().equals("O-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 有效")
                && snapshot(system).equals(before);

        OrderResult second = system.queryOrder("O-02");
        boolean secondOK = second.isSuccess()
                && second.getMessage().equals("O-02 | 李小華 | M-01 | 珍珠奶茶 | 2杯 | 60元/杯 | 120元 | 有效")
                && snapshot(system).equals(before);

        check("AC-3.2", "分別查詢 O-01、O-02，每次只顯示指定訂單，資料不變",
                firstOK && secondOK);
    }

    // AC-3.3：檢查查無訂單、依姓名查詢、顧客無訂單及空白姓名。
    private static void ac3_3() {
        OrderSystem system = new OrderSystem();
        system.addOrder("O-01", "王小明", "T-01", 1);
        system.addOrder("O-02", "李小華", "M-01", 2);
        system.addOrder("O-03", "王小明", "T-02", 2);
        system.cancelOrder("O-01");
        String before = snapshot(system);

        // 查不到指定編號時應拒絕。
        OrderResult missing = system.queryOrder("XX-99");
        boolean missingOK = !missing.isSuccess()
                && missing.getMessage().equals("拒絕：查無訂單 XX-99")
                && snapshot(system).equals(before);

        // 王小明有兩筆訂單。必須保留已取消的 O-01，且不能混入李小華的 O-02。
        OrderResult wang = system.queryByCustomer("王小明");
        String expected = "O-01 | 王小明 | T-01 | 紅茶 | 1杯 | 30元/杯 | 30元 | 已取消"
                + "\nO-03 | 王小明 | T-02 | 綠茶 | 2杯 | 30元/杯 | 60元 | 有效";
        boolean wangOK = wang.isSuccess()
                && wang.getMessage().equals(expected)
                && snapshot(system).equals(before);

        // 姓名有效但沒有訂單，查詢仍然成功。
        OrderResult chen = system.queryByCustomer("陳小美");
        boolean chenOK = chen.isSuccess()
                && chen.getMessage().equals("陳小美 目前沒有訂單紀錄")
                && snapshot(system).equals(before);

        // 空字串和只有空格的姓名都應拒絕。
        OrderResult empty = system.queryByCustomer("");
        boolean emptyOK = !empty.isSuccess()
                && empty.getMessage().equals("拒絕：顧客姓名不可空白")
                && snapshot(system).equals(before);

        OrderResult spaces = system.queryByCustomer("   ");
        boolean spacesOK = !spaces.isSuccess()
                && spaces.getMessage().equals("拒絕：顧客姓名不可空白")
                && snapshot(system).equals(before);

        check("AC-3.3", "查無編號、姓名篩選、無訂單及空白姓名，資料不變",
                system.getOrderCount() == 3 && missingOK && wangOK && chenOK && emptyOK && spacesOK);
    }
}
