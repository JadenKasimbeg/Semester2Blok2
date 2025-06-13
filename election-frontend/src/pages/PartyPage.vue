<script setup>
import PartyList from '@/components/PartyList.vue'
import Sidebar from '@/components/Sidebar.vue'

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
    <Sidebar/>

     <main class="main-content">
       <div class="container">
         <div class="section-title">Partijen</div>
         <p class="page-description">
           Een lijst aan partijen met de hoeveelheid stemmen verkregen.
         </p>
         <PartyList :parties="parties" />
       </div>
    </main>

  </div>
</template>

