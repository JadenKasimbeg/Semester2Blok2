<template>
  <div>
    <h1>Partijen & Stemmen ({{ level }})</h1>
    <ul>
      <li v-for="party in parties" :key="party.partyName">
        {{ party.partyName }} — {{ party.votes.toLocaleString() }} stemmen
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
