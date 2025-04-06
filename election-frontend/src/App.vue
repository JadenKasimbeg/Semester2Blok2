<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>

<script>
import PartyList from "@/components/PartyList.vue";

export default {
  name: 'App',
  components: {
    PartyList
  }
};
</script>