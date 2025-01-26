<template>
  <div class="main-box">
    <div class="search-page-box">
      <div class="search-title">
        <span class="title-txt">{{ keyword }}</span>

        <div style="position: absolute;   top: 0;left: 0;right: 0;">
          <multiple-select-header :entity-list="searchResults.filter(v=>v.libraryType===currMultipleType)"/>
        </div>
      </div>

      <div class="search-tabs">
        <div class="search-tab" :class="{active:!type}" @click="searchType(null)"> 最佳结果</div>
        <div class="search-tab" :class="{active:type===3}" @click="searchType(3)"> 电影</div>
        <div class="search-tab" :class="{active:type===4}" @click="searchType(4)"> 电视剧</div>
        <div class="search-tab" :class="{active:type===5}" @click="searchType(5)"> 电视剧集</div>
        <div class="search-tab" :class="{active:type===6}" @click="searchType(6)"> 漫画</div>
        <div class="search-tab" :class="{active:type===9}" @click="searchType(9)"> 演员</div>
        <div class="search-tab" :class="{active:type===1}" @click="searchType(1)"> 类别</div>
        <div class="search-tab" :class="{active:type===7}" @click="searchType(7)"> 标签</div>
        <div class="search-tab" :class="{active:type===8}" @click="searchType(8)"> 漫画作者</div>
        <div class="search-tab" :class="{active:type===2}" @click="searchType(2)"> 合集</div>
      </div>
      <div class="search-tabs level2" v-if="type">
        <div class="search-tab" :class="{active:!libraryId}" @click="searchLibrary(null)"> 全部</div>
        <div class="search-tab" :class="{active:libraryId===library.id}" @click="searchLibrary(library.id)"
             v-show="showLibrary(library)"

             v-for="library in libraryList" :key="library.id">
          {{ library.name }}
        </div>
      </div>
      <div class="search-result-box search-page" ref="searchBox">
        <template v-if="!isSearching&&inited">
          <template v-if="searchResults.length>0">
            <custom-virtual-scroller
                class="scroller"
                :items="searchResults"
                :direction="'vertical'"
                remark="搜索结果"
                :grid-mode="false"
                :remark-line-amount="0"
                :offset-item-height="100"
                :viewRef="$refs.searchBox"
                item-key="itemId"
            >
              <template #mask="{status:{item,imgWidth,active}}">

                <search-item :item="item" :key="item.itemId" v-if="active"></search-item>
              </template>
            </custom-virtual-scroller>

            <!--            <template v-for="item in searchResults">-->
            <!--              <search-item :item="item"></search-item>-->
            <!--            </template>-->
          </template>
          <template v-else>
            <div class="search-no-result">
              没有找到包含“{{ keyword }}”的结果
            </div>
          </template>
        </template>
        <template v-else>
          <app-loading></app-loading>
        </template>

      </div>

    </div>

  </div>
</template>

<script>
import MovieTab from "./movie/MovieTab"
import Recommend from "./component/RecommendTab"
import ActorTab from "./component/ActorTab"
import Collection from "./collection/CollectionTab"
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import SearchItem from "@/views/main/component/SearchItem.vue";
import AppLoading from "@/views/main/AppLoading.vue";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";

export default {
  name: 'SearchPage',
  components: {
    MultipleSelectHeader,
    CustomVirtualScroller,
    AppLoading,
    SearchItem,
    HeaderContainer,
    MovieTab,
    Collection,
    ActorTab,
    Recommend
  },
  props: {},
  computed: {
    keyword() {
      return this.$store.state.appSearch.keyword
    },
    libraryList() {
      return this.$store.state.app.libraryList
    },

    searchResults() {
      return this.$store.state.appSearch.searchResult;
    },
    isSearching() {
      return this.$store.state.appSearch.isSearching;
    },
    /**
     * 当前多选框类型
     */
    currMultipleType() {
      return this.$store.state.multipleSelectHeader.type;
    },
    type: {
      get() {
        return this.$store.state.appSearch.type;
      },
      set(v) {
        this.$store.dispatch("appSearch/search", {keyword: this.keyword, type: v, libraryId: null})
      }
    },

    libraryId: {
      get() {
        return this.$store.state.appSearch.libraryId;
      },
      set(v) {
        this.$store.dispatch("appSearch/search", {keyword: this.keyword, type: this.type, libraryId: v})
      }
    },

  },
  watch: {},
  data() {
    return {
      inited: false
    }
  },
  created() {
  },
  mounted() {
    this.init();
  },
  methods: {
    showLibrary(library) {
      let type = this.type;
      //标签，收藏集
      if (type === 2 || type === 7) {
        return true
      }
      //类别
      if (type === 1) {
        return library.type === 1 || library === 3
      }
      //影片
      if (type === 3) {
        return library.type === 1
      }
      //电视剧，电视剧集
      if (type === 4 || type === 5) {
        return library.type === 3
      }
      //漫画，作者
      if (type === 6 || type === 8) {
        return library.type === 2
      }
      //演员
      if (type === 9) {
        return library.type === 1 || library.type === 3
      }


    },
    init() {
      setTimeout(() => {
        this.inited = true
      }, 1000)
    },
    searchType(type) {
      this.type = type;
    },
    searchLibrary(libraryId) {
      this.libraryId = libraryId;
    },
  }
}

</script>

<style lang="scss">

</style>
