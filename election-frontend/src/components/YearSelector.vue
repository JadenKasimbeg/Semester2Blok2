<template>
  <div>
    <select class="select-filter" id="year-select" v-model="selected" @change="emitYear">
      <option disabled value="">-- Selecteer een jaar --</option>
      <option value="TK2021">2021</option>
      <option value="TK2023">2023</option>
    </select>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const selected = ref('');
const emit = defineEmits(['update:year']);

const emitYear = () => {
  emit('update:year', selected.value);
};
</script>
