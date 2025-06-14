<template>
  <div id="app">
    <NavBar/>
    <router-view />
  </div>
</template>

<script>
import PartyList from "@/components/PartyList.vue";
import ReportingStationList from "@/components/ReportingStationList.vue";
import NavBar from "@/components/NavBar.vue";
import { useAuth } from '@/composables/useAuth'

const { login } = useAuth()

const token = localStorage.getItem('token')
const name = localStorage.getItem('name')

if (token && name) {
  login(token, name)
}

export default {
  name: 'App',
  components: {
    NavBar,
    PartyList,
    ReportingStationList,
  }
};
</script>