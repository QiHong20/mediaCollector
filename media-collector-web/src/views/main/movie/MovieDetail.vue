<template>
  <div class="movie-detail-box detail-box"
       ref="detailBox"
       :style="{padding:isSmallScreen?'5px 5px -5px 5px':'20px 20px -20px 20px'}"
       v-loading.body="!inited">
    <header-container></header-container>
    <div class="content">
      <movie-info ref="movie"
                  :data="movieDetail"
                  :show-play-btn="!isTouchMode"
                  :height-rate="posterRate"
                  :key="movieDetail.id+movieDetail.updateTime"
                  v-if="movieDetail.id&&inited"></movie-info>
      <transition name="el-fade-in">
        <div v-if="showMovieActor&&inited&&movieActorList.length>0" class="info-item">
          <div class="title">主演</div>
          <custom-virtual-scroller
              class="scroller"
              :items="movieActorList"
              :size-property="SizeEnum.actorLine"
              :direction="'horizontal'"
              remark="主演"
              :poster-rate="150"
              :buffer="bufferHeight"
              :remark-line-amount="3"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-actor-item
                  :key="item.id"
                  :actor="item"
                  :active="active"
                  :img-width="imgWidth"
                  :is-tv="false"
                  :library-id="movieDetail.libraryId"
                  :cover-image-paint-handle-fun="actorPaintFunHandle"
              ></movie-actor-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showMoviePreview&&inited&&moviePreviewList.length>0" class="info-item">

          <el-tabs v-model="previewActive">
            <el-tab-pane :label="'预览'+(moviePreview.sort===0?'':moviePreview.sort)" :name="index+''" :key="index"
                         v-for="(moviePreview,index) in moviePreviewList">
              <custom-virtual-scroller
                  class="scroller"
                  :items="moviePreview.list"
                  :poster-rate="moviePreview.width&&moviePreview.height?(Math.floor(moviePreview.height/moviePreview.width*100)):66"
                  :direction="'horizontal'"
                  remark="预览"
                  :viewRef="$refs.detailBox"
                  :size-property="SizeEnum.previewLine"
                  item-key="id"
              >
                <template #mask="{status:{item,imgWidth,active}}">
                  <div style="width: 100%" :key="item.id">
                    <cover-image
                        v-if="active&&item.id"
                        :padding="0"
                        :src="`/api/resource/preview/${item.id}/thumb/byte?width=${imgWidth}`"
                        :float-image-src="`/api/resource/preview/${item.id}/webm/byte`"
                        :height-rate="moviePreview.width&&moviePreview.height?(Math.floor(moviePreview.height/moviePreview.width*100)):66"
                        :use-real-scale="true"
                        @contextmenu.native.prevent="moviePreviewContextMenu(item)"
                        :paint-fun-handle="paintFfmpegFunHandle"
                    >
                      <template slot="mask">
                        <div class="preview-time">
                          {{ secondToTime(item.startTime) }}
                        </div>
                      </template>
                    </cover-image>
                    <div style="width: 99999px;height: 0"></div>
                  </div>
                </template>

              </custom-virtual-scroller>
            </el-tab-pane>
            <el-tab-pane label="视频列表" name="视频列表">
              <div style="overflow-x: auto" v-if="previewActive==='视频列表'">
                <!--              <el-row type="flex" :gutter="isSmallScreen?2:5">-->
                <draggable v-model="moviePreviewList" @end="dragEnd" :disabled="draggableDisabled">
                  <transition-group>
                    <el-col v-for="item in moviePreviewList" :key="item.uuid" :xs="isSmallScreen?10:8" :sm="5" :md="5"
                            :lg="4.5" :xl="3"
                            style="padding-right: 3px;padding-left:3px;box-sizing: border-box">
                      <!--                                            <div style="width: 100%">-->
                      <cover-image
                          v-if="item.list"
                          :src="`/api/resource/preview/${item.list[0].id}/thumb/byte?width=${imgWidth}`"
                          :float-image-src="`/api/resource/preview/${item.list[0].id}/webm/byte`"
                          :height-rate="item.width&&item.height?(Math.floor(item.height/item.width*100)):66"
                          :use-real-scale="true"
                          @contextmenu.native.prevent="moviePreviewContextMenu(item)"
                          :paint-fun-handle="paintFfmpegFunHandle"
                      >
                        <template slot="mask">
                          <div class="preview-time">
                            序号:{{ item.sort }} 时长:{{ secondToTime(item.runtime) }}
                          </div>
                        </template>
                      </cover-image>
                      <div class="remark">原文件名:{{ item.originFileName }}</div>
                      <div style="width: 99999px;height: 0"></div>
                      <!--                                            </div>-->
                    </el-col>
                  </transition-group>
                </draggable>
                <!--              </el-row>-->
              </div>

            </el-tab-pane>


          </el-tabs>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showInterviewMovieFile&&inited&&interviewMovieFileList.length>0" class="info-item">
          <div class="title">采访片段</div>

          <custom-virtual-scroller
              class="scroller"
              :items="interviewMovieFileList"
              :direction="'horizontal'"
              remark="更多"
              :poster-rate="(interviewMovieFileList.length>0&&interviewMovieFileList[0].width&&interviewMovieFileList[0].height)?(Math.floor(interviewMovieFileList[0].height/interviewMovieFileList[0].width*100)):66"
              :size-property="SizeEnum.previewLine"
              :viewRef="$refs.detailBox"
              :buffer="bufferHeight"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-video-file-item
                  :key="item.id"
                  :active="active"
                  :movie-file="item"
                  :show-select-btn="false"
                  :show-play-btn="true"
                  :show-edit-btn="false"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="(item.width&&item.height)?(Math.floor(item.height/item.width*100)):66"
                  :img-width="imgWidth"></movie-video-file-item>
            </template>
          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showOtherMovieFile&&inited&&otherMovieFileList.length>0" class="info-item">
          <div class="title">额外的视频</div>

          <custom-virtual-scroller
              class="scroller"
              :items="otherMovieFileList"
              :direction="'horizontal'"
              remark="更多"
              :poster-rate="(otherMovieFileList.length>0&&otherMovieFileList[0].width&&otherMovieFileList[0].height)?(Math.floor(otherMovieFileList[0].height/otherMovieFileList[0].width*100)):66"
              :size-property="SizeEnum.previewLine"
              :viewRef="$refs.detailBox"
              :buffer="bufferHeight"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-video-file-item
                  :key="item.id"
                  :active="active"
                  :movie-file="item"
                  :show-select-btn="false"
                  :show-play-btn="true"
                  :show-edit-btn="false"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="(item.width&&item.height)?(Math.floor(item.height/item.width*100)):66"
                  :img-width="imgWidth"></movie-video-file-item>
            </template>
          </custom-virtual-scroller>
        </div>
      </transition>
      <template v-for="relationMovieList in relationCollectionMovieList">
        <transition name="el-fade-in" :key="relationMovieList.name">
          <div v-if="showRelationCollection&&inited&&relationCollectionMovieList.length>0" class="info-item">
            <div class="title">{{ relationMovieList.name }} 合集</div>
            <custom-virtual-scroller

                class="scroller"
                :items="relationMovieList.movieList"
                :direction="'horizontal'"
                remark="更多"
                :poster-rate="posterRate"
                :size-property="SizeEnum.movieRelationLine"
                :viewRef="$refs.detailBox"
                :buffer="bufferHeight"
                item-key="id"
            >
              <template #mask="{status:{item,imgWidth,active}}">
                <movie-item
                    :key="item.id"
                    :active="active"
                    :movie="item"
                    :show-select-btn="false"
                    :show-play-btn="!isTouchMode"
                    :show-edit-btn="!isTouchMode"
                    route-mode="replace"
                    :cover-image-paint-handle-fun="paintFunHandle"
                    :height-rate="posterRate"
                    :img-width="imgWidth"></movie-item>
              </template>
            </custom-virtual-scroller>
          </div>
        </transition>
      </template>
      <transition name="el-fade-in">
        <div v-if="showRelationActor&&inited&&sameActorMovies.movieList.length>0" class="info-item">
          <div class="title">更多{{ sameActorMovies.actorName }}</div>

          <custom-virtual-scroller
              class="scroller"
              :items="sameActorMovies.movieList"
              :direction="'horizontal'"

              remark="更多"
              :poster-rate="posterRate"
              :size-property="SizeEnum.movieRelationLine"
              :viewRef="$refs.detailBox"
              :buffer="bufferHeight"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-item
                  :key="item.id"
                  :active="active"
                  :movie="item"
                  :show-select-btn="false"
                  :show-play-btn="!isTouchMode"
                  :show-edit-btn="!isTouchMode"
                  route-mode="replace"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="posterRate"
                  :img-width="imgWidth"></movie-item>
            </template>
          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showRelation&&inited&&relationMovieList.length>0" class="info-item">
          <div class="title">相似类型电影</div>
          <custom-virtual-scroller
              class="scroller"

              :items="relationMovieList"
              :direction="'horizontal'"
              :size-property="SizeEnum.movieRelationLine"
              remark="相似类型电影"
              :poster-rate="posterRate"
              :buffer="bufferHeight"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-item
                  :key="item.id"
                  :movie="item"
                  :show-select-btn="false"
                  :active="active"
                  :show-play-btn="!isTouchMode"
                  route-mode="replace"
                  :show-edit-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="posterRate"
                  :img-width="imgWidth"></movie-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showRelationName&&inited&&relationNameMovieList.length>0" class="info-item">
          <div class="title">相似名称电影</div>

          <custom-virtual-scroller
              class="scroller"
              :items="relationNameMovieList"
              :direction="'horizontal'"
              remark="相似名称电影"
              :size-property="SizeEnum.movieRelationLine"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              :buffer="bufferHeight"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <movie-item
                  :key="item.id"
                  :active="active"
                  :movie="item"
                  :show-select-btn="false"
                  :show-play-btn="!isTouchMode"
                  route-mode="replace"
                  :show-edit-btn="!isTouchMode"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="posterRate"
                  :img-width="imgWidth"></movie-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
    </div>
  </div>
