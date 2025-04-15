<template>
  <div class="sidebar">
    <aside class="sidebar">
      <ul>
        <li>Provincies</li>
        <li>Kieskring</li>
        <li>
          <router-link to="/gemeente" @click.native="setLevel('municipal')">Gemeente</router-link>
        </li>
        <li>Woonplaats</li>
        <li>Stembureau</li>
      </ul>
    </aside>
  </div>
</template>

<script>
export default {
  name: 'Sidebar',
  methods: {
    setLevel(level) {
    }
  }
};
</script>

<style scoped>

</style>