<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>

<script>
import PartyList from "@/components/PartyList.vue";
import MuniciList from "@/components/muliciList.vue";

export default {
  name: 'App',
  components: {
    MuniciList,
    PartyList
  }
};
</script>