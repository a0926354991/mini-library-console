const errorCodeMessageMap: Record<string, string> = {
  A0001: '借出失敗：庫存不足',
  A0002: '輸入資料不符合規則',
  A0003: '歸還失敗：借閱紀錄不存在或不可歸還',
  A0000: '請求錯誤，請檢查輸入',
  B0000: '系統錯誤，請稍後再試',
  C0000: '外部服務錯誤，請稍後再試',
}

export function mapErrorCodeToMessage(code: string, fallbackMessage: string): string {
  return errorCodeMessageMap[code] ?? fallbackMessage
}
