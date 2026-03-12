<script setup lang="ts">
defineProps<{
  totalBooks: number
  borrowedBooks: number
}>()
</script>

<template>
  <header class="top-bar" data-testid="top-bar">
    <div class="brand-block">
      <div class="brand-mark">LM</div>
      <div>
        <p class="brand-label">Library Mini Admin</p>
        <h1>共享書櫃管理台</h1>
      </div>
    </div>

    <div class="headline-copy">
      <p>單頁完成建檔、借書、還書與館藏追蹤</p>
    </div>

    <div class="summary-panel" data-testid="top-summary">
      <div>
        <span>館藏</span>
        <strong>{{ totalBooks }}</strong>
      </div>
      <div>
        <span>借出中</span>
        <strong>{{ borrowedBooks }}</strong>
      </div>
    </div>
  </header>
</template>

<style scoped>
.top-bar {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 1fr) auto;
  gap: 1rem;
  align-items: center;
  padding: 1.25rem 1.5rem;
  background: rgba(248, 244, 233, 0.92);
  border-bottom: 1px solid rgba(112, 79, 43, 0.16);
  backdrop-filter: blur(10px);
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 0.875rem;
}

.brand-mark {
  width: 3rem;
  height: 3rem;
  border-radius: 1rem;
  display: grid;
  place-items: center;
  color: #fffaf2;
  font-weight: 700;
  background: linear-gradient(135deg, #8a5a44, #5f3b2d);
}

.brand-label {
  margin: 0;
  font-size: 0.75rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #7f6a55;
}

h1 {
  margin: 0.15rem 0 0;
  font-size: 1.4rem;
  color: #35261e;
}

.headline-copy p {
  margin: 0;
  color: #6a584a;
}

.summary-panel {
  display: flex;
  gap: 1rem;
  padding: 0.875rem 1rem;
  border-radius: 1rem;
  background: #fffaf2;
  border: 1px solid rgba(138, 90, 68, 0.18);
}

.summary-panel div {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.summary-panel span {
  font-size: 0.75rem;
  color: #7f6a55;
}

.summary-panel strong {
  font-size: 1.25rem;
  color: #35261e;
}

@media (max-width: 900px) {
  .top-bar {
    grid-template-columns: 1fr;
  }
}
</style>
