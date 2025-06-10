<template>
  <section class="auth-page">
    <form class="auth-form">
      <RegisterForm />
    </form>
  </section>
</template>

<script setup>
import RegisterForm from '@/components/RegisterForm.vue'
</script>

<style scoped>
.auth-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(to bottom, #1e2a3a, #27374D);
  padding: 2rem;
}
</style>
