<template>
  <div class="auth-page">
    <form @submit.prevent="handleRegister" class="auth-form">
      <h2>Maak een account aan</h2>

      <label for="username">Gebruikersnaam</label>
      <input id="username" v-model="username" required />

      <label for="email">Email</label>
      <input id="email" type="email" v-model="email" required />

      <label for="password">Wachtwoord</label>
      <input id="password" type="password" v-model="password" required />

      <button type="submit">Registreren</button>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="success">{{ successMessage }}</p>

      <router-link to="/login" class="back-home-link">Heb je al een account? Log hier in</router-link>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const email = ref('')
const password = ref('')
const errorMessage = ref('')
const successMessage = ref('')

const handleRegister = async () => {
  errorMessage.value = ''
  successMessage.value = ''
  try {
    // Simulatie van registratie
    await new Promise(resolve => setTimeout(resolve, 1000))
    successMessage.value = 'Registratie gelukt!'
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (err) {
    errorMessage.value = 'Registratie mislukt. Probeer opnieuw.'
  }
}
</script>
