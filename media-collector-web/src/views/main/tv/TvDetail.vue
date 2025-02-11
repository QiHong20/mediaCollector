<template>
  <div class="tv-detail-box detail-box"
       ref="detailBox"
       :style="{padding:isSmallScreen?'5px 5px -5px 5px':'20px 20px -20px 20px'}" v-loading.body="!inited">

    <header-container></header-container>
    <div class="content">
      <tv-info ref="tv" :data="tvDetail" :key="tvDetail.id+tvDetail.updateTime"
               v-if="tvDetail.id&&inited"></tv-info>
      <transition name="el-fade-in">
        <div v-if="showSeason&&inited&&seasonList.length>0" class="info-item">
          <div class="title">季</div>
          <custom-virtual-scroller
              class="scroller"
              :items="seasonList"
              :direction="'horizontal'"
              remark="季"
              :remark-line-amount="2"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-season-item
                  :tv-season="item"
                  :key="item.id"
                  :active="active"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :img-width="imgWidth"
                  :show-play-btn="!isTouchMode"
                  :show-second-desc="true"
                  :second-desc-custom="'共'+item.episodeAmount+'集'"
                  route-mode="push"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-season-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>

      <transition name="el-fade-in">
        <div v-if="showTvActor&&inited&&tvActorList.length>0" class="info-item">
          <div class="title">主演</div>
          <custom-virtual-scroller
              class="scroller"
              :items="tvActorList"
              :direction="'horizontal'"
              remark="主演"
              :poster-rate="150"
              :remark-line-amount="2"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-actor-item
                  :actor="item"
                  :key="item.id"
                  :active="active"
                  :img-width="imgWidth"
                  :library-id="tvDetail.libraryId"
                  :cover-image-paint-handle-fun="actorPaintFunHandle"
              ></tv-actor-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>

      <transition name="el-fade-in">
        <div v-if="showRelationActor&&inited&&sameActorTvs.tvList.length>0" class="info-item">
          <div class="title">更多{{ sameActorTvs.actorName }}</div>
          <custom-virtual-scroller
              class="scroller"
              :items="sameActorTvs.tvList"
              :direction="'horizontal'"
              remark="更多"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-item :tv="item"
                       :key="item.id"
                       :active="active"
                       :show-select-btn="false"
                       :show-edit-btn="!isTouchMode"
                       :img-width="imgWidth"
                       :show-play-btn="!isTouchMode"
                       route-mode="replace"
                       :cover-image-paint-handle-fun="paintFunHandle"></tv-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showRelation&&inited&&relationTvList.length>0" class="info-item">
          <div class="title">相似类型影片</div>
          <custom-virtual-scroller
              class="scroller"
              :items="relationTvList"
              :direction="'horizontal'"
              remark="相似类型影片"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  :img-width="imgWidth"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  route-mode="replace"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showRelationName&&inited&&relationNameTvList.length>0" class="info-item">
          <div class="title">相似名称影片</div>
          <custom-virtual-scroller
              class="scroller"
              :items="relationNameTvList"
              :direction="'horizontal'"
              remark="相似名称影片"
              :poster-rate="posterRate"
              :viewRef="$refs.detailBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-item
                  :tv="item"
                  :key="item.id"
                  :active="active"
                  :img-width="imgWidth"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :show-play-btn="!isTouchMode"
                  route-mode="replace"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>
    </div>
  </div>
</template>

<script>
import TvItem from "./TvItem"
import TvSeasonItem from "./TvSeasonItem"
import draggable from 'vuedraggable'
import TvActorItem from "../component/ActorItem"
import TvInfo from "../component/TvInfo";
import generateHandle from "@/utils/ImagePaint";
import {awaitTime, DEFAULT_TV_DETAIL, graceReplaceList, secondToTime} from "@/utils/FunUtils";
import {debounce} from "throttle-debounce";
import MovieActorItem from "@/views/main/component/ActorItem.vue";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";

