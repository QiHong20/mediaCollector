<template>
  <div class="tv-detail-box detail-box" ref="episodeBox"
       :style="{padding:isSmallScreen?'5px 5px -5px 5px':'20px 20px -20px 20px'}" v-loading="!inited">
    <header-container>
      <template #operate="{status:{}}">
        <entity-jump :jump-list="jumpList" :index="tvEpisodeDetail.index" v-if="tvEpisodeDetail.id"></entity-jump>
      </template>
    </header-container>
    <div class="content">
      <tv-episode-info ref="tv" :data="tvEpisodeDetail"
                       :key="tvEpisodeDetail.id+tvEpisodeDetail.updateTime"
                         v-if="tvEpisodeDetail.id"></tv-episode-info>
      <transition name="el-fade-in">
        <div v-if="showTvActor&&inited&&tvActorList.length>0" class="info-item">
          <div class="title">演员表</div>
          <custom-virtual-scroller
              class="scroller"
              :items="tvActorList"
              :direction="'horizontal'"
              remark="演员表"
              :poster-rate="150"
              :viewRef="$refs.episodeBox"
              item-key="id"
          >
            <template #mask="{status:{item,imgWidth,active}}">
              <tv-actor-item
                  :actor="item"
                  :key="item.id"
                  :active="active"
                  :img-width="imgWidth"
                  :library-id="tvEpisodeDetail.libraryId"
                  :cover-image-paint-handle-fun="actorPaintFunHandle"
              ></tv-actor-item>
            </template>

          </custom-virtual-scroller>
        </div>
      </transition>
      <transition name="el-fade-in">
        <div v-if="showTvPreview&&inited&&tvPreviewList.length>0" class="info-item">

          <el-tabs v-model="privewActive">
            <el-tab-pane :label="'预览'+(moviePreview.sort===0?'':moviePreview.sort)" :name="index+''" :key="index"
                         v-for="(moviePreview,index) in tvPreviewList">

              <custom-virtual-scroller
                  class="scroller"
                  :items="moviePreview.list"
                  :direction="'horizontal'"
                  remark="预览"
                  :poster-rate="moviePreview.width&&moviePreview.height?(Math.floor(moviePreview.height/moviePreview.width*100)):66"
                  :size-property="SizeEnum.previewLine"
                  :viewRef="$refs.episodeBox"
                  item-key="id"
              >
                <template #mask="{status:{item,imgWidth,active}}">
                  <div style="width: 100%">
                    <cover-image
                        v-if="active&&item.id"
                        :key="item.id"
                        :padding="10"
                        :src="`/api/resource/preview/${item.id}/thumb/byte?width=${imgWidth}`"
                        :float-image-src="`/api/resource/preview/${item.id}/webm/byte`"
                        :height-rate="moviePreview.width&&moviePreview.height?(Math.floor(moviePreview.height/moviePreview.width*100)):66"
                        :use-real-scale="true"
                        @contextmenu.native.prevent="tvPreviewContextMenu(item)"
                        :paint-fun-handle="paintFfmpegFunHandle">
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
          </el-tabs>
        </div>
      </transition>
    </div>
  </div>
</template>

<script>
import TvEpisodeInfo from "../component/TvEpisodeInfo";
import generateHandle from "@/utils/ImagePaint";
import {awaitTime, DEFAULT_TV_EPISODE_DETAIL, graceReplaceList, secondToTime} from "@/utils/FunUtils";
import {debounce} from "throttle-debounce";
import CoverImage from "@/views/main/component/CoverImage";
import TvActorItem from "@/views/main/component/ActorItem";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import EntityJump from "@/views/main/component/EntityJump.vue";

