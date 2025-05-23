<template>
  <div class="chart-wrapper">
    <h3 class="chart-title">
      Stemverdeling
      <span v-if="province">in {{ province }} (provincie)</span>
      <span v-else-if="contest">in {{ contest }} (kieskring)</span>
      <span v-else>over alle {{ province !== undefined ? 'Provincies' : 'Kieskringen' }}</span>:
    </h3>
    <canvas ref="canvasRef"></canvas>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { Chart, registerables } from 'chart.js';
import { useRouter } from 'vue-router';

Chart.register(...registerables);

const props = defineProps({
  parties: { type: Array, required: true },
  province: String,
  contest: String
});

const canvasRef = ref(null);
let chartInstance = null;
const router = useRouter();

const generateColors = (count) => {
  const colors = [];
  for (let i = 0; i < count; i++) {
    const hue = Math.floor((360 / count) * i);
    colors.push(`hsl(${hue}, 70%, 60%)`);
  }
  return colors;
};

const renderChart = () => {
  if (chartInstance) chartInstance.destroy();

  const labels = props.parties.map(p => p.registeredName);
  const transformedData = props.parties.map(p => Math.sqrt(p.validPartyVotes === 0 ? 1 : p.validPartyVotes));
  const backgroundColors = generateColors(labels.length);

  chartInstance = new Chart(canvasRef.value, {
    type: 'bar',
    data: {
      labels,
      datasets: [{
        label: 'Stemmen per partij (geschaald)',
        data: transformedData,
        backgroundColor: backgroundColors
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      onClick: function (evt, elements) {
        if (elements.length > 0) {
          const index = elements[0].index;
          const party = props.parties[index];

          if (props.province) {
            router.push({
              name: 'ProvinceCandidateVotes',
              params: {
                provinceName: props.province,
                affiliationId: party.affiliationIdentifier,
                registeredName: party.registeredName
              }
            });
          } else if (props.contest) {
            router.push({
              name: 'ConstituencyPartyDetail',
              params: {
                contestName: props.contest,
                affiliationId: party.affiliationIdentifier,
                registeredName: party.registeredName
              }
            });
          }
        }
      },
      plugins: {
        legend: { display: false },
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
