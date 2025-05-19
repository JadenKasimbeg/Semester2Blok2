<template>
  <div class="party-list-wrapper">
    <ul v-if="parties.length" class="party-list">
      <li v-for="party in parties" :key="party.partyName">
        <router-link
            :to="`/parties/${party.id}`"
            class="party-item-link"
        >
          {{ party.partyName }} — {{ party.votes.toLocaleString() }} stemmen
        </router-link>
      </li>
    </ul>
    <p v-else>Geen partijen gevonden voor deze woonplaats.</p>
  </div>
</template>

<script>
export default {
  name: 'PartyList',
  props: {
    parties: {
      type: Array,
      required: true
    }
  }
};
</script>