const DEFAULT_SAME_MOVIES = {tvList: [], actorName: null};
export default {
  name: 'landing-page',
  components: {
    HeaderContainer,
    CustomVirtualScroller, MovieActorItem, TvInfo, TvActorItem, TvItem, TvSeasonItem, draggable
  },
  props: {},
  data() {
    return {
      tvId: null,
      inited: false,
      tvDetail: Object.assign({}, DEFAULT_TV_DETAIL),
      //演员列表
      tvActorList: [],
      //相关影片
      relationTvList: [],
      //相似名称影片
      relationNameTvList: [],
      //演员相关影片
      sameActorTvs: Object.assign({}, DEFAULT_SAME_MOVIES),
      seasonList: [],
      privewActive: "",
      showTvActor: false,
      showRelation: false,
      showSeason: false,
      showRelationName: false,
      showRelationActor: false,
      paintFunHandle: generateHandle(2, this.isDestroyed),
      actorPaintFunHandle: generateHandle(1, this.isDestroyed),
      paintFfmpegFunHandle: generateHandle(2, this.isDestroyed),
      num: 1,
      handlePartSort: debounce(2000, () => {
        this.updatePartSort();
      }, {atBegin: false}),
      secondToTime,

    }
  },
  computed: {
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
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
    if (this.$route.query.tvId) {
      this.tvId = parseInt(this.$route.query.tvId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.tvId = this.$route.query.tvId ? parseInt(this.$route.query.tvId) : null;
      this.init()
    },

  },

  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.init()
  },
  methods: {
    refreshEventFun(item) {
      if (item.subEvent !== 'tv') {
        return;
      }
      if (item.payload !== this.tv.id) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.init();
    },
    edit() {
      this.$refs.tv.edit();
    },
    load() {
      console.debug('load')
    },
    async init() {
      this.inited = false;
      await awaitTime(0);
      let tvId = this.tvId;

      await this.initData()
      await this.initDetail(tvId);

    },
    async initData() {
      this.showRelation = false;
      // await awaitTime(0);
      this.showRelationActor = false
      // await awaitTime(0);
      this.showTvActor = false
      // await awaitTime(0);
      this.showRelationName = false
      // await awaitTime(0);
      this.sameActorTvs = Object.assign({}, DEFAULT_SAME_MOVIES)
      // await awaitTime(0);
    },
    async initDetail(tvId) {


      let res = await this.$http.post('/tv/info/' + tvId, {needInfo: true, needRelation: true, needActor: true})
      this.tvDetail = res.data
      this.showSeason = true;
      this.seasonList = this.tvDetail.seasons;
      this.$store.dispatch('background/changeBackground', `/api/resource/tv/${this.tvDetail.id}/background/byte`);

      await this.getTvActor(tvId)
      // await this.getMoreSameActor(tvId)
      await this.getRelationTvList(tvId)
      await this.getRelationNameTvList(tvId)
      this.inited = true;
      this.$refs.detailBox.scrollTop = 0
    },

    isDestroyed() {
      return this._isDestroyed;
    },

    async getTvActor(tvId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvId !== this.tvId) return Promise.reject();
      // let res = await this.$http.post('/tv/actor/list/' + tvId)
      await graceReplaceList(this.tvActorList, this.tvDetail.actorShowList, true)
      // await awaitTime(0)
      this.showTvActor = true;

    },
    async getMoreSameActor(tvId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvId !== this.tvId) return Promise.reject();
      let res = await this.$http.post('/tv/list/moreSameActor/' + tvId)
      this.sameActorTvs.actorName = res.data.actorName
      await graceReplaceList(this.sameActorTvs.tvList, res.data.tvList, true)
      // await awaitTime(0)
      this.showRelationActor = true;
    },
    async getRelationTvList(tvId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvId !== this.tvId) return Promise.reject();
      // let res = await this.$http.post('/tv/list/relation/' + tvId)
      // this.relationTvList = res.data
      await graceReplaceList(this.relationTvList, this.tvDetail.relationList, true)
      // await awaitTime(0)
      this.showRelation = true;
    },
    async getRelationNameTvList(tvId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvId !== this.tvId) return Promise.reject();
      // let res = await this.$http.post('/tv/list/sameName/' + tvId)
      await graceReplaceList(this.relationNameTvList, this.tvDetail.sameNameList, true)
      // await awaitTime(0)
      this.showRelationName = true;
    },
  }
}

</script>

<style lang="scss">
@import '@/styles/Var.scss';

.tv-detail-box {
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;


  .title {
    color: $labelColor;
  }

  .remark {
    color: #b0aeae;
    font-size: 8pt;
  }
}
</style>
