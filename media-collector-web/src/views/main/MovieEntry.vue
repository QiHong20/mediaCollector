<template>
  <div class="main-box">

    <header-container>
      <template #content="{}">
        <div class="main-header">
          <el-link :class="{active:pageType===1}" class="tab-title" @click="changePage(1)">推荐的影片
          </el-link>
          <el-link :class="{active:pageType===2}" class="tab-title" @click="changePage(2)">资料库
          </el-link>
          <el-link :class="{active:pageType===3}" class="tab-title" @click="changePage(3)">集合
          </el-link>
          <el-link :class="{active:pageType===4}" class="tab-title" @click="changePage(4)">演员
          </el-link>
        </div>
      </template>
    </header-container>
    <recommend :library-id="movieLibraryId" :type="1" v-if="pageType===1&&isLogin"></recommend>
    <movie-tab :key="movieLibraryId" :library-id="movieLibraryId" v-show="pageType===2" v-if="isLogin&&movieLibraryId"></movie-tab>
    <collection :library-id="movieLibraryId" v-if="pageType===3&&isLogin"></collection>
    <actor-tab :library-id="movieLibraryId" :is-tv="false" v-if="pageType===4&&isLogin"></actor-tab>
  </div>
</template>

<script>
import MovieTab from "./movie/MovieTab"
import Recommend from "./component/RecommendTab"
import ActorTab from "./component/ActorTab"
import Collection from "./collection/CollectionTab"
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

export default {
  name: 'MovieMain',
  components: {HeaderContainer, MovieTab, Collection, ActorTab, Recommend},
  props: {},
  computed: {
    isLogin() {
      return !!this.$store.state.user.token;
    },

    movieLibraryId() {
      return this.$store.state.app.movieLibraryId
    },
  },
  watch: {
    movieLibraryId() {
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
      // let newQuery = JSON.parse(JSON.stringify(this.$route.query));
      // newQuery.pageType = this.pageType;
      // this.$router.replace({
      //   query: newQuery,
      // });
      this.$router.push({
        query: {pageType: this.pageType}
      });
    },
    // open(link) {
    //   this.$electron.shell.openExternal(link)
    // }
  }
}

</script>

<style lang="scss">

</style>
