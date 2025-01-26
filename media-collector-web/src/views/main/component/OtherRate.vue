<template>
  <div style="display: inline-flex;gap: 20px;padding-bottom: 5px;padding-top: 5px;padding-right: 20px">
    <div class="tmdb-rate rate-box" v-if="entityDetail.tmdbRate" style="cursor: pointer" @click="openUrl(tmdbUrl)">
      <img src="@/assets/tmdbLogo.svg" width="40px" style="width: 100%;height: 20px">
      <el-progress type="circle" :width="40" :stroke-width="3" :format="format" :percentage="parseInt((this.entityDetail.tmdbRate/10*100).toFixed(0))"></el-progress>
    </div>

    <div class="douban-rate rate-box" v-if="entityDetail.doubanRate" style="cursor: pointer" @click="openUrl(doubanUrl)">
      <img src="@/assets/douban.png" width="40px" style="width: 100%;height: 20px">
      <el-progress type="circle" :width="40" :stroke-width="3" :format="format" :percentage="parseInt((this.entityDetail.doubanRate/10*100).toFixed(0))"
                   color="#0f0"></el-progress>
    </div>

    <div class="imdb-rate rate-box" v-if="entityDetail.imdbRate" style="cursor: pointer" @click="openUrl(imdbUrl)">
      <img src="@/assets/imdbLogo.svg" width="40px" style="width: 100%;height: 20px">
      <el-progress type="circle" :width="40" :stroke-width="3" :format="format" :percentage="parseInt((this.entityDetail.imdbRate/10*100).toFixed(0))"
                   color="#ff0"></el-progress>
    </div>
    <div class="dmm-rate rate-box" v-if="entityDetail.dmmRate" style="cursor: pointer" @click="openUrl(dmmUrl)">
      <img src="@/assets/dmm.png" width="40px" style="width: 100%;height: 20px">
      <el-progress type="circle" :width="40" :stroke-width="3" :format="format" :percentage="parseInt((this.entityDetail.dmmRate/5*100).toFixed(0))"
                   color="#000"></el-progress>
    </div>
    <div class="fc2-rate rate-box" v-if="entityDetail.fc2Rate">
      <img src="@/assets/fc2Logo.png" width="40px" style="width: 100%;height: 20px">
      <el-progress type="circle" :width="40" :stroke-width="3" :format="format" :percentage="parseInt((this.entityDetail.fc2Rate/5*100).toFixed(0))"
                   color="#f00"></el-progress>
    </div>
  </div>
</template>

<script>

export default {
  name: 'OtherRate',
  components: {},
  props: {
    entityDetail: {
      type: Object,
      default: () => {
        return {}
      }
    },
    tvDetail: {
      type: Object,
      default: () => {
        return {}
      }
    },
  },
  data() {
    return {
      inited: false,
    };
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

    dmmUrl() {
      if (this.entityDetail.isMovie) {
        if (this.entityDetail.scraperType === 7) {
          return `https://www.dmm.co.jp/mono/dvd/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 8) {
          return `https://www.dmm.co.jp/mono/anime/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 9) {
          return `https://www.dmm.co.jp/rental/ppr/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 10) {
          return `https://www.dmm.co.jp/dc/doujin/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 12) {
          return `https://www.dmm.co.jp/mono/doujin/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 13) {
          return `https://www.dmm.co.jp/digital/anime/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 14) {
          return `https://www.dmm.co.jp/digital/videoa/-/detail/=/cid=${this.entityDetail.dmmId}/`
        } else if (this.entityDetail.scraperType === 15) {
          return `https://www.dmm.co.jp/monthly/animech/-/detail/=/cid=${this.entityDetail.dmmId}/`
        }
      }
    },
    doubanUrl() {
      if (this.entityDetail.isMovie) {
        return `https://movie.douban.com/subject/${this.entityDetail.doubanId}/`;
      } else {
        return `https://movie.douban.com/subject/${this.entityDetail.doubanId}/`
      }
    },
    tmdbUrl() {
      if (this.entityDetail.isMovie) {
        return `https://www.themoviedb.org/movie/${this.entityDetail.tmdbId}`;
      } else {
        return `https://www.themoviedb.org/tv/${this.entityDetail.tmdbId}`;
      }
    },
    imdbUrl() {
      if (this.entityDetail.isMovie) {
        return `https://imdb.com/title/${this.entityDetail.imdbId}/`
      } else {
        return `https://imdb.com/title/${this.entityDetail.imdbId}/`
      }
    },
  },
  created() {
  },
  mounted() {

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


}

</style>
<style>
.rate-box {
  .el-progress__text {
    font-size: 14px !important;
  }
}


</style>

