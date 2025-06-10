<template>
  <div class="search-bar">
    <input
        type="text"
        class="search-input"
        placeholder="Zoek op kandidaat…"
        v-model="query"
        @input="$emit('search', query)"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
const query = ref('')
</script>
