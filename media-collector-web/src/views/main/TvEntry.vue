<template>
  <div class="main-box">
    <header-container>
      <template #content="{}">
        <div class="main-header">
          <el-link :class="{active:pageType===1}" class="tab-title" @click="changePage(1)">推荐的TV</el-link>
          <el-link :class="{active:pageType===2}" class="tab-title" @click="changePage(2)">资料库</el-link>
          <el-link :class="{active:pageType===3}" class="tab-title" @click="changePage(3)">集合</el-link>
          <el-link :class="{active:pageType===4}" class="tab-title" @click="changePage(4)">演员</el-link>

        </div>
      </template>
    </header-container>
    <recommend :library-id="tvLibraryId" :type="2" v-if="pageType===1&&isLogin"></recommend>
    <tv-tab :key="tvLibraryId" :library-id="tvLibraryId" v-show="pageType===2" v-if="tvLibraryId&&isLogin"></tv-tab>
    <collection :library-id="tvLibraryId" v-if="pageType===3&&isLogin"></collection>
    <actor-tab :library-id="tvLibraryId" :is-tv="true" v-if="pageType===4&&isLogin"></actor-tab>
  </div>
</template>

<script>
import TvTab from "./tv/TvTab"
import Recommend from "./component/RecommendTab"
import ActorTab from "./component/ActorTab"
import Collection from "./collection/CollectionTab"
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

export default {
  name: 'TvMain',
  components: {HeaderContainer, TvTab, Recommend, Collection, ActorTab},
  props: {},
  computed: {
    isLogin() {
      return !!this.$store.state.user.token;
    },

    tvLibraryId() {
      return this.$store.state.app.tvLibraryId
    },
  },
  watch: {
    tvLibraryId() {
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
  }
}

</script>

<style lang="scss">

</style>
