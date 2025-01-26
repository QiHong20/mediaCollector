<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <div class="item"> devicePixelRatio:{{ devicePixelRatio }}</div>
    <div class="item"> 计算所得screenPpi:{{ screenPpi }}</div>
    <div class="item"> 像素宽度:{{ screenWidth }}</div>
    <div class="item"> 像素高度:{{ screenHeight }}</div>


    <div class="item"> 当前屏幕宽度:{{ realWidth }}cm</div>
    <div class="item"> 高度{{ readHeight }}cm</div>

  </div>
</template>

<script>
import {UAParser} from 'ua-parser-js';


export default {
  name: 'Test',
  components: {},
  props: {},
  watch: {},
  data() {
    return {
      activeNames: null,
      realWidth: null,
      readHeight: null,
      libraryId: null,
      screenPpi: null,
      devicePixelRatio: null,
      screenWidth: null,
      screenHeight: null,
    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  created() {
  },
  mounted() {
    const result = UAParser(navigator.userAgent);
    console.log(result);
    let screenWidthInPixels = window.screen.width;
    let screenHeightInPixels = window.screen.height;
    this.screenWidth = screenWidthInPixels
    this.screenHeight = screenHeightInPixels
    let screenPpi = window.devicePixelRatio * 96; // 假设默认PPI为96
    this.devicePixelRatio = window.devicePixelRatio
    this.screenPpi = screenPpi
    let screenWidthInCm = screenWidthInPixels / screenPpi * 2.54;
    let screenHeightInCm = screenHeightInPixels / screenPpi * 2.54;
    this.realWidth = screenWidthInCm
    this.readHeight = screenHeightInCm
  },
  methods: {}
}

</script>

<style lang="scss" scoped>
.item {
  color: #fff;
}

</style>
