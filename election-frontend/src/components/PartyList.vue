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
defineProps({
  parties: Array
})
</script>
