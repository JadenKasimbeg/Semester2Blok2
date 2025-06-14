import { ref } from 'vue'

const isLoggedIn = ref(!!localStorage.getItem('token'))
const userName = ref(localStorage.getItem('name') || null)

const login = (token, name) => {
    localStorage.setItem('token', token)
    localStorage.setItem('name', name)
    isLoggedIn.value = true
    userName.value = name
}

const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('name')
    isLoggedIn.value = false
    userName.value = null
}

// Dit exporteren we als singleton
export const useAuth = () => ({
    isLoggedIn,
    userName,
    login,
    logout
})
