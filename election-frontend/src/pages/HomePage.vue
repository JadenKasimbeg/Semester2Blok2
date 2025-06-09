<template>
  <div class="homepage">
    <nav class="homepage-navbar">
      <div class="homepage-nav-links">
        <router-link to="/parties" :class="{ active: isActive('/parties') }">Stemmen</router-link>
        <router-link to="/compare" :class="{ active: isActive('/compare') }">Vergelijk</router-link>
        <router-link to="/forum" :class="{ active: isActive('/forum') }">Forum</router-link>
      </div>
      <div class="homepage-nav-links login-register">
        <template v-if="!isLoggedIn">
          <router-link to="/login" class="homepage-login">Log in</router-link>
          <router-link to="/register" class="homepage-login">Registreer</router-link>
        </template>
        <template v-else>
          <span class="homepage-login">👤 {{ userName }}</span>
          <button @click="logout" class="homepage-login">Log uit</button>
        </template>
      </div>
    </nav>

    <section class="hero">
      <div class="hero-content">
        <h1>Welkom bij <span class="brand">VerkiesWijzer</span></h1>
        <p>Ontdek hoe Nederland stemt. Vergelijk partijen. Maak je keuze bewust.</p>
        <div class="hero-buttons">
          <router-link to="/parties" class="cta-button">Bekijk partijen</router-link>
          <router-link to="/compare" class="cta-button secondary">Vergelijk standpunten</router-link>
        </div>
      </div>
    </section>

    <section class="chart-section">
      <div class="chart-container">
        <VoteBarChartYear />
      </div>
      <div class="floating-overlay" :class="{ 'in-view': isInView }">
        <div ref="triggerRef" class="homepage-overlay-text">
          <h2>WEET JIJ WEL GENOEG OVER DE VERKIEZINGEN?</h2>
          <router-link to="/parties" class="homepage-cta-button">Leer meer ></router-link>
        </div>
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

