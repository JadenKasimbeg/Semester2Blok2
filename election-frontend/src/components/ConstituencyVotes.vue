<script setup>
import {ref, onMounted} from 'vue';
import axios from "axios";

const constituencies = ref([]);
const selectedConstituency = ref([]);
// const filteredVotes = ref([]);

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
</script>

<template>
  <div>
    <h1> Constituency Votes</h1>
    <label for="contest"> Select Constituency:</label>
    <select v-model="selectedConstituency">
      <option value="" disabled> Select a constituency</option>
      <option v-for="contest in [...new Set(constituencies.map(c => c.contestName))]" :key="contest" :value="contest">
        {{ contest }}
      </option>
    </select>
  </div>
</template>

<style scoped>
select {
  margin: 10px;
  padding: 5px;
}
</style>