<template>
  <div id="app">
<!--    <PartyList/>-->
    <munici-list/>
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