<template>
  <div class="page-container">
    <Sidebar />

    <main class="main-content">
      <div class="container">
        <div class="section-title">Kandidaten voor {{ partyName }}</div>
        <p class="page-description">
          Bekijk hier de volledige lijst met kandidaten van {{ partyName }}. Zoek op naam om snel de persoon te vinden.
        </p>

        <!-- Search Bar -->
        <CandidateSearchBar @search="handleSearch" />

        <!-- Candidate Grid -->
        <div class="candidate-list-grid">
          <CandidateCard
              v-for="cand in candidates"
              :key="cand.id"
              :candidate="cand"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute }    from 'vue-router'
import axios            from 'axios'
import Sidebar          from '@/components/Sidebar.vue'
import CandidateSearchBar from '@/components/CandidateSearchBar.vue'
import CandidateCard    from '@/components/CandidateCard.vue'

const route     = useRoute()
const partyId   = route.params.id
const partyName = ref('…laden…')
const candidates = ref([])

const fetchCandidates = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/national/parties/${partyId}`)
    partyName.value = res.data.partyName
    candidates.value = res.data.candidates
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = (query) => {
  // Re-fetch with ?search=…
  axios.get(`http://localhost:8080/national/parties/${partyId}`, { params: { search: query } })
      .then(res => candidates.value = res.data.candidates)
}

onMounted(fetchCandidates)
</script>
