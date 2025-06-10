<template>
  <div class="homepage">
    <!-- Hero Section -->
    <section class="hero">
      <div class="container hero-content">
        <h1 class="hero-title">
          Stem met <span class="brand">VerkiesWijzer</span>
        </h1>
        <p class="hero-subtext">
          Begrijp hoe Nederland stemt. Bekijk partijen. Vergelijk ideeën.
        </p>
        <div class="hero-buttons">
          <router-link to="/parties" class="cta-button">Bekijk Partijen</router-link>
          <router-link to="/compare" class="cta-button">Vergelijk Standpunten</router-link>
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

    <!-- Floating Call-to-Action -->
    <section class="floating-overlay in-view" ref="triggerRef">
      <div class=" container homepage-overlay-text">
        <h1>Gebruik jouw stem krachtig.</h1>
        <p>Bekijk alle partijen en neem een geïnformeerde beslissing.</p>
        <router-link to="/parties" class="homepage-cta-button">Start Nu</router-link>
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
