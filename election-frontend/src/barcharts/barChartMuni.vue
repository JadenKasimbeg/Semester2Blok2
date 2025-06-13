<template>
  <div class="chart-wrapper">
    <h3 class="chart-title">
      Stemverdeling van {{ municipality ? municipality : 'alle gemeentes' }}:
    </h3>
    <canvas ref="canvasRef" @click="handleClick"></canvas>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { Chart, registerables } from 'chart.js';
import { useRouter } from 'vue-router';

Chart.register(...registerables);

const props = defineProps({
  parties: {
    type: Array,
    required: true
  },
  municipality: {
    type: String,
    default: ''
  }
});

const router = useRouter();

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
        legend: {display: false},
        tooltip: {
          callbacks: {
            label: function (context) {
              const idx = context.dataIndex;
              const originalVotes = props.parties[idx].validPartyVotes;
              const transformedVotes = context.parsed.y;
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

const handleClick = (event) => {
  if (!chartInstance) return;

  const points = chartInstance.getElementsAtEventForMode(event, 'nearest', {intersect: true}, true);

  if (points.length) {
    const firstPoint = points[0];
    const party = props.parties[firstPoint.index];
    if (party) {
      router.push({
        name: 'MunicipalCandidates',
        params: {
          municipalName: props.municipality || 'all',
          affiliationId: party.affiliationIdentifier || party.registeredName,
          registeredName: party.registeredName
        }
      });
    }
  }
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
  user-select: none;
}
</style>
