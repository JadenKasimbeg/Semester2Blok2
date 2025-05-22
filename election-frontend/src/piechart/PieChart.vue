<template>
  <div class="chart-wrapper">
    <h3 class="chart-title">Stemverdeling van alle Kieskringen:</h3>

    <div class="chart-legend-container">
      <!-- 📊 Pie Chart -->
      <div class="chart-box">
        <canvas ref="canvasRef" width="150" height="150"></canvas>
      </div>

      <!-- 🧾 Legenda -->
      <div class="legend-box">
        <div
            v-for="(label, index) in labels"
            :key="index"
            class="legend-item"
        >
          <span
              class="legend-color"
              :style="{ backgroundColor: backgroundColors[index] }"
          ></span>
          <span class="legend-label">{{ label }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {onMounted, ref, watch} from 'vue';
import {Chart, registerables} from 'chart.js';

Chart.register(...registerables);

const props = defineProps({
  parties: {
    type: Array,
    required: true
  }
});

const canvasRef = ref(null);
let chartInstance = null;

let labels = [];
let backgroundColors = [];

const generateColors = (count) => {
  const colors = [];
  for (let i = 0; i < count; i++) {
    const hue = Math.floor((360 / count) * i);
    colors.push(`hsl(${hue}, 65%, 60%)`);
  }
  return colors;
};

const renderChart = () => {
  if (chartInstance) {
    chartInstance.destroy();
  }

  labels = props.parties.map(p => p.registeredName);
  const data = props.parties.map(p => p.validPartyVotes);
  backgroundColors = generateColors(labels.length);

  chartInstance = new Chart(canvasRef.value, {
    type: 'pie',
    data: {
      labels,
      datasets: [
        {
          label: 'Stemmen per partij',
          data,
          backgroundColor: backgroundColors
        }
      ]
    },
    options: {
      responsive: false,
      plugins: {
        legend: {display: false},
        tooltip: {
          callbacks: {
            label: function (context) {
              const label = context.label || '';
              const value = context.parsed;
              return `${label}: ${value} stemmen`;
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
  max-width: 1000px;
  margin: 0 auto;
}

.chart-title {
  text-align: center;
  margin-bottom: 20px;
}

.chart-legend-container {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  gap: 40px;
  flex-wrap: wrap;
}

.chart-box {
  width: 250px;
  height: 250px;
}

.legend-box {
  width: 300px;
  height: 150px;
  display: grid;
  grid-template-columns: repeat(5, 1fr); /* 👈 5 kolommen */
  justify-items: start; /* 👈 links uitlijnen binnen gridcellen */

}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 10px;
}

.legend-color {
  width: 14px;
  height: 14px;
  display: inline-block;
  border-radius: 3px;
}
</style>
