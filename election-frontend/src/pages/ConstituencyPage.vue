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

const parties = computed(() =>
    constituencies.value.filter(
        c => c.contestName === selectedContest.value && c.candidateIdentifier === 0
    )
);

</script>

<template>

  <div class="page-container">
    <aside class="sidebar">
      <ul>
        <li>
          <router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link>
        </li>
        <li>
          <router-link to="/constituency" style="text-decoration: none; color: inherit;">Kieskring</router-link>
        </li>
        <li>
          <router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link>
        </li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>

    <div class="main-content">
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
        <div class="party-list-wrapper">
          <ul class="party-list">
            <li
                v-for="party in parties"
                :key="party.affiliationIdentifier"
            >
              <router-link
                  class="party-item-link"
                  :to="{
              name: 'ConstituencyPartyDetail',
              params: {
              contestName: selectedContest,
              affiliationId: party.affiliationIdentifier,
              registeredName: party.registeredName
              }
              }"
              >
                <h3>{{ party.registeredName }}</h3>
                <p>Stemmen: {{ party.validPartyVotes }}</p>
              </router-link>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>

</template>
