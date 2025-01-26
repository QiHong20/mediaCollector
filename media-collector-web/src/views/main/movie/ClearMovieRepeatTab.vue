<template>
  <div class="movie-box entity-box" ref="viewBox">
    <header-container/>
    <complex-query :libraryId="libraryId"
                   :key="libraryId"
                   :type="'repeatMovie'"
                   :search-url="'/movie/repeat'">
      <template #list="{data:{data,isLoading,where}}">
        <el-empty :description="'没有数据...'" v-if="data.length<=0&&!isLoading">
        </el-empty>
        <app-loading v-if="isLoading"></app-loading>
        <div style="position: absolute;   top: 15px;left: 0;right: 0;">
          <multiple-select-header :entity-list="data" :library-id="libraryId"/>
        </div>
        <custom-virtual-scroller
            v-if="where.queryProperty1==='1'"
            class="scroller"
            :items="data"
            :buffer-height="innerHeight"
            :poster-rate="posterRate"
            :grid-mode="false"
            :remark-line-amount="2"
            :offset-item-height="450"
            :viewRef="$refs.viewBox"
            item-key="md5"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <el-row :key="item.md5">md5:{{ item.md5 }} 文件大小:{{ item.fileSize }}</el-row>
            <el-row :gutter="isSmallScreen?2:5" style="padding: 5px" :key="item.md5">
              <div v-for="(movie) in item.movieList"
                   :key="movie.id"
                   :style="{width: imgWidth+'px'}"
                   class="list-complete-item">
                <movie-item
                    :movie="movie"
                    :key="movie.id"
                    :show-play-btn="!isTouchMode"
                    :lazy-distance="2000"
                    :poster-lazy="false"
                    :active="active"
                    :show-select-btn="!isTouchMode"
                    :show-edit-btn="!isTouchMode"
                    :cover-image-paint-handle-fun="paintFunHandle"
                    :height-rate="posterRate"
                    :img-width="imgWidth"></movie-item>
              </div>
            </el-row>
          </template>
        </custom-virtual-scroller>

        <custom-virtual-scroller
            class="scroller"
            v-if="where.queryProperty1==='2'"
            :items="data"
            :buffer-height="innerHeight"
            :poster-rate="posterRate"
            :grid-mode="false"
            :offset-item-height="450"
            :viewRef="$refs.viewBox"
            item-key="matchedId"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <el-row :key="item.md5">matchedId:{{ item.matchedId }} title:{{ item.title }}</el-row>
            <el-row :gutter="isSmallScreen?2:5" style="padding: 5px" :key="item.matchedId">
              <div v-for="(movie) in item.movieList"
                   :key="movie.id"
                   :style="{width: imgWidth+'px'}"
                   class="list-complete-item">
                <movie-item
                    :movie="movie"
                    :key="movie.id"
                    :show-play-btn="!isTouchMode"
                    :lazy-distance="2000"
                    :poster-lazy="false"
                    :active="active"
                    :show-select-btn="!isTouchMode"
                    :show-edit-btn="!isTouchMode"
                    :cover-image-paint-handle-fun="paintFunHandle"
                    :height-rate="posterRate"
                    :img-width="imgWidth"></movie-item>
              </div>
            </el-row>
          </template>
        </custom-virtual-scroller>

        <custom-virtual-scroller
            class="scroller"
            v-if="where.queryProperty1==='3'"
            :items="data"
            :buffer-height="innerHeight"
            :poster-rate="posterRate"
            :grid-mode="false"
            :offset-item-height="450"
            :viewRef="$refs.viewBox"
            item-key="title"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <el-row :key="item.title">title:{{ item.title }}</el-row>
            <el-row :gutter="isSmallScreen?2:5" :key="item.title" style="padding: 5px;display: flex;flex-direction: row;overflow: auto">
              <div v-for="(movie) in item.movieList"
                   :key="movie.id"
                   :style="{width: imgWidth+'px'}"
                   class="list-complete-item">
                <movie-item
                    :movie="movie"
                    :key="movie.id"
                    :show-play-btn="!isTouchMode"
                    :lazy-distance="2000"
                    :poster-lazy="false"
                    :active="active"
                    :show-select-btn="!isTouchMode"
                    :show-edit-btn="!isTouchMode"
                    :cover-image-paint-handle-fun="paintFunHandle"
                    :height-rate="posterRate"
                    :img-width="imgWidth"></movie-item>
              </div>
            </el-row>
          </template>
        </custom-virtual-scroller>
        <div class="header">
          <multiple-select-header :entity-list="data" :library-id="libraryId"/>
        </div>
      </template>
    </complex-query>


  </div>
</template>

<script>
import generateHandle from "@/utils/ImagePaint";
import MovieTabItem from "@/views/main/movie/MovieTabItem.vue";
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import MovieItem from "@/views/main/movie/MovieItem.vue";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import MultipleSelectHeader from "@/views/main/component/MultipleSelectHeader.vue";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import ComplexQuery from "@/views/main/component/ComplexQuery.vue";
import AppLoading from "@/views/main/AppLoading.vue";


export default {
  name: 'ClearRepeatMovieTab',
  components: {
    AppLoading,
    ComplexQuery,
    HeaderContainer,
    MultipleSelectHeader,
    CustomVirtualScroller,
    MovieItem,
  },
  props: {},
  data() {
    return {
      itemComponent: MovieTabItem,
      movieList: [],
      libraryId: null,
      repeatList: [],
      paintFunHandle: generateHandle(3, this.isDestroyed),
      movieRenderList: []

    };
  },
  computed: {
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    posterRate() {
      return this.$store.state.app.currentLibrary.posterRate;
    },
    currentLibrary() {
      return this.$store.state.app.currentLibrary;
    },

  },
  watch: {
    async $route() {
      this.libraryId = parseInt(this.$route.query.libraryId);
    },
  },
  mounted() {
    this.libraryId = parseInt(this.$route.query.libraryId);
  },
  methods: {}
}

</script>

<style lang="scss" scoped>


</style>
