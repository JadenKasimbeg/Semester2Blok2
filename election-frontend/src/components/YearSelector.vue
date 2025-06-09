<template>
  <div>
    <label for="year-select">Kies verkiezingsjaar:</label>
    <select id="year-select" v-model="selected" @change="emitYear">
      <option disabled value="">-- Selecteer een jaar --</option>
      <option value="TK2021">2021</option>
      <option value="TK2023">2023</option>
    </select>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';

const selected = ref('');
const emit = defineEmits(['update:year']);

const emitYear = () => {
  emit('update:year', selected.value);
};
</script>
