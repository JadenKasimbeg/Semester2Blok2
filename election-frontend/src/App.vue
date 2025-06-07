<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>

<script>
import PartyList from "@/components/PartyList.vue";
import ReportingStationList from "@/components/ReportingStationList.vue";

export default {
  name: 'App',
  components: {
    PartyList,
    ReportingStationList,
  }
};
</script>