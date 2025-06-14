<template>
  <form @submit.prevent="handleRegister" class="auth-form">
    <h2>Maak een account aan</h2>

    <label for="username">Gebruikersnaam</label>
    <input id="username" v-model="username" required />

    <label for="email">Email</label>
    <input id="email" type="email" v-model="email" required />

    <label for="password">Wachtwoord</label>
    <input id="password" type="password" v-model="password" required />

    <button type="submit">Registreren</button>

    <!-- Meldingen zoals op forumpagina -->
    <p v-if="message" :class="{ success: !isError, error: isError }">{{ message }}</p>

    <router-link to="/login" class="back-home-link">
      Heb je al een account? Log hier in
    </router-link>
  </form>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'


const router = useRouter()
const username = ref('')
const email = ref('')
const password = ref('')
const message = ref('')
const isError = ref(false)
const { login } = useAuth()

const handleRegister = async () => {
  message.value = ''
  isError.value = false

  try {
    await axios.post('http://localhost:8080/users/register', {
      name: username.value,
      email: email.value,
      password: password.value
    })

    message.value = 'Registratie gelukt! Je wordt doorgestuurd naar de login pagina...'
    isError.value = false
    setTimeout(() => router.push('/login'), 2000)

  } catch (err) {
    console.error('Registratie fout:', err)
    message.value = err.response?.data || 'Registratie mislukt.'
    isError.value = true
  }
}
</script>

<style scoped>
.auth-form {
  max-width: 400px;
  margin: auto;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

input {
  padding: 0.5rem;
  font-size: 1rem;
}

button {
  padding: 0.5rem;
  background-color: #007bff;
  color: white;
  border: none;
  cursor: pointer;
}

.success {
  color: green;
  font-weight: bold;
}

.error {
  color: red;
  font-weight: bold;
}

.back-home-link {
  text-align: center;
  display: block;
  margin-top: 1rem;
  text-decoration: underline;
}
</style>
