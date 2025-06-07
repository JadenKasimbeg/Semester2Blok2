<script setup>
import PartyList from '@/components/PartyList.vue'
import ResidenceSelect from '@/components/ResidenceSelect.vue'
import { ref, onMounted } from 'vue'
import { getParties, getVotesPerResidence } from '@/services/electionService'

const parties = ref([])
const selectedResidence = ref(null)

const fetchNationalParties = async () => {
  const response = await getParties('national')
  parties.value = response.data.sort((a, b) => b.votes - a.votes)
}

const handleResidenceUpdate = async (residenceName) => {
  selectedResidence.value = residenceName

  const response = await getVotesPerResidence(residenceName)
  parties.value = Object.entries(response.data)
      .map(([name, votes]) => ({
        id: name,
        partyName: name,
        votes
      }))
      .sort((a, b) => b.votes - a.votes)
}

onMounted(fetchNationalParties)
</script>


<template>
  <div class="page-container">
    <aside class="sidebar">
      <h2>Filter</h2>
      <ul>
        <li><router-link to="/province/votes" style="text-decoration: none; color: inherit;">Provincie</router-link></li>
        <li><router-link to="/constituency" style=" text-decoration: none; color: inherit;">Kieskring</router-link></li>
        <li><router-link to="/municipality-search" style="text-decoration: none; color: inherit;">Gemeente</router-link></li>
        <li>Woonplaats</li>
        <li><router-link to="/stations" style="text-decoration: none; color: inherit;">Stembureau</router-link></li>
        <li><ResidenceSelect @update="handleResidenceUpdate" /></li>
      </ul>
    </aside>

    <main class="main-content">
      <h1>PARTIJEN</h1>
      <PartyList :parties="parties" />
    </main>
  </div>
</template>

