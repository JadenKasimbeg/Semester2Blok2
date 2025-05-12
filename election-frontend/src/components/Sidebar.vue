v<template>
  <div class="sidebar">
    <aside class="sidebar">
      <ul>
        <li>Provincies</li>
        <li>Kieskring</li>
        <li>
          <!-- Update the URL to include level=municipal -->
          <router-link :to="{ name: 'Parties', query: { level: 'municipal' } }">Gemeente</router-link>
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
      // This method can be used to update the level, if needed.
    }
  }
};
</script>
