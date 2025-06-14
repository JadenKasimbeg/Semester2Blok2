<template>
  <div class="homepage">

    <!-- 📸 Hero Banner met achtergrondafbeelding -->
    <section class="hero-banner">
      <div class="overlay">
        <h1 class="hero-title">Welkom bij VerkiesWijzer</h1>
        <p class="hero-subtext">Vergelijk politieke partijen. Begrijp de verkiezingen. Stem bewust.</p>
      </div>
    </section>

    <!-- 🧭 Actie-blokken -->
    <section class="action-section">
      <div class="container action-grid">

        <div class="action-card">
          <h2>Bekijk alle Partijen</h2>
          <p>Lees over standpunten, kandidaten en achtergrond per partij.</p>
          <router-link to="/parties" class="card-button">Bekijk Partijen</router-link>
        </div>

        <div class="action-card">
          <h2>Vergelijk Standpunten</h2>
          <p>Kies twee partijen en vergelijk waar ze voor staan op belangrijke thema's.</p>
          <router-link to="/compare" class="card-button">Start Vergelijking</router-link>
        </div>

        <div class="action-card">
          <h2>Vertel je mening</h2>
          <p>Bekijk hoe andere denken over de verkiezingen.</p>
          <router-link to="/forum" class="card-button">Bekijk Data</router-link>
        </div>

      </div>
    </section>

    <!-- Chart Section -->
    <section class="chart-section">
      <div class="container">
        <div class="section-title">Stemverdeling per partij</div>
        <div class="chart-container">
          <VoteBarChartYear />
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import VoteBarChartYear from '@/barcharts/VoteBarChartYear.vue'

const isInView = ref(false)
const triggerRef = ref(null)
const route = useRoute()

let observer

onMounted(() => {
  observer = new IntersectionObserver(
      ([entry]) => {
        isInView.value = entry.isIntersecting
      },
      {
        threshold: 0.3
      }
  )

  if (triggerRef.value) {
    observer.observe(triggerRef.value)
  }
})

onUnmounted(() => {
  if (triggerRef.value && observer) {
    observer.unobserve(triggerRef.value)
  }
})

const isActive = (path) => route.path.startsWith(path)
</script>
