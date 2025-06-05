<template>
  <div class="forum-container">
    <h2>Forum: Deel je mening over de verkiezingen</h2>

    <form @submit.prevent="submitPost" class="forum-form">
      <textarea v-model="newPost.content" placeholder="Typ je bericht..." required></textarea>
      <button type="submit">Plaatsen</button>
    </form>

    <!-- Feedbackmelding -->
    <p v-if="message" :class="{ success: !isError, error: isError }">{{ message }}</p>

    <div class="forum-posts">
      <h3>Recente Posts</h3>
      <div v-for="post in posts" :key="post.id" class="forum-post">
        <p>{{ post.content }}</p>
        <small>{{ formatDate(post.timestamp) }}</small>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const newPost = ref({ content: '' })
const posts = ref([])
const message = ref('')
const isError = ref(false)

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
    await axios.post('http://localhost:8080/posts', newPost.value)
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

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.forum-container {
  max-width: 600px;
  margin: auto;
  padding: 20px;
}
textarea {
  width: 100%;
  height: 100px;
  margin-bottom: 10px;
  resize: vertical;
}
.forum-post {
  border: 1px solid #ddd;
  padding: 10px;
  margin-top: 10px;
  background-color: #f9f9f9;
}
.success {
  color: green;
  margin-top: 10px;
}
.error {
  color: red;
  margin-top: 10px;
}
</style>