</template>

<script>
import MovieItem from "./MovieItem"
import MovieVideoFileItem from "./MovieVideoFileItem"
import draggable from 'vuedraggable'
import MovieActorItem from "../component/ActorItem"
import CoverImage from "../component/CoverImage";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

import MovieInfo from "../component/MovieInfo";
import generateHandle from "@/utils/ImagePaint";
import {awaitTime, DEFAULT_MOVIE_DETAIL, graceReplaceList, secondToTime} from "@/utils/FunUtils";
import {debounce} from "throttle-debounce";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";

const DEFAULT_SAME_MOVIES = {movieList: [], actorName: null};
export default {
  name: 'landing-page',
  components: {
    HeaderContainer,
    CustomVirtualScroller,
    CoverImage,
    MovieInfo,
    MovieActorItem,
    MovieItem,
    MovieVideoFileItem,
    draggable
  },
  props: {
    imgWidth: {
      type: Number,
      default: 360,
    },
  },
  data() {
    return {
      movieId: null,
      inited: false,
      loading: true,
      movieDetail: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      //演员列表
      movieActorList: [],
      //相关电影
      relationMovieList: [],
      //相似名称电影
      relationNameMovieList: [],
      relationCollectionMovieList: [],
      //演员相关电影
      sameActorMovies: Object.assign({}, DEFAULT_SAME_MOVIES),
      //预览
      moviePreviewList: [],
      //其他
      otherMovieFileList: [],
      //采访
      interviewMovieFileList: [],
      previewActive: "",
      showMovieActor: false,
      showRelation: false,
      showRelationName: false,
      showRelationActor: false,
      showRelationCollection: false,
      isFirst: true,
      showMoviePreview: false,
      showOtherMovieFile: false,
      showInterviewMovieFile: false,
      paintFunHandle: generateHandle(1, this.isDestroyed),
      actorPaintFunHandle: generateHandle(1, this.isDestroyed),
      paintFfmpegFunHandle: generateHandle(1, this.isDestroyed),
      num: 1,
      handlePartSort: debounce(2000, () => {
        this.updatePartSort();
      }, {atBegin: false}),
      secondToTime,
      posterHeight: 150,
      posterWidth: 100,
      posterLineAmount: 200,
      bufferHeight: 2000,
      viewWidth: 200,
      viewRef: null

    }
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    libraryId() {
      return this.$store.state.app.currentLibrary.id
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    draggableDisabled() {
      // return false;
      if (!this.sortDisabled) {
        return false;
      }
      return this.$store.state.screen.isTouchMode;
    },
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;
    },

  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.movieId) {
      this.movieId = parseInt(this.$route.query.movieId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    '$store.state.websocket.refreshMovieInfoIdList'(newVal) {
      console.debug("refreshMovieInfoIdList", newVal);
      for (let id of newVal) {
        if (id === this.movieDetail.id) {
          this.init()
        }
      }
    },
    $route() {
      this.movieId = this.$route.query.movieId ? parseInt(this.$route.query.movieId) : null;
      this.init()
    },

  },

  mounted() {
    this.viewRef = this.$refs.detailBox
    this.init()
  },
  methods: {
    edit() {
      this.$refs.movie.edit();
    },
    async init() {
      let movieId = this.movieId;
      this.inited = false;
      await awaitTime(0);
      await this.initData()
      this.viewWidth = this.$refs.detailBox.clientWidth;
      await this.initDetail(movieId);

    },
    updatePartSort() {
      // console.debug(this.episodeList)
      let sortData = [];
      let sort = 1;
      for (let part of this.moviePreviewList) {
        sortData.push({id: part.id, sort: sort++})
      }
      this.$http.post('/movie/operate/video/sort', sortData)
    },
    dragEnd(/*event*/) {
      // console.debug("dragEnd", event)
      this.handlePartSort()
    },
    moviePreviewContextMenu(moviePreview) {
      console.debug(moviePreview);
      let menu = [];
      if (!moviePreview.movieFileId) {
        menu.push({
          label: "下载",
          divided: false,
          onClick: async () => {

            let url = `/api/resource/download/movie/movieFile/${moviePreview.id}`;
            let res = (await this.$http.post(url)).data;
            console.debug(res);
            window.open(`/api/${url}?token=${res}`);

          }
        });
      }
      if (moviePreview.movieFileId) {
        if (this.movieDetail.movieFiles.filter(v => v.type === 3).length <= 0) {
          menu.push({
            label: "设为封面",
            divided: false,
            onClick: async () => {
              await this.$http.post("/movie/operate/configPoster", {
                movieId: this.movieId,
                moviePreviewId: moviePreview.id
              });

            }
          });
        }
      }
      this.$contextmenu({
        items: [
          {
            label: "播放",
            divided: false,
            onClick: () => {
              this.$playerEvent.$emit("play", {movieFileId: moviePreview.movieFileId, time: moviePreview.startTime})
            }
          },
          ...menu

        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },
    async initData() {
      // if (this.isFirst) {
      this.showRelation = false;
      // await awaitTime(0);
      this.showRelationActor = false
      this.showRelationCollection = false
      // await awaitTime(0);
      this.showMovieActor = false
      // await awaitTime(0);
      this.showMoviePreview = false
      // await awaitTime(0);
      this.showRelationName = false
      // await awaitTime(0);
      this.sameActorMovies = Object.assign({}, DEFAULT_SAME_MOVIES)
      // await awaitTime(0);
      //   this.isFirst=false
      // }

    },

    async initDetail(movieId) {
      this.loading = true;
      let res = await this.$http.post(`/movie/info/${movieId}`, {
        needInfo: true,
        needActor: true,
        needPreview: true,
        needRelation: true
      })
      this.movieDetail = res.data

      this.$store.dispatch('background/changeBackground', `/api/resource/movie/${this.movieDetail.id}/background/byte?${this.movieDetail.backgroundVersion !== 1 ? '&version=' + this.movieDetail.backgroundVersion : ''}`);
      console.log("this.viewWidth", this.viewWidth);
      await this.getMovieActor(movieId)
      await this.getPreviewList(movieId)
      await this.getOtherMovieFile(movieId)
      await this.getInterviewMovieFile(movieId)
      await this.getMoreSameActor(movieId)
      await this.getMoreSameCollection(movieId)
      await this.getRelationMovieList(movieId)
      await this.getRelationNameMovieList(movieId)
      this.$refs.detailBox.scrollTop = 0
      this.inited = true;
      await awaitTime(0);

      this.loading = false;
    },

    isDestroyed() {
      return this._isDestroyed;
    },

    async getMovieActor(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post('/movie/actor/list/' + movieId)
      // await graceReplaceList(this.movieActorList, res.data, true)
      // let res = await this.$http.post('/movie/actor/list/' + movieId)
      console.debug("getMovieActor", this.movieDetail.actorShowList)
      await graceReplaceList(this.movieActorList, this.movieDetail.actorShowList, true)
      // await awaitTime(0)
      this.showMovieActor = true;

    },
    async getMoreSameActor(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post('/movie/list/moreSameActor/' + movieId)
      console.debug("this.movieDetail.moreActorMovieList", this.movieDetail.moreActorMovieList)
      this.sameActorMovies.actorName = this.movieDetail.moreActorMovieList.actorName
      await graceReplaceList(this.sameActorMovies.movieList, this.movieDetail.moreActorMovieList.movieList, true)
      // await awaitTime(0)
      this.showRelationActor = true;
    },
    async getMoreSameCollection(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post('/movie/list/moreSameActor/' + movieId)
      console.debug("this.movieDetail.sameCollectionMovieList", this.movieDetail.sameCollectionMovieList)
      await graceReplaceList(this.relationCollectionMovieList, this.movieDetail.sameCollectionMovieList, true)
      this.showRelationCollection = true;
    },
    async getRelationMovieList(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post('/movie/list/relation/' + movieId)
      console.debug("this.movieDetail.relationMovieList", this.movieDetail.relationMovieList)
      await graceReplaceList(this.relationMovieList, this.movieDetail.relationMovieList, true)
      // await awaitTime(0)
      this.showRelation = true;
    },
    async getRelationNameMovieList(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post('/movie/list/sameName/' + movieId)
      await graceReplaceList(this.relationNameMovieList, this.movieDetail.sameNameMovieList, true)
      // await awaitTime(0)
      this.showRelationName = true;
    },
    async getPreviewList(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post(`/movie/preview/${this.movieId}/list`)
      await graceReplaceList(this.moviePreviewList, this.movieDetail.previewList, true)
      this.previewActive = "0";

      // await awaitTime(0)
      this.showMoviePreview = true;
    },
    async getOtherMovieFile(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post(`/movie/preview/${this.movieId}/list`)
      await graceReplaceList(this.otherMovieFileList, this.movieDetail.movieFiles.filter(v => v.type === 16), true)
      // await awaitTime(0)
      this.showOtherMovieFile = true;
    },
    async getInterviewMovieFile(movieId) {
      if (this.isDestroyed()) return Promise.reject();
      if (movieId !== this.movieId) return Promise.reject();
      // let res = await this.$http.post(`/movie/preview/${this.movieId}/list`)
      await graceReplaceList(this.interviewMovieFileList, this.movieDetail.movieFiles.filter(v => v.type === 15), true)
      // await awaitTime(0)
      this.showInterviewMovieFile = true;
    },
  }
}

</script>

<style lang="scss">
@import '@/styles/Var.scss';

.movie-detail-box {
  .remark {
    color: #b0aeae;
    font-size: 8pt;
  }
}
</style>
