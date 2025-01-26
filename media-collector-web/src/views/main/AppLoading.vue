<template>
  <div class="app-loading" v-loading="true"
       :style="{'min-height':minHeight+'px' }"

       element-loading-text=""
       element-loading-background="rgba(0, 0, 0, 0)"
  >

  </div>

</template>

<script>

export default {
  name: 'AppLoading',
  components: {},
  props: {
    minHeight: {
      type: Number,
      default: 40,
    }
  },
  computed: {},
  watch: {},
  data() {
    return {}
  },
  created() {

  },
  mounted() {

  },
  methods: {}
}

</script>

<style lang="scss">
.app-loading {
  flex-grow: 1;
  overflow: hidden;
}

.app-loading svg circle {
  stroke: #ffa500 !important;
}
</style>
