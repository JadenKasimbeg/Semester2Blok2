<template>
  <form @submit.prevent="registerUser" class="register-form">
    <h2>Registreren</h2>

    <label for="name">Naam</label>
    <input v-model="form.name" type="text" id="name" required />

    <label for="email">Email</label>
    <input v-model="form.email" type="email" id="email" required />

    <label for="password">Wachtwoord</label>
    <input v-model="form.password" type="password" id="password" required />

    <button type="submit">Registreer</button>

    <p v-if="message" :class="{ error: isError, success: !isError }">{{ message }}</p>
  </form>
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

const registerUser = async () => {
  try {
    const response = await axios.post('http://localhost:8080/users/register', form.value)
    message.value = 'Registratie gelukt!'
    isError.value = false
    form.value = { name: '', email: '', password: '' }
  } catch (err) {
    message.value = err.response?.data || 'Er is iets misgegaan'
    isError.value = true
  }
}
</script>