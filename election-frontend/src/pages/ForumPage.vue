forum
<template>
  <div class="forum-container">
    <h2>Forum: Deel je mening over de verkiezingen</h2>

    <!-- Alleen tonen als gebruiker ingelogd is -->
    <div v-if="isLoggedIn">
      <form @submit.prevent="submitPost" class="forum-form">
        <textarea v-model="newPost.content" placeholder="Typ je bericht...." required></textarea>
        <button type="submit">Plaatsen</button>
      </form>
    </div>

    <!-- Anders, toon een boodschap + login button -->
    <div v-else>
      <p>Je moet <button @click="goToLogin">inloggen</button> om een bericht te plaatsen.</p>
    </div>

    <p v-if="message" :class="{ success: !isError, error: isError }">{{ message }}</p>

    <div class="forum-posts">
      <h3>Recente Posts</h3>
      <div v-for="post in posts" :key="post.id" class="forum-post">
        <p>Gebruiker: <strong>{{post.user.name}}</strong></p>
        <p>{{ post.content }}</p>
        <small>{{ formatDate(post.timestamp) }}</small>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import axios from 'axios'
import {useRouter} from 'vue-router'

const router = useRouter()
const newPost = ref({content: ''})
const posts = ref([])
const message = ref('')
const isError = ref(false)

// Check of JWT token in localStorage staat
const isLoggedIn = ref(!!localStorage.getItem('token'))

const fetchPosts = async () => {
  try {
    const response = await axios.get('http://localhost:8080/posts')
    posts.value = response.data.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
  } catch (err) {
    console.error('Fout bij ophalen posts:', err)
    message.value = 'Kan posts niet ophalen.'
    isError.value = true
  }
}

const submitPost = async () => {
  if (!newPost.value.content.trim()) return

  try {
    const token = localStorage.getItem('token')
    await axios.post('http://localhost:8080/posts', newPost.value, {
      headers: {Authorization: `Bearer ${token}`}
    })
    newPost.value.content = ''
    message.value = 'Je bericht is geplaatst!'
    isError.value = false
    await fetchPosts()
  } catch (error) {
    console.error('Post mislukt:', error)
    message.value = 'Er ging iets mis met het plaatsen van je bericht.'
    isError.value = true
  }
}

const formatDate = (timestamp) => {
  return new Date(timestamp).toLocaleString()
}

const goToLogin = () => {
  router.push('/login')
}

onMounted(() => {
  fetchPosts()
})
</script>


