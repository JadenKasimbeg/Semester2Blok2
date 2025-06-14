<template>
  <aside class="sidebar">
    <div class="sidebar-header">Filter</div>
    <ul class="sidebar-list">
      <li>
        <router-link to="/parties" active-class="active">Nationaal</router-link>
      </li>
      <li>
        <router-link to="/province/votes" active-class="active">Provincie</router-link>
      </li>
      <li>
        <router-link to="/constituency" active-class="active">Kieskring</router-link>
      </li>
      <li>
        <router-link to="/municipality-search" active-class="active">Gemeente</router-link>
      </li>
      <li>
        <router-link to="/select-residence" active-class="active">Woonplaats</router-link>
      </li>
      <li>
        <router-link to="/stations" active-class="active">Stembureau</router-link>
      </li>
    </ul>
  </aside>
</template>




<script>
import { useRoute } from 'vue-router'

const route = useRoute()


</script>
