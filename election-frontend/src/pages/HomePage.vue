<script setup>
// No script needed for now
</script>

<template>
  <div class="homepage">
    <nav class="homepage-navbar">
      <div class="homepage-nav-links">
        <router-link to="/parties">Stemmen</router-link>
        <router-link to="/compare">Vergelijk</router-link>
        <router-link to="/forum">Forum</router-link>
      </div>
      <router-link to="/login" class="homepage-login">Log in</router-link>
    </nav>

    <div class="homepage-hero">
      <div class="homepage-overlay-text">
        <h1>Weet jij wel genoeg over de verkiezingen?</h1>
        <router-link to="/parties" class="homepage-cta-button">Leer meer ></router-link>
      </div>
    </div>
  </div>
</template>