export default {
  name: 'landing-page',
  components: {EntityJump, HeaderContainer, CustomVirtualScroller, TvEpisodeInfo, TvActorItem, CoverImage},
  props: {
    imgWidth: {
      type: Number,
      default: 360,
    },
  },
  data() {
    return {
      tvEpisodeId: null,
      inited: false,
      tvEpisodeDetail: Object.assign({}, DEFAULT_TV_EPISODE_DETAIL),
      //预览
      tvPreviewList: [],
      //演员列表
      tvActorList: [],
      privewActive: "",
      showTvPreview: false,
      showTvActor: false,
      paintFunHandle: generateHandle(2, this.isDestroyed),
      paintFfmpegFunHandle: generateHandle(2, this.isDestroyed),
      actorPaintFunHandle: generateHandle(1, this.isDestroyed),
      num: 1,
      handlePartSort: debounce(2000, () => {
        this.updatePartSort();
      }, {atBegin: false}),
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
    jumpList() {
      let that = this;
      let jumpList = this.tvEpisodeDetail.episodes.map(v => {
        return {
          title: `第${v.number}集 - ${v.title}`,
          clickHandle() {
            that.$router.push({
              path: "/main/tvEpisodeDetail",
              query: {
                tvEpisodeId: v.id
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
    if (this.$route.query.tvEpisodeId) {
      this.tvEpisodeId = parseInt(this.$route.query.tvEpisodeId);
    }
  },
  watch: {
    libraryId() {
      this.init()
    },
    $route() {
      this.tvEpisodeId = this.$route.query.tvEpisodeId ? parseInt(this.$route.query.tvEpisodeId) : null;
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
      if (item.payload !== this.tvEpisodeDetail.tvId) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.init()
    },
    edit() {
      this.$refs.tv.edit();
    },
    load() {
      console.debug('load')
    },
    async init() {
      let tvEpisodeId = this.tvEpisodeId;
      await this.initData()
      await this.initDetail(tvEpisodeId);
    },
    updatePartSort() {
      // console.debug(this.episodeList)
      let sortData = [];
      let sort = 1;
      for (let part of this.tvPreviewList) {
        sortData.push({id: part.id, sort: sort++})
      }
      this.$http.post('/tv/operate/video/sort', sortData)
    },
    dragEnd(/*event*/) {
      // console.debug("dragEnd", event)
      this.handlePartSort()
    },
    tvPreviewContextMenu(tvPreview) {

      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "播放",
            divided: false,
            onClick: () => {
              console.debug(tvPreview);
              this.$playerEvent.$emit("play", {movieFileId: tvPreview.movieFileId, time: tvPreview.startTime})
            }
          },
        ]
      });
      return false;
    },
    async initData() {
      this.showTvPreview = false
      // await awaitTime(0);
      this.showTvActor = false
      // await awaitTime(0);
    },
    async initDetail(tvEpisodeId) {
      this.inited = false;
      await awaitTime(0);
      let res = await this.$http.post('/tv/episode/info/' + tvEpisodeId, {
        needInfo: true,
        needActor: true,
        needPreview: true
      })
      this.tvEpisodeDetail = res.data
      this.showEpisode = true;
      this.$store.dispatch('background/changeBackground', `/api/resource/tvEpisode/${this.tvEpisodeDetail.id}/background/byte`);
      await this.getTvEpisodeActor(tvEpisodeId)
      await this.getPreviewList(tvEpisodeId)
      this.inited = true;
    },

    isDestroyed() {
      return this._isDestroyed;
    },
    async getTvEpisodeActor(tvEpisodeId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvEpisodeId !== this.tvEpisodeId) return Promise.reject();
      // let res = await this.$http.post('/tv/episode/actor/list/' + tvEpisodeId)
      await graceReplaceList(this.tvActorList, this.tvEpisodeDetail.actorShowList, true)
      // await awaitTime(0)
      this.showTvActor = true;

    },

    async getRelationTvList(tvEpisodeId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvEpisodeId !== this.tvEpisodeId) return Promise.reject();
      let res = await this.$http.post('/tv/list/relation/' + tvEpisodeId)
      // this.relationTvList = res.data
      await graceReplaceList(this.relationTvList, res.data, true)
      // await awaitTime(0)
      this.showRelation = true;
    },
    async getRelationNameTvList(tvEpisodeId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvEpisodeId !== this.tvEpisodeId) return Promise.reject();
      let res = await this.$http.post('/tv/list/sameName/' + tvEpisodeId)
      await graceReplaceList(this.relationNameTvList, res.data, true)
      // await awaitTime(0)
      this.showRelationName = true;
    },
    async getPreviewList(tvEpisodeId) {
      if (this.isDestroyed()) return Promise.reject();
      if (tvEpisodeId !== this.tvEpisodeId) return Promise.reject();
      if (!this.tvEpisodeDetail.videoFileId) {
        return;
      }

      // let res = await this.$http.post(`/movie/preview/movieFile/${this.tvEpisodeDetail.videoFileId}/list`);
      await graceReplaceList(this.tvPreviewList, this.tvEpisodeDetail.previewList, true)
      this.privewActive = "0";
      // await awaitTime(0)
      this.showTvPreview = true;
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
