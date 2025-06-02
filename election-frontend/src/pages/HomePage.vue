<template>
  <div class="homepage">
    <nav class="homepage-navbar">
      <div class="homepage-nav-links">
        <router-link to="/parties">Stemmen</router-link>
        <router-link to="/compare">Vergelijk</router-link>
        <router-link to="/forum">Forum</router-link>

      </div>
     <div class="homepage-nav-links login-register">
        <router-link to="/login" class="homepage-login">Log in</router-link>
        <router-link to="/register" class="homepage-login">Registreer</router-link>
     </div>
    </nav>

    <div class="chart-hero-section">
      <div class="chart-container">
        <VoteBarChartYear />
      </div>

      <div class="floating-overlay" :class="{ 'in-view': isInView }">
        <div ref="triggerRef" class="homepage-overlay-text">
          <h1>WEET JIJ WEL GENOEG OVER DE VERKIEZINGEN?</h1>
          <router-link to="/parties" class="homepage-cta-button">Leer meer ></router-link>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import VoteBarChartYear from "@/barcharts/VoteBarChartYear.vue";

const isInView = ref(false)
const triggerRef = ref(null)
let observer

onMounted(() => {
  observer = new IntersectionObserver(
      ([entry]) => {
        isInView.value = entry.isIntersecting
      },
      {
        threshold: 0.3,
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
</script>
