<template>
  <select class="select-filter" v-model="selected" @change="emitChange">
    <option disabled value="">Kies jaar</option>
    <option v-for="year in years" :key="year" :value="year">{{ year }}</option>
  </select>
</template>

<script setup>
import { ref, watch, defineEmits } from 'vue'

const props = defineProps({
  years: Array,
  modelValue: String
})
const emit = defineEmits(['update:modelValue'])

const selected = ref(props.modelValue || '')

watch(selected, (newVal) => {
  emit('update:modelValue', newVal)
})

const emitChange = () => {
  emit('update:modelValue', selected.value)
}
</script>
