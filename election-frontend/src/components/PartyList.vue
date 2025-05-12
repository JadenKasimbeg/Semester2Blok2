<template>
  <div class="party-list-wrapper">
    <!-- Dropdown to select a contest -->
    <div class="contest-selector">
      <label for="contest-select">Select Contest:</label>
      <select v-model="selectedContest" @change="loadPartiesByContest">
        <option value="" disabled>Select a Contest</option>
        <option v-for="contest in contests" :key="contest.contestId" :value="contest.contestId">
          {{ contest.contestName }}
        </option>
      </select>
    </div>

    <!-- Party List -->
    <ul class="party-list" v-if="filteredParties.length > 0">
      <li v-for="party in filteredParties" :key="party.partyName">
        <router-link
            :to="`/parties/${party.id}`"
            class="party-item-link"
        >
          {{ party.partyName }} — {{ party.votes.toLocaleString() }} stemmen
        </router-link>
      </li>
    </ul>
    <p v-else>No parties available for the selected contest.</p>
  </div>
</template>

<script>
import { getParties, getContests } from '@/services/electionService';

export default {
  name: 'PartyPage',
  data() {
    return {
      level: this.$route.query.level || 'national',  // Default to 'national'
      contests: [],  // List of contests
      selectedContest: '',  // Currently selected contest
      parties: [],  // List of all parties
      filteredParties: []  // List of parties filtered by selected contest
    };
  },
  async mounted() {
    // Load contests and parties when the page is mounted
    await this.loadContests();
    await this.loadParties();
  },
  methods: {
    async loadContests() {
      try {
        const response = await getContests();  // Fetch all contests
        this.contests = response.data;
      } catch (error) {
        console.error('Error fetching contests:', error);
      }
    },
    async loadParties() {
      try {
        const response = await getParties(this.level);  // Fetch all parties based on the level
        this.parties = response.data;
        this.filteredParties = this.parties;  // Default to showing all parties
      } catch (error) {
        console.error('Error fetching parties:', error);
      }
    },
    // Filter parties based on the selected contest
    loadPartiesByContest() {
      if (this.selectedContest) {
        this.filteredParties = this.parties.filter(party => party.contestId === this.selectedContest);
      } else {
        this.filteredParties = this.parties;  // Show all parties if no contest is selected
      }
    }
  }
};
</script>

<style scoped>
.contest-selector {
  margin-bottom: 1em;
}

.party-list-wrapper {
  padding: 10px;
}

.party-list {
  list-style-type: none;
  padding: 0;
}

.party-item-link {
  display: block;
  margin: 5px 0;
}

.party-item-link:hover {
  text-decoration: underline;
}
</style>
