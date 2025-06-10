<template>
  <div class="search-bar">
    <input
        type="text"
        placeholder="Zoek op kandidaat..."
        v-model="query"
        @input="emitQuery"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'

const emit = defineEmits(['search'])
const query = ref('')

const emitQuery = () => {
  emit('search', query.value)
}
</script>

<style scoped>
.search-bar {
  margin: 1rem 0;
  text-align: center;
}

.search-bar input {
  padding: 0.5rem 1rem;
  font-size: 1rem;
  width: 80%;
  max-width: 400px;
  border-radius: 6px;
  border: 2px solid #27374D;
}
</style>
