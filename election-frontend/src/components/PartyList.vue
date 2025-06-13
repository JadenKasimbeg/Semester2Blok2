<template>
  <div class="party-list-wrapper">
    <ul class="party-list">
      <li v-for="party in parties" :key="party.partyName">
        <router-link
            :to="`/parties/${party.id}`"
            class="party-item-link"
        >
          {{ party.partyName }} — {{ party.votes.toLocaleString() }} stemmen
        </router-link>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()

defineProps({
  parties: Array
})
</script>
