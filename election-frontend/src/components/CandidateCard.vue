<template>
  <div class="candidate-card">
    <h3 class="candidate-name">{{ candidate.name }}</h3>
    <p class="candidate-votes">{{ candidate.votes.toLocaleString() }} stemmen</p>
  </div>
</template>

<script setup>
const props = defineProps({
  candidate: Object
})
</script>
