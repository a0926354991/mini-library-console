<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getBooks, getLoans, patchLoansReturn, postBooks, postLoans } from '@/api/libraryApi'
import { mapErrorCodeToMessage } from '@/constants/errorMessages'
import type { GetBooksItemDTO, GetLoansItemDTO } from '@/api/types'

const titleInput = ref('')
const authorInput = ref('')
const totalQuantityInput = ref(1)
const books = ref<GetBooksItemDTO[]>([])
const loans = ref<GetLoansItemDTO[]>([])
const borrowerNameByBookId = ref<Record<number, string>>({})
const isSubmitting = ref(false)
const notificationMessage = ref('')
const notificationType = ref<'success' | 'error'>('success')

const hasBooks = computed(() => books.value.length > 0)
const hasLoans = computed(() => loans.value.length > 0)

function setNotification(code: string, message: string) {
  if (code === '00000') {
    notificationType.value = 'success'
    notificationMessage.value = message || '操作成功'
    return
  }

  notificationType.value = 'error'
  notificationMessage.value = mapErrorCodeToMessage(code, message)
}

async function loadBooks() {
  const response = await getBooks({ page: 1, pageSize: 50 })
  if (response.code !== '00000' || response.data === null) {
    setNotification(response.code, response.message)
    return
  }

  books.value = response.data.items
}

async function loadLoans() {
  const response = await getLoans({ page: 1, pageSize: 50 })
  if (response.code !== '00000' || response.data === null) {
    setNotification(response.code, response.message)
    return
  }

  loans.value = response.data.items
}

async function refreshAllData() {
  await Promise.all([loadBooks(), loadLoans()])
}

function resetAddBookForm() {
  titleInput.value = ''
  authorInput.value = ''
  totalQuantityInput.value = 1
}

async function submitAddBook() {
  if (isSubmitting.value) {
    return
  }

  isSubmitting.value = true
  const response = await postBooks({
    title: titleInput.value,
    author: authorInput.value,
    totalQuantity: totalQuantityInput.value,
  })
  isSubmitting.value = false

  if (response.code !== '00000') {
    setNotification(response.code, response.message)
    return
  }

  setNotification(response.code, '書籍新增成功')
  resetAddBookForm()
  await refreshAllData()
}

async function submitBorrowBook(bookId: number) {
  if (isSubmitting.value) {
    return
  }

  const borrowerName = (borrowerNameByBookId.value[bookId] ?? '').trim()
  if (borrowerName.length === 0) {
    setNotification('A0002', '借閱人姓名不可空白')
    return
  }

  isSubmitting.value = true
  const response = await postLoans({
    bookId,
    borrowerName,
  })
  isSubmitting.value = false

  if (response.code !== '00000') {
    setNotification(response.code, response.message)
    return
  }

  borrowerNameByBookId.value[bookId] = ''
  setNotification(response.code, '借出成功')
  await refreshAllData()
}

async function submitReturnBook(loanId: number) {
  if (isSubmitting.value) {
    return
  }

  isSubmitting.value = true
  const response = await patchLoansReturn(loanId)
  isSubmitting.value = false

  if (response.code !== '00000') {
    setNotification(response.code, response.message)
    return
  }

  setNotification(response.code, '歸還成功')
  await refreshAllData()
}

onMounted(async () => {
  await refreshAllData()
})
</script>

