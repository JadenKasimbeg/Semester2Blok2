<!-- src/pages/ForumPage.vue -->
<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const newPost = ref({ content: '' })
const posts = ref([])
const message = ref('')
const isError = ref(false)
const isLoggedIn = ref(!!localStorage.getItem('token'))

/**
 * Formats an ISO date string into a readable Dutch date and time format.
 * @param {string} iso - The ISO date string.
 * @returns {string} - The formatted date and time string.
 */
const formatDate = (iso) => {
  return new Date(iso).toLocaleString('nl-NL', {
    dateStyle: 'short',
    timeStyle: 'short',
  });
};

/**
 * Fetches all posts from the backend API.
 * Sorts the posts by timestamp descending (newest first).
 * Updates the posts reactive variable.
 * Shows an error message if the request fails.
 */
const fetchPosts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/posts')
    posts.value = res.data.sort((a,b) => new Date(b.timestamp) - new Date(a.timestamp))
  } catch {
    message.value = 'Kan posts niet ophalen.'
    isError.value = true
  }
}

/**
 * Submits a new post to the backend API.
 * Requires the user to be logged in (checks token in localStorage).
 * Clears the input field and fetches updated posts on success.
 * Shows error message on failure.
 */
const submitPost = async () => {
  if (!newPost.value.content.trim()) return
  try {
    const token = localStorage.getItem('token')
    await axios.post('http://localhost:8080/posts', newPost.value, {
      headers: { Authorization: `Bearer ${token}` }
    })
    newPost.value.content = ''
    message.value = 'Je bericht is geplaatst!'
    isError.value = false
    await fetchPosts()
  } catch {
    message.value = 'Er ging iets mis met het plaatsen van je bericht.'
    isError.value = true
  }
}

/**
 * Navigates the user to the login page.
 */
const goToLogin = () => router.push('/login')

onMounted(fetchPosts)
</script>

<template>
  <div class="page-container forum-page">

    <main class="main-content">
      <div class="container">
        <div class="section-title">Forum: Deel je mening over de verkiezingen</div>
        <p class="page-description">
          Lees en deel berichten met andere gebruikers.
        </p>

        <div v-if="isLoggedIn" class="forum-form-wrapper">
          <textarea
              v-model="newPost.content"
              class="forum-textarea"
              placeholder="Typ je bericht..."
              required
          ></textarea>
          <button class="cta-button" @click="submitPost">Plaatsen</button>
        </div>

        <div v-else class="forum-login-prompt">
          <div class="forum-login-box">
            <p class="login-message">Je moet inloggen om een bericht te plaatsen.</p>
            <button class="cta-button" @click="goToLogin">Inloggen</button>
          </div>
        </div>

        <p v-if="message" :class="{ error: isError, success: !isError }">
          {{ message }}
        </p>

        <div class="forum-posts">
          <h3>Recente Posts</h3>
          <div v-for="post in posts" :key="post.id" class="forum-post">
            <p>Gebruiker: <strong>{{ post.user.name }}</strong></p>
            <p>{{ post.content }}</p>
            <small>{{ formatDate(post.timestamp) }}</small>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>
