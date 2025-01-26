<template>
  <div @click.stop="" class="user-rate-box">
    <el-rate :key="entityId" v-model="rateData" :allow-half="true" @change="userRateHandle" :disabled="!entityId"></el-rate>
  </div>
</template>

<script>

export default {
  name: 'RateLabel',
  components: {},
  props: {
    rate: null,
    libraryId: null,
    entityId: null,
    type: null,
  },
  data() {
    return {
      inited: false,
      rateData: null
    };
  },

  watch: {
    rate() {
      this.rateData = this.rate ? this.rate : 0
    },
  },
  mounted() {
    this.rateData = this.rate ? this.rate : 0
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    tagSize() {
      return this.$store.state.screen.isTouchMode ? "mini" : "small"
    },
  },
  created() {
  },

  methods: {
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.libraryId,
        entityId: this.entityId,
        rate: this.rateData,
        type: this.type,
      })
    },
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/Var.scss';

</style>
<style>

</style>

