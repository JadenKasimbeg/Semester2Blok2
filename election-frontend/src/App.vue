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

export default {
  name: 'App',
  components: {
    NavBar,
    PartyList,
    ReportingStationList,
  }
};
</script>