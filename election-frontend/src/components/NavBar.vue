<template>
  <nav class="homepage-navbar">
    <div class="homepage-nav-links">
      <router-link to="/Home" :class="{ active: isActive('/Home') }">Startpagina</router-link>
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
        <button @click="logout" class="homepage-login logout-button">Log uit</button>
      </template>
    </div>
  </nav>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { useAuth } from '@/composables/useAuth'

const { isLoggedIn, userName, logout } = useAuth()
const route = useRoute()

const isActive = (path) => route.path.startsWith(path)
</script>
