<template>
  <div class="recommend-box entity-box" ref="recommendBox" style="overflow: auto">

    <transition name="el-fade-in"
                v-if="continueMovieList.length>0||continueCartoonList.length>0||continueTvList.length>0">
      <div class="recommend-item">
        <div class="title" style="font-size: 14pt;margin: 7px 0 7px 0;" v-show="!loadingTab">继续观看</div>
        <custom-virtual-scroller
            class="scroller"
            v-show="!loadingTab"
            :items="continueMovieList.length>0?continueMovieList:continueCartoonList.length>0?continueCartoonList:continueTvList.length>0?continueTvList:[]"
            :direction="'horizontal'"
            remark="继续观看"
            :size-property="SizeEnum.movieRecommendLine"
            :poster-rate="posterRate"
            :viewRef="$refs.recommendBox"
            :buffer="bufferHeight"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="continueMovieList.length>0">
              <movie-item
                  :key="item.id"
                  :movie="item"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  @refresh="refresh"
                  :img-width="imgWidth"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :show-play-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></movie-item>
            </template>

            <template v-if="continueCartoonList.length>0">

              <cartoon-item :cartoon="item"
                            :key="item.id"
                            @refresh="refresh"
                            :active="active"
                            v-if="libraryId===item.libraryId"
                            :show-select-btn="false"
                            :show-edit-btn="!isTouchMode"
                            :height-rate="posterRate"
                            :show-play-btn="!isTouchMode"
                            :cover-image-paint-handle-fun="paintFunHandle"
              ></cartoon-item>
            </template>

            <template v-if="continueTvList.length>0">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  :show-select-btn="false"
                  @refresh="refresh"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>


            </template>


          </template>

        </custom-virtual-scroller>
      </div>
    </transition>
    <transition name="el-fade-in"
                v-if="lastAddMovieList.length>0||lastAddCartoonList.length>0||lastAddTvList.length>0">
      <div class="recommend-item" v-show="!loadingTab">
        <div class="title" v-if="type===1">最近添加的电影</div>
        <div class="title" v-if="type===2">最近添加的电视剧</div>
        <div class="title" v-if="type===3">最近添加的漫画</div>

        <custom-virtual-scroller
            class="scroller"
            :items="lastAddMovieList.length>0?lastAddMovieList:lastAddTvList.length>0?lastAddTvList:lastAddCartoonList.length>0?lastAddCartoonList:[]"
            :direction="'horizontal'"
            remark="继续观看"
            :size-property="SizeEnum.movieRecommendLine"
            :poster-rate="posterRate"
            :viewRef="$refs.recommendBox"
            :buffer="bufferHeight"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="lastAddMovieList.length>0">
              <movie-item
                  :key="item.id"
                  :movie="item"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  @refresh="refresh"
                  :show-select-btn="false"
                  :img-width="imgWidth"
                  :show-edit-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :show-play-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></movie-item>
            </template>

            <template v-if="lastAddCartoonList.length>0">

              <cartoon-item :cartoon="item"
                            :key="item.id"
                            @refresh="refresh"
                            :active="active"
                            v-if="libraryId===item.libraryId"
                            :show-select-btn="false"
                            :show-edit-btn="!isTouchMode"
                            :height-rate="posterRate"
                            :show-play-btn="!isTouchMode"
                            :cover-image-paint-handle-fun="paintFunHandle"
              ></cartoon-item>
            </template>

            <template v-if="lastAddTvList.length>0">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  :show-select-btn="false"
                  @refresh="refresh"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>


            </template>


          </template>

        </custom-virtual-scroller>

      </div>
    </transition>

    <transition name="el-fade-in"
                v-if="unViewedMovieList.length>0||unViewedCartoonList.length>0||unViewedTvList.length>0">
      <div class="recommend-item" v-show="!loadingTab">
        <div class="title" v-if="type===1">未播放的热门电影</div>
        <div class="title" v-if="type===2">未播放的热门电视剧</div>
        <div class="title" v-if="type===3">未观看的漫画</div>
        <custom-virtual-scroller
            class="scroller"
            :items="unViewedMovieList.length>0?unViewedMovieList:unViewedTvList.length>0?unViewedTvList:unViewedCartoonList.length>0?unViewedCartoonList:[]"
            :direction="'horizontal'"
            remark="继续观看"
            :size-property="SizeEnum.movieRecommendLine"
            :poster-rate="posterRate"
            :viewRef="$refs.recommendBox"
            :buffer="bufferHeight"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="unViewedMovieList.length>0">
              <movie-item
                  :key="item.id"
                  :movie="item"
                  :active="active"
                  :img-width="imgWidth"
                  v-if="libraryId===item.libraryId"
                  @refresh="refresh"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :show-play-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></movie-item>
            </template>

            <template v-if="lastViewCartoonList.length>0">

              <cartoon-item :cartoon="item"
                            :key="item.id"
                            @refresh="refresh"
                            :active="active"
                            v-if="libraryId===item.libraryId"
                            :show-select-btn="false"
                            :show-edit-btn="!isTouchMode"
                            :height-rate="posterRate"
                            :show-play-btn="!isTouchMode"
                            :cover-image-paint-handle-fun="paintFunHandle"
              ></cartoon-item>
            </template>

            <template v-if="unViewedTvList.length>0">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  :show-select-btn="false"
                  @refresh="refresh"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>


            </template>


          </template>

        </custom-virtual-scroller>
      </div>
    </transition>

    <transition name="el-fade-in"
                v-if="lastViewMovieList.length>0||lastViewCartoonList.length>0||lastViewTvList.length>0">
      <div class="recommend-item" v-show="!loadingTab">
        <div class="title" v-if="type===1">最近播放的电影</div>
        <div class="title" v-if="type===2">最近播放的电视剧</div>
        <div class="title" v-if="type===3">最近观看的漫画</div>
        <custom-virtual-scroller
            class="scroller"
            :items="lastViewMovieList.length>0?lastViewMovieList:lastViewTvList.length>0?lastViewTvList:lastViewCartoonList.length>0?lastViewCartoonList:[]"
            :direction="'horizontal'"
            remark="继续观看"
            :size-property="SizeEnum.movieRecommendLine"
            :poster-rate="posterRate"
            :viewRef="$refs.recommendBox"
            :buffer="bufferHeight"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="lastViewMovieList.length>0">
              <movie-item
                  :key="item.id"
                  :movie="item"
                  :active="active"
                  :img-width="imgWidth"
                  v-if="libraryId===item.libraryId"
                  @refresh="refresh"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :show-play-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></movie-item>
            </template>

            <template v-if="lastViewCartoonList.length>0">

              <cartoon-item :cartoon="item"
                            :key="item.id"
                            :active="active"
                            @refresh="refresh"
                            v-if="libraryId===item.libraryId"
                            :show-select-btn="false"
                            :show-edit-btn="!isTouchMode"
                            :height-rate="posterRate"
                            :show-play-btn="!isTouchMode"
                            :cover-image-paint-handle-fun="paintFunHandle"
              ></cartoon-item>
            </template>

            <template v-if="lastViewTvList.length>0">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  v-if="libraryId===item.libraryId"
                  :show-select-btn="false"
                  @refresh="refresh"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>


            </template>


          </template>

        </custom-virtual-scroller>

      </div>
    </transition>
    <app-loading v-if="loadingTab"></app-loading>
  </div>
