<script setup lang="ts">
import { reactive } from 'vue'
import { libraryStore } from '@/stores/libraryStore'

const formState = reactive({
  title: '',
  author: '',
  totalCopies: 1,
})

async function submitForm(): Promise<void> {
  await libraryStore.actions.addBook({
    title: formState.title,
    author: formState.author,
    totalCopies: formState.totalCopies,
  })

  if (libraryStore.state.addBookFeedback?.type === 'success') {
    formState.title = ''
    formState.author = ''
    formState.totalCopies = 1
  }
}
</script>

<template>
  <section class="panel" data-testid="add-book-card">
    <div class="panel-header">
      <p class="eyebrow">Collection Intake</p>
      <h2>新增書籍</h2>
    </div>

    <form class="panel-form" data-testid="add-book-form" @submit.prevent="submitForm">
      <label>
        <span>書名</span>
        <input
          v-model.trim="formState.title"
          data-testid="add-book-title-input"
          type="text"
          required
          placeholder="例如 Clean Code"
        />
      </label>

      <label>
        <span>作者</span>
        <input
          v-model.trim="formState.author"
          data-testid="add-book-author-input"
          type="text"
          required
          placeholder="例如 Robert C. Martin"
        />
      </label>

      <label>
        <span>庫存數量</span>
        <input
          v-model.number="formState.totalCopies"
          data-testid="add-book-copies-input"
          type="number"
          min="1"
          required
        />
      </label>

      <p
        v-if="libraryStore.state.addBookFeedback"
        :class="[
          'feedback',
          libraryStore.state.addBookFeedback.type === 'success' ? 'feedback-success' : 'feedback-error',
        ]"
        data-testid="add-book-feedback"
      >
        {{ libraryStore.state.addBookFeedback.message }}
      </p>

      <button
        class="primary-button"
        data-testid="add-book-submit-button"
        type="submit"
      >
        新增到館藏
      </button>
    </form>
  </section>
</template>

<style scoped>
.panel {
  padding: 1.5rem;
  border-radius: 1.5rem;
  background: linear-gradient(180deg, rgba(255, 250, 242, 0.96), rgba(248, 240, 228, 0.96));
  border: 1px solid rgba(138, 90, 68, 0.16);
  box-shadow: 0 18px 40px rgba(58, 38, 27, 0.08);
}

.panel-header h2 {
  margin: 0.15rem 0 0;
  color: #35261e;
}

.eyebrow {
  margin: 0;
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

input {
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
  background: linear-gradient(135deg, #8a5a44, #5f3b2d);
  cursor: pointer;
}
</style>
