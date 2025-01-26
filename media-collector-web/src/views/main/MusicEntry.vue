<template>
  <div class="main-box">

    <div class="main-header">
      <el-link :class="{active:pageType===1}" style="margin-left: auto;padding: 5px" @click="changePage(1)">推荐的音乐
      </el-link>
      <el-link :class="{active:pageType===2}" style="padding: 5px" @click="changePage(2)">音乐</el-link>
      <el-link :class="{active:pageType===3}" style="padding: 5px" @click="changePage(3)">专辑</el-link>
      <el-link :class="{active:pageType===4}" style="padding: 5px" @click="changePage(4)">作者</el-link>
      <el-link :class="{active:pageType===5}" style="margin-right: auto;padding: 5px" @click="changePage(5)">文件夹
      </el-link>
    </div>
    <recommend :library-id="libraryId" :type="1" v-if="pageType===1&&isLogin"></recommend>
    <movie :library-id="libraryId" v-show="pageType===2" v-if="isLogin"></movie>
    <collection :library-id="libraryId" v-if="pageType===3&&isLogin"></collection>
    <actor-tab :library-id="libraryId" :is-tv="false" v-if="pageType===4&&isLogin"></actor-tab>
  </div>
</template>

<script>
import Movie from "./movie/MovieTab"
import Recommend from "./component/RecommendTab"
import ActorTab from "./component/ActorTab"
import Collection from "./collection/CollectionTab"

export default {
  name: 'MusicMain',
  components: {Movie, Collection, ActorTab, Recommend},
  props: {},
  computed: {
    isLogin() {
      return !!this.$store.state.user.token;
    },
    libraryId() {
      return this.$store.state.app.libraryId
    },
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      if (this.$route.query.pageType && this.pageType !== parseInt(this.$route.query.pageType)) {
        this.pageType = parseInt(this.$route.query.pageType)
      }
    },
  },
  data() {
    return {
      movieList: [],
      pageType: 2
    }
  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.pageType) {
      this.pageType = parseInt(this.$route.query.pageType);
    }
  },
  mounted() {
    this.init()
  },
  methods: {
    init() {

    },
    changePage(type) {
      this.pageType = type
      console.debug(this.$route)
      let newQuery = JSON.parse(JSON.stringify(this.$route.query));
      newQuery.pageType = this.pageType;
      this.$router.replace({
        query: newQuery,
      });
    },
  }
}

</script>

<style lang="scss">

</style>
