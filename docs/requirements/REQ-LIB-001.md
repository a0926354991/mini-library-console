# REQ-LIB-001 小型圖書櫃管理需求分析

## 文件資訊

- 需求文件 ID：REQ-LIB-001
- 來源情境：SCN-LIB-001
- UI 設計來源：`docs/figma/library-mini-admin-console/README.md`、`docs/figma/library-mini-admin-console/src/app/App.tsx`

## 1) 需求摘要

本需求針對共享書櫃的最小可用管理系統，提供書籍建立、借出、歸還與館藏狀態查詢。系統需支援管理員在單一頁面完成上述操作，並以業務錯誤碼回傳所有 API 結果。前端畫面需對齊 `library-mini-admin-console` Figma 匯出參考，維持頂部資訊列、左側交易卡、右側新增書籍卡與下方館藏清單的版型結構。

## 2) Functional Requirements (FR)

- FR-001 書籍建立：管理員可輸入書名、作者與庫存數量建立新書；成功後館藏清單需立即出現該書。
- FR-002 館藏查詢：系統需提供館藏列表，顯示書名、作者、總庫存、可借數量、借閱狀態與目前借閱人資訊。
- FR-003 借書：管理員可在館藏列表或借閱區對可借書籍執行借出，輸入借閱人姓名後系統需建立借閱紀錄並扣減可借數量。
- FR-004 還書：管理員可對已借出的借閱紀錄執行歸還，系統需完成借閱紀錄關閉並恢復可借數量。
- FR-005 業務錯誤碼：新增、借出、歸還、查詢 API 必須以業務錯誤碼回傳結果，前端不得僅依 HTTP status 判斷成功或失敗。
- FR-006 UI 對齊：前端首頁需維持與 `docs/figma/library-mini-admin-console/src/app/App.tsx` 一致的三區塊資訊架構，至少包含頂部品牌列、交易卡片、書籍新增卡片與館藏表格，且不得破壞既有或新增的 `data-testid` 定位。
- FR-007 快捷操作：館藏列表每列需提供明確的借出與歸還操作入口，並可串接對應表單或直接完成動作。

## 3) Non-Functional Requirements (NFR)

- NFR-001 本地可執行：系統需可在本機以 API `http://localhost:8080` 與 Web `http://localhost:5173` 啟動，不依賴外部雲端服務。
- NFR-002 可測試性：前端關鍵互動元件與結果區塊需提供穩定 `data-testid`，供 Playwright E2E 使用。
- NFR-003 穩定回應：所有 API 回傳格式需一致，至少包含 `code`、`message`、`data`。
- NFR-004 簡化架構：MVP 階段可使用單體應用與記憶體資料保存方式，但需在文件中標示後續持久化擴充點。
- NFR-005 錯誤顯示：前端需將後端業務錯誤碼映射為使用者可理解的提示，不得直接顯示未映射的原始錯誤。

## 4) Acceptance Criteria (AC, Given/When/Then)

- AC-001 新增書籍成功
  - Given 管理員位於首頁且系統中尚無書名為 `Clean Code` 的館藏
  - When 管理員在新增書籍卡輸入書名 `Clean Code`、作者 `Robert C. Martin`、庫存 `3` 並送出
  - Then 系統應回傳業務碼 `00000`，且館藏列表出現 `Clean Code`、可借數量 `3`、狀態為 `可借`

- AC-002 借書成功
  - Given 館藏列表中 `Clean Code` 的可借數量為 `3`
  - When 管理員對 `Clean Code` 執行借出並輸入借閱人 `Samson`
  - Then 系統應回傳業務碼 `00000`，館藏列表中 `Clean Code` 可借數量變為 `2`，狀態更新為 `已借出`，並顯示借閱人 `Samson`

- AC-003 歸還成功
  - Given `Clean Code` 目前有一筆借閱人為 `Samson` 的未歸還紀錄
  - When 管理員對該借閱紀錄執行歸還
  - Then 系統應回傳業務碼 `00000`，館藏列表中 `Clean Code` 可借數量恢復為 `3`，狀態更新為 `可借`

- AC-004 借書失敗
  - Given 館藏列表中某書籍可借數量為 `0`
  - When 管理員嘗試再次借出該書
  - Then 系統應回傳客戶端錯誤業務碼 `A0002`，前端顯示已無可借庫存的映射提示

- AC-005 UI 對齊驗證
  - Given 前端首頁依據 `docs/figma/library-mini-admin-console/src/app/App.tsx` 實作
  - When QA 開啟首頁
  - Then 頁面應可見頂部品牌列、借還書交易卡、新增書籍卡與館藏表格四個主區塊，且 QA 可透過 `data-testid` 成功定位這些區塊

## 錯誤碼（業務層）

| Code | 類型 | 說明 |
| --- | --- | --- |
| 00000 | Success | 請求成功 |
| A0001 | Client Error | 欄位驗證失敗 |
| A0002 | Client Error | 書籍已無可借庫存 |
| A0003 | Client Error | 找不到指定書籍 |
| A0004 | Client Error | 找不到未歸還借閱紀錄 |
| B0000 | System Error | 系統內部錯誤 |

## UI → API 對照表

| UI 區塊 / 動作 | API ID | 方法與路徑 | 說明 |
| --- | --- | --- | --- |
| 首頁初始載入 / 館藏列表 | library-books-001 | `GET /api/books` | 取得館藏與借閱狀態清單 |
| 新增書籍卡送出 | library-books-002 | `POST /api/books` | 建立新書與初始庫存 |
| 館藏列表借出 / 借閱卡送出 | library-borrow-records-001 | `POST /api/books/{bookId}/borrow-records` | 對指定書籍建立借閱紀錄 |
| 館藏列表歸還 | library-borrow-records-002 | `PATCH /api/borrow-records/{recordId}/return` | 歸還未結束借閱紀錄 |

## 5) 風險與待確認事項

- 待確認：情境未要求登入或多管理員權限，本版假設為單一管理員操作介面。
- 待確認：是否需要支援同一本書多筆同時未歸還借閱紀錄查詢；MVP 先以每次借閱建立獨立紀錄處理。
- 風險：MVP 使用記憶體保存資料，服務重啟後資料會清空；若需保留資料，需於後續版本導入持久化儲存。
