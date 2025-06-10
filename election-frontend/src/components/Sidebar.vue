<template>
  <aside class="sidebar">
    <ul>
      <li><router-link to="/province/votes">Provincie</router-link></li>
      <li><router-link to="/constituency">Kieskring</router-link></li>
      <li><router-link to="/municipality-search">Gemeente</router-link></li>
      <li><router-link to="/select-residence" class="button">Woonplaats</router-link></li>
      <li><router-link to="/stations">Stembureau</router-link></li>
    </ul>
  </aside>
</template>



<script>
import { useRoute } from 'vue-router'

const route = useRoute()


</script>
