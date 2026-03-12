<script setup lang="ts">
import { onMounted } from 'vue'
import AddBookForm from '@/components/AddBookForm.vue'
import BookTable from '@/components/BookTable.vue'
import TopBar from '@/components/TopBar.vue'
import TransactionCard from '@/components/TransactionCard.vue'
import { libraryStore } from '@/stores/libraryStore'

onMounted(async () => {
  await libraryStore.actions.loadBooks()
})
</script>

<template>
  <div class="page-shell" data-testid="app-shell">
    <TopBar
      :total-books="libraryStore.getters.totalBooks.value"
      :borrowed-books="libraryStore.getters.borrowedBooks.value"
    />

    <main class="page-content">
      <section class="hero-grid">
        <TransactionCard />
        <AddBookForm />
      </section>

      <BookTable />
    </main>
  </div>
</template>
