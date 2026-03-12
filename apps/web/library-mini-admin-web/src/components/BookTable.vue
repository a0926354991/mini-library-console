<script setup lang="ts">
import { libraryStore } from '@/stores/libraryStore'

function statusLabel(status: 'AVAILABLE' | 'BORROWED'): string {
  return status === 'AVAILABLE' ? '可借' : '已借出'
}

async function returnBook(recordId: string | null): Promise<void> {
  if (recordId === null) {
    return
  }

  await libraryStore.actions.returnBook(recordId)
}
</script>

<template>
  <section class="table-panel" data-testid="book-table-section">
    <div class="panel-header">
      <div>
        <p class="eyebrow">Current Shelf</p>
        <h2>館藏列表</h2>
      </div>
      <p v-if="libraryStore.state.isLoading" data-testid="books-loading">載入中...</p>
    </div>

    <p
      v-if="libraryStore.state.returnFeedback"
      :class="[
        'feedback',
        libraryStore.state.returnFeedback.type === 'success' ? 'feedback-success' : 'feedback-error',
      ]"
      data-testid="return-feedback"
    >
      {{ libraryStore.state.returnFeedback.message }}
    </p>

    <p
      v-if="libraryStore.state.globalErrorMessage"
      class="feedback feedback-error"
      data-testid="global-error"
    >
      {{ libraryStore.state.globalErrorMessage }}
    </p>

    <div class="table-shell">
      <table data-testid="book-table">
        <thead>
          <tr>
            <th>書名</th>
            <th>作者</th>
            <th>狀態</th>
            <th>可借 / 總數</th>
            <th>借閱人</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="bookItem in libraryStore.state.books"
            :key="bookItem.bookId"
            :data-testid="`book-row-${bookItem.bookId}`"
          >
            <td :data-testid="`book-title-${bookItem.bookId}`">{{ bookItem.title }}</td>
            <td>{{ bookItem.author }}</td>
            <td>
              <span
                :class="[
                  'status-pill',
                  bookItem.status === 'AVAILABLE' ? 'status-available' : 'status-borrowed',
                ]"
              >
                {{ statusLabel(bookItem.status) }}
              </span>
            </td>
            <td :data-testid="`book-copies-${bookItem.bookId}`">
              {{ bookItem.availableCopies }} / {{ bookItem.totalCopies }}
            </td>
            <td :data-testid="`book-borrower-${bookItem.bookId}`">
              {{ bookItem.borrowerName ?? '待借出' }}
            </td>
            <td>
              <button
                class="secondary-button"
                :data-testid="`return-button-${bookItem.bookId}`"
                :disabled="bookItem.activeBorrowRecordId === null"
                type="button"
                @click="returnBook(bookItem.activeBorrowRecordId)"
              >
                歸還
              </button>
            </td>
          </tr>
          <tr v-if="libraryStore.state.books.length === 0">
            <td colspan="6" class="empty-state" data-testid="empty-books">
              目前尚無館藏，請先新增書籍。
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<style scoped>
.table-panel {
  margin-top: 1.5rem;
  padding: 1.5rem;
  border-radius: 1.5rem;
  background: rgba(255, 252, 247, 0.96);
  border: 1px solid rgba(138, 90, 68, 0.14);
  box-shadow: 0 18px 40px rgba(58, 38, 27, 0.06);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: center;
}

.eyebrow {
  margin: 0;
  color: #9a7e63;
  font-size: 0.78rem;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

h2 {
  margin: 0.15rem 0 0;
  color: #35261e;
}

.feedback {
  margin: 1rem 0 0;
  padding: 0.85rem 1rem;
  border-radius: 0.95rem;
  font-weight: 600;
}

.feedback-success {
  background: rgba(201, 230, 213, 0.85);
  color: #20553a;
}

.feedback-error {
  background: rgba(245, 212, 212, 0.88);
  color: #8f2d2d;
}

.table-shell {
  margin-top: 1rem;
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 1rem 0.85rem;
  text-align: left;
  border-bottom: 1px solid rgba(138, 90, 68, 0.12);
}

th {
  color: #7f6a55;
  font-size: 0.8rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  padding: 0.35rem 0.75rem;
  border-radius: 999px;
  font-size: 0.8rem;
  font-weight: 700;
}

.status-available {
  background: rgba(215, 234, 220, 0.9);
  color: #20553a;
}

.status-borrowed {
  background: rgba(232, 220, 194, 0.92);
  color: #7a4f23;
}

.secondary-button {
  border: 0;
  border-radius: 999px;
  padding: 0.65rem 1rem;
  font: inherit;
  font-weight: 700;
  color: #fff7f0;
  background: linear-gradient(135deg, #466b62, #28423d);
  cursor: pointer;
}

.secondary-button:disabled {
  cursor: not-allowed;
  opacity: 0.45;
}

.empty-state {
  text-align: center;
  color: #6a584a;
}
</style>
