<template>
  <div id="app">
<!--    <PartyList/>-->
    <munici-list/>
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