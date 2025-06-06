<template>
  <form @submit.prevent="loginUser" class="login-form">
    <h2>Log in</h2>

    <label for="email">Email</label>
    <input v-model="form.email" type="email" id="email" required />

    <label for="password">Wachtwoord</label>
    <input v-model="form.password" type="password" id="password" required />

    <button type="submit">Log in</button>

    <p v-if="message" :class="{ error: isError, success: !isError }">{{ message }}</p>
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

const loginUser = async () => {
  try {
    const response = await axios.post('http://localhost:8080/users/login', form.value)
    const token = response.data.token
    login(token)
    message.value = 'Inloggen gelukt!'
    isError.value = false
    router.push('/') // navigeer naar homepage
  } catch (err) {
    message.value = err.response?.data || 'Er is iets misgegaan'
    isError.value = true
  }
}
</script>
