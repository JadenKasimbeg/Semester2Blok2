<template>
  <div>
    <h1>Partijen & Stemmen ({{ level }})</h1>
    <ul>
      <li v-for="party in parties" :key="party.partyName">
        <strong>{{ party.partyName }}</strong> — {{ party.votes.toLocaleString() }} stemmen

        <ul v-if="party.contests.length > 0">
          <li v-for="contest in party.contests" :key="contest">
             <strong>Contest:</strong> {{ contest }}
          </li>
        </ul>

        <ul v-if="Object.keys(party.candidateVotes).length > 0">
          <li v-for="(votes, candidate) in party.candidateVotes" :key="candidate">
             <strong>{{ candidate }}</strong>: {{ votes.toLocaleString() }} stemmen
          </li>
        </ul>
      </li>
    </ul>
  </div>
</template>

<script>
import { getMunList } from "@/services/municipalityService";

export default {
  name: "municiList",
  data() {
    return {
      level: "municipal",
      parties: [],
    };
  },
  async mounted() {
    try {
      const response = await getMunList(this.level);
      this.parties = response.data;
    } catch (error) {
      console.error("Fout bij ophalen partijen:", error);
    }
  },
};
</script>