</template>

<script>
import MovieItem from "../movie/MovieItem"
import CartoonItem from "../cartoon/CartoonItem"
import TvItem from "../tv/TvItem"
import generateHandle from "@/utils/ImagePaint";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import AppLoading from "@/views/main/AppLoading.vue";

export default {
  name: 'MovieTab',
  components: {AppLoading, CustomVirtualScroller, MovieItem, CartoonItem, TvItem,},
  props: {
    libraryId: Number,
    //类型 1 电影 2 电视剧  3 漫画
    type: Number
  },
  data() {
    return {
      scroll: 0, // 缓存当前滚动条的位置
      continueMovieList: [],
      lastAddMovieList: [],
      lastViewMovieList: [],
      unViewedMovieList: [],
      continueCartoonList: [],
      lastAddCartoonList: [],
      lastViewCartoonList: [],
      unViewedCartoonList: [],
      continueTvList: [],
      lastAddTvList: [],
      lastViewTvList: [],
      unViewedTvList: [],
      nowLibraryId: null,
      loadingTab: false,
      queryServiceHeight: 70,
      totalMovieAmount: 0,
      bufferHeight: 500,
      paintFunHandle: generateHandle(2, this.isDestroyed),
    };
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;
    },

    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
  },
  watch: {
    libraryId() {
      console.debug("movie watch libraryId", this.libraryId, this.nowLibraryId, this._inactive)
      if (this.nowLibraryId !== this.libraryId && !this._inactive) {
        this.init()
      }
    },
    '$store.state.websocket.newMovie.movieId'(newV, oldV) {
      console.debug("newMovie", newV, oldV);
      let newVal = this.$store.state.websocket.newMovie;
      if (this.libraryId !== newVal.libraryId || this.movieList.length > 20) {
        return;
      }
      this.$http.post('/movie/info/' + newVal.movieId, {}).then(result => {
        // this.movieList.push(Object.assign({selected:false},result.data));
        this.movieList.unshift(Object.assign({selected: false}, result.data));
      });
    }
  },
  activated() {
    console.debug("activated")
    if (this.$refs.list) {
      this.$refs.list.scrollTop = this.scroll; // 获取 dom 的scrollTop = 缓存的滚动条位置
    }
    if (this.nowLibraryId !== this.libraryId) {
      this.init();
    }

  },
  deactivated() {
    console.debug("deactivated", this)

  },
  mounted() {
    this.init()
  },
  methods: {
    isDestroyed() {
      return this._isDestroyed;
    },
    async initMovieRecommend() {
      let data = (await this.$http.post(`/movie/recommend/${this.libraryId}`, {})).data;
      console.debug(data);
      this.continueMovieList = data.continueMovieList
      this.lastAddMovieList = data.lastAddMovieList
      this.lastViewMovieList = data.lastViewMovieList
      this.unViewedMovieList = data.unViewedMovieList
    },
    async initCartoonRecommend() {
      let data = (await this.$http.post(`/cartoon/recommend/${this.libraryId}`, {})).data;
      console.debug(data);
      this.continueCartoonList = data.continueCartoonList
      this.lastAddCartoonList = data.lastAddCartoonList
      this.lastViewCartoonList = data.lastViewCartoonList
      this.unViewedCartoonList = data.unViewedCartoonList
    },
    async initTvRecommend() {
      let data = (await this.$http.post(`/tv/recommend/${this.libraryId}`, {})).data;
      console.debug(data);
      this.continueTvList = data.continueTvList
      this.lastAddTvList = data.lastAddTvList
      this.lastViewTvList = data.lastViewTvList
      this.unViewedTvList = data.unViewedTvList
    },
    refresh() {
      this.init(false)
    },
    async init(needLoading = true) {
      this.nowLibraryId = this.libraryId;
      if (needLoading) {
        this.loadingTab = true;
      }
      if (this.type === 1) {
        await this.initMovieRecommend();
      }
      if (this.type === 2) {
        await this.initTvRecommend();
      }
      if (this.type === 3) {
        await this.initCartoonRecommend();
      }
      this.loadingTab = false
    },
  }
}

</script>

<style lang="scss" scoped>


</style>
