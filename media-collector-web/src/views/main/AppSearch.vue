<template>

  <el-dropdown trigger="click"
               ref="searchDropdown"
               placement="bottom-start"
               class="search-dropdown"
               :disabled="disableDropdown">
    <el-input :size="isSmallScreen?'mini':'medium'"
              v-model="keyword"
              :searchWidth="searchWidth"
              :key="innerWidth"
              class="header-search"
              @input="search"
              :class="{'is-small-screen':isSmallScreen}"
              @keyup.enter.native.prevent="search"
    ></el-input>

    <el-dropdown-menu slot="dropdown" class="search-result-dropdown-menu">
      <div class="search-result-box search-dropdown-page"
           :class="{'is-small-screen':isSmallScreen}"
           :style="{width:isSmallScreen?(innerWidth-100)+'px':(searchWidth+'px'),maxHeight:innerHeight/2+'px'}">
        <div style="flex-direction: column;flex-grow: 1;overflow: auto">
          <template v-if="!isSearching">
            <template v-if="searchResults.length>0">
              <template v-for="item in searchResults">
                <search-item :item="item" @doneHide="$refs.searchDropdown.hide()"></search-item>
              </template>
            </template>
            <template v-else>
              <div class="search-no-result">
                没有找到包含“{{ keyword }}”的结果
              </div>
            </template>
          </template>
          <template v-else>
            <app-loading :min-height="40"></app-loading>
          </template>
        </div>
        <div class="more-box" v-if="searchResults.length>0" style="flex-grow: 0">
          <el-button @click="showMore">查看更多结果</el-button>
        </div>
      </div>


    </el-dropdown-menu>

  </el-dropdown>

</template>

<script>


import CoverImage from "@/views/main/component/CoverImage.vue";
import router from "@/router";
import SearchItem from "@/views/main/component/SearchItem.vue";
import AppLoading from "@/views/main/AppLoading.vue";

export default {
  name: 'AppSearch',
  components: {AppLoading, SearchItem, CoverImage},
  data() {
    return {
      tab: null,
      disableDropdown: false,
      searchResultVisible: false,

    }
  },
  beforeDestroy() {
  },
  mounted() {
    this.disableDropdown = this.$route.path.indexOf("main/search") >= 0
  },
  created() {
  },
  watch: {
    $route() {
      console.log("this.$route", this.$route);
      this.disableDropdown = this.$route.path.indexOf("main/search") >= 0
    },

  },
  computed: {
    searchWidth() {
      console.info("this.innerWidth", this.innerWidth)
      return (this.innerWidth > (500 + 100) ? 500 : (this.innerWidth - 230))
    },
    isSearching() {
      return this.$store.state.appSearch.isSearching;
    },
    searchResults() {
      return this.$store.state.appSearch.searchResult;
    },
    keyword: {
      get() {
        return this.$store.state.appSearch.keyword
      },
      set(v) {
        this.$store.dispatch("appSearch/search", {
          keyword: v,
          type: this.disableDropdown ? this.$store.state.appSearch.type : null,
          libraryId: this.disableDropdown ? this.$store.state.appSearch.libraryId : null,
        })
      }
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },

  },
  methods: {
    showMore() {
      router.push({
        path: "/main/search",
      });
    },
    search() {
      this.$refs.searchDropdown.show();
    },


  }
}
</script>
<style lang="scss" scoped>
</style>