<template>
  <main class="page-root" data-testid="library-page">
    <header class="top-bar" data-testid="top-bar">
      <h1 data-testid="page-title">Library Mini Admin Console</h1>
      <p data-testid="page-subtitle">書籍新增、借出與歸還管理</p>
    </header>

    <section class="panel" data-testid="add-book-form">
      <h2>新增書籍</h2>
      <div class="form-grid">
        <label>
          書名
          <input
            data-testid="input-title"
            v-model="titleInput"
            type="text"
            maxlength="200"
            placeholder="例如：Clean Code"
          />
        </label>

        <label>
          作者
          <input
            data-testid="input-author"
            v-model="authorInput"
            type="text"
            maxlength="120"
            placeholder="例如：Robert C. Martin"
          />
        </label>

        <label>
          庫存
          <input
            data-testid="input-total-quantity"
            v-model.number="totalQuantityInput"
            type="number"
            min="1"
          />
        </label>

        <button data-testid="submit-add-book" class="primary-button" @click="submitAddBook">
          新增書籍
        </button>
      </div>
    </section>

    <section
      class="notification"
      :class="notificationType"
      data-testid="notification-message"
      v-if="notificationMessage"
    >
      {{ notificationMessage }}
    </section>

    <section class="panel" data-testid="books-table">
      <h2>書籍清單</h2>
      <p class="empty-hint" v-if="!hasBooks">目前尚無書籍</p>
      <table v-else>
        <thead>
          <tr>
            <th>書名</th>
            <th>作者</th>
            <th>可借 / 總數</th>
            <th>狀態</th>
            <th>借出</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in books" :key="book.bookId" :data-testid="`book-row-${book.bookId}`">
            <td>{{ book.title }}</td>
            <td>{{ book.author }}</td>
            <td :data-testid="`book-available-${book.bookId}`">
              {{ book.availableQuantity }} / {{ book.totalQuantity }}
            </td>
            <td :data-testid="`book-status-${book.bookId}`">
              {{ book.status === 'BORROWED_OUT' ? '已借出' : '可借' }}
            </td>
            <td>
              <div class="borrow-box">
                <input
                  :data-testid="`borrower-input-${book.bookId}`"
                  v-model="borrowerNameByBookId[book.bookId]"
                  type="text"
                  maxlength="60"
                  placeholder="借閱人姓名"
                />
                <button
                  :data-testid="`borrow-button-${book.bookId}`"
                  class="secondary-button"
                  :disabled="book.availableQuantity <= 0"
                  @click="submitBorrowBook(book.bookId)"
                >
                  借出
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="panel" data-testid="loans-table">
      <h2>借閱紀錄</h2>
      <p class="empty-hint" v-if="!hasLoans">目前尚無借閱紀錄</p>
      <table v-else>
        <thead>
          <tr>
            <th>書名</th>
            <th>借閱人</th>
            <th>狀態</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="loan in loans" :key="loan.loanId" :data-testid="`loan-row-${loan.loanId}`">
            <td>{{ loan.bookTitle }}</td>
            <td>{{ loan.borrowerName }}</td>
            <td :data-testid="`loan-status-${loan.loanId}`">
              {{ loan.loanStatus === 'BORROWED' ? '借閱中' : '已歸還' }}
            </td>
            <td>
              <button
                :data-testid="`return-button-${loan.loanId}`"
                class="secondary-button"
                :disabled="loan.loanStatus !== 'BORROWED'"
                @click="submitReturnBook(loan.loanId)"
              >
                歸還
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>

<style scoped>
.page-root {
  max-width: 1080px;
  margin: 0 auto;
  padding: 24px 16px 40px;
  font-family: 'Avenir Next', 'Segoe UI', sans-serif;
  color: #1f2937;
}

.top-bar h1 {
  margin: 0;
  font-size: 32px;
}

.top-bar p {
  margin: 8px 0 24px;
  color: #4b5563;
}

.panel {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.form-grid {
  display: grid;
  gap: 12px;
}

label {
  display: grid;
  gap: 6px;
  font-size: 14px;
}

input {
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 14px;
}

.primary-button,
.secondary-button {
  border: none;
  border-radius: 8px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
}

.primary-button {
  width: 140px;
  background: #0ea5e9;
  color: #ffffff;
}

.secondary-button {
  background: #111827;
  color: #ffffff;
}

.secondary-button:disabled {
  background: #9ca3af;
  cursor: not-allowed;
}

.notification {
  border-radius: 8px;
  padding: 10px 12px;
  margin-bottom: 12px;
}

.notification.success {
  background: #dcfce7;
  color: #166534;
}

.notification.error {
  background: #fee2e2;
  color: #991b1b;
}

.borrow-box {
  display: grid;
  gap: 8px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  border-bottom: 1px solid #e5e7eb;
  padding: 10px 8px;
  text-align: left;
  font-size: 14px;
}

.empty-hint {
  margin: 0;
  color: #6b7280;
}

@media (max-width: 768px) {
  table,
  thead,
  tbody,
  th,
  td,
  tr {
    display: block;
  }

  thead {
    display: none;
  }

  tr {
    margin-bottom: 12px;
    border: 1px solid #e5e7eb;
    border-radius: 8px;
    padding: 8px;
  }

  td {
    border: none;
    padding: 6px 4px;
  }
}
</style>
