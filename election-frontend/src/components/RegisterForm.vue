<template>
  <form @submit.prevent="registerUser" class="register-form auth-form">
    <h2>Registreren</h2>

    <label for="name">Naam</label>
    <input v-model="form.name" type="text" id="name" required />

    <label for="email">Email</label>
    <input v-model="form.email" type="email" id="email" required />

    <label for="password">Wachtwoord</label>
    <input v-model="form.password" type="password" id="password" required />

    <button type="submit">Registreer</button>
    <p v-if="isLoading" class="loading-text">Even geduld...</p>


    <p v-if="message" :class="{ error: isError, success: !isError }">{{ message }}</p>
  </form>

  <router-link to="/" class="back-home-link">← Terug naar Home</router-link>

</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'

const form = ref({
  name: '',
  email: '',
  password: ''
})

const message = ref('')
const isError = ref(false)
const isLoading = ref(false)


const registerUser = async () => {
  isLoading.value = true
  try {
    const response = await axios.post('http://localhost:8080/users/register', form.value)
    message.value = 'Registratie gelukt!'
    isError.value = false
    form.value = { name: '', email: '', password: '' }
    setTimeout(() => {
      window.location.href = '/login' // or router.push('/login') if you prefer
    }, 1200)
  } catch (err) {
    message.value = err.response?.data || 'Er is iets misgegaan'
    isError.value = true
  } finally {
    isLoading.value = false
  }
}

</script>