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

<style scoped>
.forum-container {
  max-width: 600px;
  margin: 2rem auto;
  padding: 1.5rem;
  background-color: #f9f9f9;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

h2,
h3 {
  text-align: center;
  color: #333;
}

.forum-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.forum-form textarea {
  resize: vertical;
  min-height: 100px;
  padding: 0.75rem;
  font-size: 1rem;
  border: 1px solid #ccc;
  border-radius: 8px;
}

.forum-form button {
  align-self: flex-end;
  padding: 0.5rem 1.2rem;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.forum-form button:hover {
  background-color: #0056b3;
}

.forum-posts {
  margin-top: 2rem;
}

.forum-post {
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1rem;
}

.forum-post p {
  margin: 0 0 0.5rem;
}

.forum-post small {
  color: #666;
  font-size: 0.875rem;
}

.success {
  color: green;
  text-align: center;
  margin-top: 1rem;
}

.error {
  color: red;
  text-align: center;
  margin-top: 1rem;
}

button {
  background: none;
  border: none;
  color: #007bff;
  cursor: pointer;
  text-decoration: underline;
  padding: 0;
}

button:hover {
  color: #0056b3;
}
</style>

