<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="影片" name="movie">
        <el-collapse v-model="activeNames">
          <template v-for="(movieScraper,index) in movieScraperList">
            <el-collapse-item :key="index" :name="index" :title="movieScraper.name">
              <tmdb-config v-if="movieScraper.type===11"></tmdb-config>
              <jav-sox-config v-if="movieScraper.type===3"></jav-sox-config>
              <jav-moo-config v-if="movieScraper.type===2"></jav-moo-config>
              <getchu-config v-if="movieScraper.type===4"></getchu-config>
            </el-collapse-item>
          </template>
        </el-collapse>
      </el-tab-pane>
      <el-tab-pane label="漫画" name="cartoon">
        <el-collapse v-model="activeNames">
          <template v-for="(cartoonScraper,index) in cartoonScraperList">
            <el-collapse-item :key="index" :name="index" :title="cartoonScraper.name">
              <jmtt-config v-if="cartoonScraper.type===1"></jmtt-config>
            </el-collapse-item>
          </template>
        </el-collapse>
      </el-tab-pane>

    </el-tabs>

  </div>
</template>

<script>
import TmdbConfig from "./scraperEdit/TmdbConfig";
import JavSoxConfig from "./scraperEdit/JavSoxConfig";
import JavMooConfig from "./scraperEdit/JavMooConfig";
import GetchuConfig from "./scraperEdit/GetchuConfig";
import JmttConfig from "./scraperEdit/JmttConfig";

export default {
  name: 'ScraperConfig',
  components: {TmdbConfig, JavSoxConfig,JavMooConfig,GetchuConfig,JmttConfig},
  props: {},
  watch: {},
  data() {
    return {
      activeNames: null,
      movieScraperList: [],
      cartoonScraperList: [],
      libraryId: null,
      tab: "movie",
    }
  },
  created() {
  },
  mounted() {
    this.init()
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
  },
  methods: {
    async init() {
      let res = await this.$http.get('/movie/match/scraperList');
      this.movieScraperList = res.data

      let res2= await this.$http.get('/cartoon/online/scraperList');
      this.cartoonScraperList = res2.data
    },

    // open(link) {
    //   this.$electron.shell.openExternal(link)
    // }
  }
}

</script>

<style lang="scss" scoped>


</style>
