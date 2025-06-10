<template>
  <form @submit.prevent="loginUser" class="auth-form">
    <h2>Log in</h2>

    <label for="email">Email</label>
    <input v-model="form.email" type="email" id="email" required />

    <label for="password">Wachtwoord</label>
    <input v-model="form.password" type="password" id="password" required />

    <button type="submit">Log in</button>
    <p v-if="isLoading" class="loading-text">Even geduld...</p>

    <p v-if="message" :class="{ error: isError, success: !isError }">{{ message }}</p>
    <router-link to="/" class="back-home-link">← Terug naar Home</router-link>

  </form>


</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'

const router = useRouter()
const { login } = useAuth()


const form = ref({
  email: '',
  password: ''
})

const message = ref('')
const isError = ref(false)
const isLoading = ref(false)


const loginUser = async () => {
  isLoading.value = true
  try {
    const response = await axios.post('http://localhost:8080/users/login', form.value)
    const token = response.data.token
    login(token)
    message.value = 'Inloggen gelukt!'
    isError.value = false
    setTimeout(() => {
      router.push('/') // delayed navigation
    }, 1200)
  } catch (err) {
    message.value = err.response?.data || 'Er is iets misgegaan'
    isError.value = true
  } finally {
    isLoading.value = false
  }
}

</script>
