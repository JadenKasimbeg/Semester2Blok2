<template>
  <input
      type="text"
      v-model="searchQuery"
      @input="$emit('update:search', searchQuery)"
      placeholder="Zoek op kandidaat..."
      class="search-input"
  />
</template>

<script setup>
import { ref } from 'vue';

const searchQuery = ref('');

</script>

<style scoped>
.search-input {
  width: 100%;
  padding: 0.5rem;
  margin-bottom: 1rem;
  font-size: 1rem;
  border: 2px solid #27374D;
  border-radius: 5px;
}
</style>
