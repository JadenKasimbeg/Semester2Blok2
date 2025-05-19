<template>
  <div class="chart-wrapper">
    <h3 class="chart-title">Stemverdeling van alle Kieskringen (Bar Chart):</h3>
    <canvas ref="canvasRef"></canvas>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

const props = defineProps({
  parties: {
    type: Array,
    required: true
  }
});

const canvasRef = ref(null);
let chartInstance = null;

const generateColors = (count) => {
  const colors = [];
  for (let i = 0; i < count; i++) {
    const hue = Math.floor((360 / count) * i);
    colors.push(`hsl(${hue}, 70%, 60%)`);
  }
  return colors;
};

const renderChart = () => {
  if (chartInstance) {
    chartInstance.destroy();
  }

  const labels = props.parties.map(p => p.registeredName);
  // Bereken wortel van stemmen (minimaal 1)
  const transformedData = props.parties.map(p => Math.sqrt(p.validPartyVotes === 0 ? 1 : p.validPartyVotes));

  const backgroundColors = generateColors(labels.length);

  chartInstance = new Chart(canvasRef.value, {
    type: 'bar',
    data: {
      labels,
      datasets: [
        {
          label: 'Stemmen per partij (wortel getransformeerd)',
          data: transformedData,
          backgroundColor: backgroundColors
        }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: function (context) {
              const idx = context.dataIndex;
              const originalVotes = props.parties[idx].validPartyVotes;
              const transformedVotes = context.parsed.y;
              // Toon: "Wortelwaarde / Origineel aantal stemmen"
              return `${context.label}: ${transformedVotes.toFixed(1)} (geschaald) / ${originalVotes.toLocaleString()} stemmen`;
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
            font: {
              size: 10
            }
          }
        },
        y: {
          beginAtZero: true,
          title: {
            display: true,
            // Duidelijke uitleg bij y-as label
            text: 'Lengte van balk = wortel van aantal stemmen (voor betere zichtbaarheid)'
          },
          ticks: {
            callback: function (value) {
              return value.toLocaleString();
            }
          }
        }
      }
    }
  });
};

onMounted(() => {
  if (props.parties.length > 0) renderChart();
});

watch(() => props.parties, (newVal) => {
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
