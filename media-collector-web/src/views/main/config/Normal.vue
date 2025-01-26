<template>
  <div class="config-box" :class="{'is-small-screen':isSmallScreen}">
    <el-tabs :tab-position="'top'" v-model="tab" type="card">
      <el-tab-pane label="常规" name="movie">
        <el-collapse v-model="activeNames">
          <el-collapse-item :key="1" name="样式设置" title="样式设置">
            <style-config></style-config>
          </el-collapse-item>
          <el-collapse-item :key="2" name="邮箱设置" title="邮箱设置">
            <email-config></email-config>
          </el-collapse-item>
        </el-collapse>
      </el-tab-pane>

    </el-tabs>

  </div>
</template>

<script>
import StyleConfig from "./normalEdit/StyleConfig";
import EmailConfig from "./normalEdit/EmailConfig";


export default {
  name: 'NormalConfig',
  components: {EmailConfig, StyleConfig},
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

      let res2 = await this.$http.get('/cartoon/online/scraperList');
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
