<template>
  <div style="display: inline-flex;gap: 20px;">
    <div class="tmdb-rate rate-box" style="">
      <img src="@/assets/tmdbLogo.svg" style="height: 10px" v-if="type==='tmdbRate'">
      <img src="@/assets/imdbLogo.svg" style="height: 10px" v-if="type==='imdbRate'">
      <img src="@/assets/douban.png" style="height: 10px" v-if="type==='doubanRate'">
      <img src="@/assets/dmm.png" style="height: 10px" v-if="type==='dmmRate'">
      <img src="@/assets/fc2Logo.png" style="height: 10px" v-if="type==='fc2Rate'">
      <span class="rate">
        <template v-if="type==='dmmRate'">
      {{ parseInt((rate / 5 * 100).toFixed(0)) }}%
        </template>
        <template v-else>
      {{ parseInt((rate / 10 * 100).toFixed(0)) }}%
        </template>
        </span>
    </div>
  </div>
</template>

<script>

export default {
  name: 'RateLabel',
  components: {},
  props: {
    rate: null,
    type: null,
  },
  data() {
    return {
      inited: false,
    };
  },
  mounted() {

  },
  watch: {},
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
    openUrl(url) {
      window.open(url)
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    format(percentage) {
      return percentage;
    },


  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/Var.scss';

.rate-box {
  width: 40px;
  border-radius: 5px;
  cursor: default;
  display: inline-flex;
  align-items: center;

  .rate {
    color: #fff;
    height: 15px;
    line-height: 15px;
    padding-left: 2px;
    font-size: 8pt;
  }
}

</style>
<style>

</style>

