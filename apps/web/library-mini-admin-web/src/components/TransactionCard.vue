<script setup lang="ts">
import { computed, reactive } from 'vue'
import { libraryStore } from '@/stores/libraryStore'

const formState = reactive({
  bookId: '',
  borrowerName: '',
})

const availableBooks = computed(() =>
  libraryStore.state.books.filter((bookItem) => bookItem.availableCopies > 0),
)

async function submitBorrow(): Promise<void> {
  await libraryStore.actions.borrowBook(formState.bookId, formState.borrowerName)

  if (libraryStore.state.borrowFeedback?.type === 'success') {
    formState.bookId = ''
    formState.borrowerName = ''
  }
}
</script>

<template>
  <section class="panel" data-testid="transaction-card">
    <div class="panel-header">
      <p class="eyebrow">Borrow Flow</p>
      <h2>借還書交易卡</h2>
      <p class="support-copy">從這裡快速完成借閱；歸還可在下方館藏表格直接執行。</p>
    </div>

    <form class="panel-form" data-testid="borrow-form" @submit.prevent="submitBorrow">
      <label>
        <span>選擇書籍</span>
        <select v-model="formState.bookId" data-testid="borrow-book-select" required>
          <option disabled value="">請選擇要借出的書籍</option>
          <option
            v-for="bookItem in availableBooks"
            :key="bookItem.bookId"
            :value="bookItem.bookId"
          >
            {{ bookItem.title }} / 可借 {{ bookItem.availableCopies }}
          </option>
        </select>
      </label>

      <label>
        <span>借閱人姓名</span>
        <input
          v-model.trim="formState.borrowerName"
          data-testid="borrower-name-input"
          type="text"
          required
          placeholder="例如 Samson"
        />
      </label>

      <p
        v-if="libraryStore.state.borrowFeedback"
        :class="[
          'feedback',
          libraryStore.state.borrowFeedback.type === 'success' ? 'feedback-success' : 'feedback-error',
        ]"
        data-testid="borrow-feedback"
      >
        {{ libraryStore.state.borrowFeedback.message }}
      </p>

      <button class="primary-button" data-testid="borrow-submit-button" type="submit">
        確認借出
      </button>
    </form>
  </section>
</template>

<style scoped>
.panel {
  padding: 1.5rem;
  border-radius: 1.5rem;
  background: linear-gradient(180deg, rgba(255, 248, 239, 0.98), rgba(240, 231, 218, 0.95));
  border: 1px solid rgba(138, 90, 68, 0.16);
  box-shadow: 0 18px 40px rgba(58, 38, 27, 0.08);
}

.panel-header h2 {
  margin: 0.15rem 0 0.35rem;
  color: #35261e;
}

.support-copy,
.eyebrow {
  margin: 0;
}

.support-copy {
  color: #6a584a;
}

.eyebrow {
  color: #9a7e63;
  font-size: 0.78rem;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.panel-form {
  display: grid;
  gap: 1rem;
  margin-top: 1rem;
}

label {
  display: grid;
  gap: 0.45rem;
  color: #5e4b3f;
  font-weight: 600;
}

input,
select {
  width: 100%;
  padding: 0.9rem 1rem;
  border-radius: 0.95rem;
  border: 1px solid rgba(138, 90, 68, 0.22);
  background: rgba(255, 255, 255, 0.9);
  font: inherit;
}

.feedback {
  margin: 0;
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

.primary-button {
  border: 0;
  border-radius: 999px;
  padding: 0.95rem 1.2rem;
  font: inherit;
  font-weight: 700;
  color: #fff7f0;
  background: linear-gradient(135deg, #466b62, #28423d);
  cursor: pointer;
}
</style>
