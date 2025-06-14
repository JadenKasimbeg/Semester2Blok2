import { ref } from 'vue'

const userName = ref(localStorage.getItem('name') || null)


export function useAuth() {
    const isLoggedIn = ref(!!localStorage.getItem('token'))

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

    return { isLoggedIn, userName, login, logout }
}
// test