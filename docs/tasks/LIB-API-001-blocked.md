# LIB-API-001 Blocked

## Failure Reason

- QA Gate-5 未通過，且已達最大重試次數（2 次）。
- 最新失敗原因：
  - `apps/web/library-mini-admin-web/e2e/libraryMiniAdmin.spec.ts` 在歸還步驟以 `getByTestId(/^return-button-BOOK-/)` 取得多個元素，觸發 Playwright strict mode violation。

## Remediation Attempts Tried

1. 調整 Playwright config，允許使用既有服務並支援自訂 base URL，修復 sandbox 下 `webServer` 啟動失敗。
2. 以升權方式重新啟動 API/Web，排除 sandbox 對 port 與 browser 啟動的限制。
3. 修正前端 dev server 啟動命令，避免首頁 404。
4. 修正 API CORS，允許 `http://127.0.0.1:5173`。
5. 修正 E2E 新增/借書流程，使不同 browser 使用唯一書名並改成合法的 `selectOption` 寫法。

## Request For Human Intervention

- 請確認是否允許再做第 3 次 QA 腳本修正，或改為只驗證單一瀏覽器 / 單一 worker。
- 若允許繼續，建議將歸還步驟改為依新增書名所屬列精準定位對應的歸還按鈕。
