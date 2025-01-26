<template>
  <div class="main-box">
    <header-container>
      <template #content="{}">
        <div class="main-header">
          <el-link :class="{active:pageType===1}" class="tab-title" @click="changePage(1)">推荐的</el-link>
          <el-link :class="{active:pageType===2}" class="tab-title" @click="changePage(2)">资料库</el-link>
          <el-link :class="{active:pageType===3}" class="tab-title" @click="changePage(3)">集合</el-link>
          <el-link :class="{active:pageType===4}" class="tab-title" @click="changePage(4)">收藏</el-link>
          <el-link :class="{active:pageType===5}" class="tab-title" @click="changePage(5)">最新</el-link>

        </div>
      </template>
    </header-container>
    <recommend :library-id="cartoonLibraryId" :type="3" v-if="pageType===1&&isLogin"></recommend>
    <cartoon-tab :key="cartoonLibraryId" :library-id="cartoonLibraryId" v-show="pageType===2" v-if="cartoonLibraryId&&isLogin"></cartoon-tab>
    <collection :library-id="cartoonLibraryId" v-if="pageType===3&&isLogin"></collection>
    <cartoon-page-favorite-tab :key="cartoonLibraryId+'4'" :library-id="cartoonLibraryId" v-show="pageType===4"
                               v-if="pageType===4&&isLogin&&cartoonLibraryId"></cartoon-page-favorite-tab>
    <online-cartoon :library-id="cartoonLibraryId" v-if="pageType===5&&isLogin"></online-cartoon>
    <!--    <collection :library-id="libraryId" v-show="pageType===3&&isLogin"></collection>-->
  </div>
</template>

<script>
import CartoonTab from "./cartoon/CartoonTab"
import Recommend from "./component/RecommendTab"
import CartoonPageFavoriteTab from "./cartoon/CartoonPageFavoriteTab"
import OnlineCartoon from "./cartoon/OnlineCartoonTab"
import Collection from "@/views/main/collection/CollectionTab.vue";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

export default {
  name: 'CartoonEntry',
  components: {HeaderContainer, Collection, CartoonTab, Recommend, OnlineCartoon, CartoonPageFavoriteTab},
  props: {},
  computed: {
    isLogin() {
      return !!this.$store.state.user.token;
    },
    cartoonLibraryId() {
      return this.$store.state.app.cartoonLibraryId
    },
  },
  watch: {
    cartoonLibraryId() {
      this.init()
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
