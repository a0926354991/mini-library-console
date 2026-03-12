const errorMessageMap: Record<string, string> = {
  A0001: '請確認所有必填欄位都已正確輸入。',
  A0002: '此書目前沒有可借庫存。',
  A0003: '找不到指定書籍，請重新整理後再試。',
  A0004: '找不到可歸還的借閱紀錄。',
  B0000: '系統忙碌中，請稍後再試。',
}

export function mapBusinessErrorMessage(code: string, fallbackMessage: string): string {
  return errorMessageMap[code] ?? fallbackMessage
}
