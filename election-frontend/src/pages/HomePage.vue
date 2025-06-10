<template>
  <div class="homepage">
    <section class="hero">
      <div class="hero-content">
        <h1>Welkom bij <span class="brand">VerkiesWijzer</span></h1>
        <p>Ontdek hoe Nederland stemt. Vergelijk partijen. Maak je keuze bewust.</p>
        <div class="hero-buttons">
          <router-link to="/parties" class="cta-button">Bekijk partijen</router-link>
          <router-link to="/compare" class="cta-button">Vergelijk standpunten</router-link>
        </div>
      </div>
    </section>

    <section class="chart-section">
      <div class="chart-container">
        <VoteBarChartYear />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import VoteBarChartYear from '@/barcharts/VoteBarChartYear.vue'
import { useAuth } from '@/composables/useAuth'

const { isLoggedIn, userName, logout } = useAuth()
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

