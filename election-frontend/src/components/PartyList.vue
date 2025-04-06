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


<script>
import { getParties } from '@/services/electionService';

export default {
  name: 'PartyList',
  data() {
    return {
      level: 'national',
      parties: []
    };
  },
  async mounted() {
    try {
      const response = await getParties(this.level);
      this.parties = response.data;
    } catch (error) {
      console.error('Fout bij ophalen partijen:', error);
    }
  }
};
</script>
