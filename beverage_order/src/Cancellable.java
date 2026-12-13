// 飲料店點餐管理系統 SDD 範例
// 對應規格：R6（只有有效訂單可取消；取消後不可再次取消或恢復）；AC-2.1、AC-2.3

// 介面：Cancellable（可取消的項目）
// 意義：凡是可以被取消的東西，都要能回答「你現在還有效嗎」「請取消你」「你目前是什麼狀態」。
// 作用：它只規定「要回答哪些問題」，不放任何資料或程式碼，所以用介面，不用抽象類別。
//       目前只有 Order 實作它。
public interface Cancellable {
    // isActive：回傳目前是否有效。有效才可以取消。
    boolean isActive();

    // cancel：嘗試取消。成功改變狀態回傳 true；本來就已取消則不改變，回傳 false。
    boolean cancel();

    // getStatus：回傳狀態文字，「有效」或「已取消」。
    String getStatus();
}
