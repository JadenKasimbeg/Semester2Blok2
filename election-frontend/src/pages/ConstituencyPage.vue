<script setup>
import {ref, onMounted, computed, watch} from 'vue';
import axios from "axios";

const constituencies = ref([]);
const selectedContest = ref('');
// const sortVotes = ref("desc");

const fetchConstituency = async () => {
  try {
    const response = await axios.get('http://localhost:8080/constituency');
    console.log('Fetched data:', response.data); // Debugging
    constituencies.value = response.data;
  } catch (error) {
    console.log("Error getting constituencies data:", error);
  }
};
onMounted(fetchConstituency);

const parties = computed(() => {
  const filteredParties = constituencies.value
      .filter(c => c.contestName === selectedContest.value && c.candidateIdentifier === 0);


  const uniqueParties = new Map();
  filteredParties.forEach((party) => {
    uniqueParties.set(party.affiliationIdentifier, party)
  });

  return Array.from(uniqueParties.values());

});

// Filter kandidaten per partij
const getCandidates = (party) => {
  return constituencies.value.filter(c =>
      c.contestName === selectedContest.value &&
      c.affiliationIdentifier === party.affiliationIdentifier &&
      c.candidateIdentifier > 0);
};

</script>

<template>

  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li>Provincie</li>
        <li>
          <router-link to="/constituency" style=" text-decoration: none; color: inherit;"> Kieskring</router-link>
        </li>
        <li>Gemeente</li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <div>
      <h1> Stemmen Per Kieskring </h1>
      <label for="contest"> Kies een Kieskring :</label>
      <select v-model="selectedContest">
        <option value="" disabled> Kieskring</option>
        <option v-for="contest in [...new Set(constituencies.map(c => c.contestName))]" :key="contest" :value="contest">
          {{ contest }}
        </option>
      </select>

      <div v-if="selectedContest">
        <h2>Stemmen in {{ selectedContest }} </h2>
        <div v-for="party in parties" :key="party.affiliationIdentifier" class="party-box">
          <h3> {{ party.registeredName }} </h3>
          <p>Votes: {{ party.validPartyVotes }} </p>
          <!--        <div class="candidate-box">-->
          <!--          <h4>Candidates</h4>-->
          <!--          <ul>-->
          <!--            <li v-for="candidate in getCandidates(party)" :key="candidate.candidateIdentifier">-->
          <!--              Candidate ID: {{ candidate.candidateIdentifier }} - Votes: {{ candidate.validCandidateVotes }}-->
          <!--            </li>-->
          <!--          </ul>-->
          <!--        </div>-->
        </div>
      </div>
    </div>
  </div>

</template>

<style scoped>
select {
  margin: 10px;
  padding: 5px;
}

.party-box {
  border: 1px solid #ccc;
  padding: 10px;
  margin-top: 10px;
  background-color: #f9f9f9;
  color: black;
}


.candidate-box {
  margin-top: 10px;
  padding: 5px;
  border-top: 1px solid #ddd;
  color: black;
}

option:disabled {
  color: pink;
}
</style>