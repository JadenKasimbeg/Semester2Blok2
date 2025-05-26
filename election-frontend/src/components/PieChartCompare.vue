<template>
  <canvas ref="canvas"></canvas>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { Chart, PieController, ArcElement, Tooltip, Legend } from 'chart.js'

Chart.register(PieController, ArcElement, Tooltip, Legend)

const props = defineProps({
  candidates: Array,
  title: String
})

const canvas = ref(null)
let chartInstance

function renderChart() {
  if (chartInstance) chartInstance.destroy()

  const topCandidates = props.candidates.slice(0, 5)
  const otherVotes = props.candidates.slice(5).reduce((acc, c) => acc + c.votes, 0)

  const labels = [...topCandidates.map(c => c.name), 'Overig']
  const data = [...topCandidates.map(c => c.votes), otherVotes]

  chartInstance = new Chart(canvas.value, {
    type: 'pie',
    data: {
      labels,
      datasets: [{
        data,
        backgroundColor: ['#4CAF50', '#2196F3', '#FFC107', '#FF5722', '#9C27B0', '#BDBDBD']
      }]
    },
    options: {
      plugins: {
        legend: {
          position: 'bottom'
        }
      }
    }
  })
}

onMounted(renderChart)
watch(() => props.candidates, renderChart)
</script>
