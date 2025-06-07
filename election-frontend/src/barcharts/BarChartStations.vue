<template>
  <div class="chart-wrapper">
    <h3 class="chart-title">Stemverdeling in {{ municipality }}</h3>
    <canvas ref="canvasRef"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

const props = defineProps({
  data: { type: Array, required: true },             // Expected to be an array of stations with votes
  municipality: { type: String, required: true }     // Current selected municipality
});

const canvasRef = ref(null);
let chartInstance = null;

const generateColors = (count) => {
  return Array.from({ length: count }, (_, i) => `hsl(${(360 / count) * i}, 70%, 60%)`);
};

const renderChart = () => {
  if (chartInstance) chartInstance.destroy();

  const labels = props.data.map(item => item.partyName);
  const values = props.data.map(item => Math.sqrt(item.votes || 1));
  const backgroundColors = generateColors(labels.length);

  chartInstance = new Chart(canvasRef.value, {
    type: 'bar',
    data: {
      labels,
      datasets: [{
        label: 'Stemmen per partij (geschaald)',
        data: values,
        backgroundColor: backgroundColors
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (context) => {
              const idx = context.dataIndex;
              const originalVotes = props.data[idx].votes;
              return `${context.label}: ${context.parsed.y.toFixed(1)} (geschaald) / ${originalVotes.toLocaleString()} stemmen`;
            }
          }
        }
      },
      scales: {
        x: {
          ticks: {
            autoSkip: false,
            maxRotation: 45,
            minRotation: 45,
            font: { size: 10 }
          }
        },
        y: {
          beginAtZero: true,
          title: {
            display: true,
            text: 'Lengte = √ stemmen (voor zichtbaarheid)'
          },
          ticks: {
            callback: (value) => value.toLocaleString()
          }
        }
      }
    }
  });
};

onMounted(() => {
  if (props.data.length > 0) renderChart();
});

watch(() => props.data, (newVal) => {
  if (newVal.length > 0) renderChart();
});
</script>

<style scoped>
.chart-wrapper {
  width: 100%;
  max-width: 1000px;
  height: 500px;
  margin: 0 auto;
}
.chart-title {
  text-align: center;
  margin-bottom: 20px;
}
</style>
