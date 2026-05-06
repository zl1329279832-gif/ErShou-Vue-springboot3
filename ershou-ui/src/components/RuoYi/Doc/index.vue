<template>
  <div>
    <svg-icon icon-class="question" @click="goto" />
  </div>
</template>

<script>
export default {
  name: 'ershouDoc',
  data() {
    return {
      url: 'http://doc.ershou.vip/ershou-vue'
    }
  },
  methods: {
    goto() {
      window.open(this.url)
    }
  }
}
</script>