// 飲料店點餐管理系統 SDD 範例
// 對應規格：訊息格式一節；每條 AC 都用它判斷成功或拒絕

// 類別：OrderResult（一次操作的結果）
// 意義：新增、取消、查詢都可能成功或被拒絕，拒絕時還要說明原因。
// 作用：把「成功與否、要顯示的訊息」兩件事包成一個物件回傳。
//       呼叫端（Main、AcceptanceCheck）可以直接檢查 isSuccess()。
//       查詢時訊息就是整段要顯示的內容（每筆訂單一行，用換行分開）。
public class OrderResult {
    // success：true 代表動作成功，false 代表被拒絕。被拒絕時系統資料完全不變（R5）。
    private final boolean success;
    // message：要顯示的文字，例如「拒絕：數量錯誤」。
    private final String message;

    // 建構子：一次給齊兩項資料。
    public OrderResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // isSuccess：回傳動作是否成功。
    public boolean isSuccess() {
        return success;
    }

    // getMessage：回傳要顯示的訊息。
    public String getMessage() {
        return message;
    }
}
