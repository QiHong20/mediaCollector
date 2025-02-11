<template>
  <div class="tv-detail-box detail-box" ref="seasonDetail"
       :style="{padding:isSmallScreen?'5px 5px -5px 5px':'20px 20px -20px 20px'}" v-loading.body="!inited">
    <header-container>
      <template #operate="{status:{}}">
        <entity-jump :jump-list="jumpList" :index="tvSeasonDetail.index" v-if="tvSeasonDetail.id"></entity-jump>
      </template>
    </header-container>
    <div class="content">
        <tv-season-info ref="tvSeason" :data="tvSeasonDetail" :key="tvSeasonDetail.id+tvSeasonDetail.updateTime"
                        v-if="tvSeasonDetail.id"></tv-season-info>
      <transition name="el-fade-in">
        <div v-if="showTvActor&&inited&&tvActorList.length>0" class="info-item">
          <div class="title">演员表</div>
          <custom-virtual-scroller
              class="scroller"
              :items="tvActorList"
              :direction="'horizontal'"
              remark="演员表"
              :poster-rate="150"
              :viewRef="$refs.seasonDetail"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-actor-item
                  :actor="item"
                  :key="item.id"
                  :active="active"
                  :img-width="imgWidth"
                  :library-id="tvSeasonDetail.libraryId"
                  :cover-image-paint-handle-fun="actorPaintFunHandle"
              ></tv-actor-item>
            </template>

          </custom-virtual-scroller>


        </div>
      </transition>

      <transition name="el-fade-in">
        <div v-if="showEpisode&&inited&&episodeList.length>0" class="info-item">
          <div class="title">共{{ episodeList.length }}集</div>
          <custom-virtual-scroller
              class="scroller"
              :items="episodeList"
              remark="集"
              :size-property="SizeEnum.tvEpisodeSize"
              :poster-rate="75"
              :viewRef="$refs.seasonDetail"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-episode-item
                  :tv-episode="item"
                  :key="item.id"
                  :img-width="imgWidth"
                  :tv-season="tvSeasonDetail"
                  :active="active"
                  :show-select-btn="false"
                  :show-edit-btn="!isTouchMode"
                  :show-second-desc="true"
                  :show-play-btn="!isTouchMode"
                  @refresh="refreshEpisodes"
                  route-mode="push"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-episode-item>
            </template>

          </custom-virtual-scroller>

        </div>
      </transition>
    </div>
  </div>
</template>

<script>
import TvEpisodeItem from "./TvEpisodeItem"
import draggable from 'vuedraggable'
import TvActorItem from "../component/ActorItem"
import TvSeasonInfo from "../component/TvSeasonInfo";
import generateHandle from "@/utils/ImagePaint";
import {awaitTime, DEFAULT_TV_SEASON_DETAIL, graceReplaceList, secondToTime} from "@/utils/FunUtils";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import TvSeasonItem from "@/views/main/tv/TvSeasonItem.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import EntityJump from "@/views/main/component/EntityJump.vue";

export default {
  name: 'landing-page',
  components: {
    EntityJump,
    HeaderContainer,
    TvSeasonItem,
    CustomVirtualScroller,
    TvSeasonInfo,
    TvActorItem,
    TvEpisodeItem,
    draggable
  },
  props: {},
  data() {
    return {
      tvSeasonId: null,
      inited: false,
      tvSeasonDetail: Object.assign({}, DEFAULT_TV_SEASON_DETAIL),
      //演员列表
      tvActorList: [],
      //相关电影
      relationTvList: [],
      //相似名称电影
      relationNameTvList: [],
      episodeList: [],
      privewActive: "",
      showTvActor: false,
      showRelation: false,
      showEpisode: false,
      showRelationName: false,
      showRelationActor: false,
      paintFunHandle: generateHandle(2, this.isDestroyed),
      actorPaintFunHandle: generateHandle(1, this.isDestroyed),
      paintFfmpegFunHandle: generateHandle(2, this.isDestroyed),
      num: 1,
      secondToTime,

    }
  },
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },

    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;
    },
    jumpList() {
      let that = this;
      let jumpList = this.tvSeasonDetail.seasons.map(v => {
        return {
          title: v.title,
          clickHandle() {
            that.$router.push({
              path: "/main/tvSeasonDetail",
              query: {
                tvSeasonId: v.id
              }
            });
          },
        }
      });
      console.log("jumpList is ", jumpList);
      return jumpList;
    },
  },
  created() {
    console.debug(this.$route);
    if (this.$route.query.tvSeasonId) {
      this.tvSeasonId = parseInt(this.$route.query.tvSeasonId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.tvSeasonId = this.$route.query.tvSeasonId ? parseInt(this.$route.query.tvSeasonId) : null;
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
      if (item.payload !== this.tvSeasonDetail.tvId) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.init()
    },
    edit() {
      this.$refs.tvSeason.edit();
    },
    load() {
      console.debug('load')
    },
    async init() {
      let tvSeasonId = this.tvSeasonId;
      await this.initData()
      await this.initDetail(tvSeasonId);

    },
    refreshEpisodes() {
      this.initDetail(this.tvSeasonId, false);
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
    },
    async initDetail(tvSeasonId, needLoading = true) {
      if (needLoading) {
        this.inited = false;
      }
      await awaitTime(0);
      let res = await this.$http.post('/tv/season/info/' + tvSeasonId, {needInfo: true, needActor: true})
      this.tvSeasonDetail = res.data
      this.showEpisode = true;
      this.episodeList = this.tvSeasonDetail.episodes;
      this.$store.dispatch('background/changeBackground', `/api/resource/tvSeason/${this.tvSeasonDetail.id}/background/byte`);
      await this.getTvSeasonActor(tvSeasonId)
      this.inited = true;
    },
    isDestroyed() {
      return this._isDestroyed;
    },

    async getTvSeasonActor(tvSeasonId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvSeasonId !== this.tvSeasonId) return Promise.reject();
      // let res = await this.$http.post('/tv/season/actor/list/' + tvSeasonId)
      await graceReplaceList(this.tvActorList, this.tvSeasonDetail.actorShowList, true)
      // await awaitTime(0)
      this.showTvActor = true;

    },
    async getRelationTvList(tvSeasonId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvSeasonId !== this.tvSeasonId) return Promise.reject();
      let res = await this.$http.post('/tv/list/relation/' + tvSeasonId)
      // this.relationTvList = res.data
      await graceReplaceList(this.relationTvList, res.data, true)
      // await awaitTime(0)
      this.showRelation = true;
    },
    async getRelationNameTvList(tvSeasonId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvSeasonId !== this.tvSeasonId) return Promise.reject();
      let res = await this.$http.post('/tv/list/sameName/' + tvSeasonId)
      await graceReplaceList(this.relationNameTvList, res.data, true)
      // await awaitTime(0)
      this.showRelationName = true;
    },

  }
}

</script>

<style lang="scss">

</style>
