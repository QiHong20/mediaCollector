<template>
  <div class="main-box" ref="detailBox" style="overflow: auto">
    <header-container>
    </header-container>
    <div class="profile-container">
      <div class="user-info">
        <div class="user-info-head">
          <cover-image :height-rate="100" :show-border="true" style="width: 150px" border-radius="50%"
                       :text-placeholder-font-size="48" :text-placeholder="'L'"></cover-image>
        </div>
        <div class="user-info-desc">
          <div class="user-name">{{ userInfo.username }}</div>
          <div>加入于{{ userInfo.createTime }}</div>
          <div>
            <el-button @click="userEdit">编辑</el-button>
          </div>

        </div>
        <div class="user-info-history">
          <div class="user-info-history-item">
            <span class="amount">{{ userInfo.userStatistics.movieAmount }}</span><span class="amount-title">电影</span>
          </div>
          <div class="user-info-history-item">
            <span class="amount">{{ userInfo.userStatistics.tvAmount }}</span><span class="amount-title">电视剧</span>
          </div>
          <div class="user-info-history-item">
            <span class="amount">{{
                userInfo.userStatistics.tvEpisodeAmount
              }}</span><span class="amount-title">集</span>
          </div>
          <div class="user-info-history-item">
            <span class="amount">{{
                userInfo.userStatistics.cartoonAmount
              }}</span><span class="amount-title">漫画</span>
          </div>
        </div>
      </div>
      <div class="view-history-box">
        <div class="title">我的观看历史</div>
        <custom-virtual-scroller
            class="scroller"
            :items="viewHistory"
            :direction="'horizontal'"
            :size-property="SizeEnum.profileLine"
            remark="相似类型电影"
            :remark-line-amount="2"
            :poster-rate="heightRate"
            :buffer="800"
            :viewRef="$refs.detailBox"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="item.type===1">
              <movie-item
                  :key="item.entityId"
                  :movie="item"
                  :use-background="true"
                  :show-select-btn="false"
                  :active="active"
                  :show-play-btn="false"
                  :second-desc-custom="getRemark(item)"
                  :show-edit-btn="false"
                  :show-second-desc="true"
                  :cover-image-paint-handle-fun="paintFunHandle"
                  :height-rate="heightRate"
                  :img-width="imgWidth"></movie-item>
            </template>
            <template v-else-if="item.type===3">
              <tv-item :tv="item"
                       :key="item.id"
                       :poster-lazy="false"
                       :active="active"
                       :use-background="true"
                       :show-select-btn="false"
                       :second-desc-custom="getRemark(item)"
                       :show-edit-btn="false"
                       :show-play-btn="false"
                       :height-rate="heightRate"
                       :img-width="imgWidth"
                       :cover-image-paint-handle-fun="paintFunHandle"></tv-item>
            </template>
            <template v-else-if="item.type===4">
              <tv-season-item
                  :tv-season="item"
                  :key="item.id"
                  :use-background="true"
                  :active="active"
                  :show-select-btn="false"
                  :show-edit-btn="false"
                  :show-play-btn="false"
                  :second-desc-custom="getRemark(item)"
                  :height-rate="heightRate"
                  :img-width="imgWidth"
                  :cover-image-paint-handle-fun="paintFunHandle"
              ></tv-season-item>
            </template>
            <template v-else-if="item.type===5">
              <tv-episode-item
                  :key="item.id"
                  :tv-episode="item"
                  :show-edit-btn="false"
                  :context-disabled="true"
                  :show-play-btn="false"
                  :use-background="true"
                  :poster-lazy="false"
                  :show-second-desc="true"
                  :second-desc-custom="getRemark(item)"
                  :img-width="imgWidth"
                  :height-rate="heightRate"
                  ref="tv"
                  :show-select-btn="false"></tv-episode-item>
            </template>
            <template v-else-if="item.type===7">
              <cartoon-item :cartoon="item"
                            :key="item.id"
                            :img-width="imgWidth"
                            :active="active"
                            :height-rate="heightRate"
                            :show-second-desc="true"
                            :second-desc-custom="getRemark(item)"
                            :show-select-btn="false"
                            :show-edit-btn="false"
                            :show-play-btn="false"
                            :cover-image-paint-handle-fun="paintFunHandle"></cartoon-item>
            </template>

          </template>

        </custom-virtual-scroller>
      </div>
    </div>
    <user-edit :visible.sync="userEditVisible" @done="init"></user-edit>
  </div>
</template>

<script>
import HeaderContainer from "@/views/main/component/HeaderContainer.vue";
import CoverImage from "@/views/main/component/CoverImage.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";
import TvItem from "@/views/main/tv/TvItem.vue";
import CartoonItem from "@/views/main/cartoon/CartoonItem.vue";
import TvSeasonItem from "@/views/main/tv/TvSeasonItem.vue";
import TvEpisodeItem from "@/views/main/tv/TvEpisodeItem.vue";
import UserEdit from "@/views/main/user/UserEdit.vue";

export default {
  name: 'MovieMain',
  components: {
    UserEdit,
    TvEpisodeItem,
    TvSeasonItem,
    CartoonItem,
    TvItem,
    CustomVirtualScroller,
    MovieItem,
    CoverImage,
    HeaderContainer,
  },
  props: {},
  computed: {
    SizeEnum() {
      return SizeEnum
    },
    libraryId() {
      return this.$store.state.app.libraryId
    },
  },
  watch: {
    libraryId() {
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
      heightRate: 50,
      viewHistory: [],
      paintFunHandle: generateHandle(3, this.isDestroyed),
      userEditVisible: false,
      userInfo: {
        username: null,
        createTime: null,
        userStatistics: {
          movieAmount: 0,
          tvAmount: 0,
          tvEpisodeAmount: 0,
          cartoonAmount: 0,

        }
      },

    }
  },
  created() {

  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.init()
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
  },

  methods: {
    userEdit() {
      this.userEditVisible = true;
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'userInfo') {
        return;
      }
      this.init();
    },
    getRemark(item) {

      switch (item.type) {
        case 1:
          return item.year
          //电视剧
        case 3:
          return `共${item.seasonAmount}集`
          //电视剧季
        case 4:
          return `第${item.tvSeasonNumber}季·共${item.episodeAmount}集`
          //电视剧集
        case 5:
          return `第${item.tvSeasonNumber}季·第${item.tvEpisodeNumber}集 - ${item.tvEpisodeTitle}`
        case 7 :
          return `共${item.pageAmount}页`
      }

      return item.title
    },
    isDestroyed() {
      return this._isDestroyed;
    },

    async init() {
      let userInfoData = (await this.$http.get('/user/info')).data
      Object.assign(this.userInfo, userInfoData);

      let viewHistoryData = (await this.$http.get('/user/viewHistory')).data
      this.viewHistory.splice(0, 99999);
      viewHistoryData.forEach(v => this.viewHistory.push(v));
    },
  }
}

</script>

<style lang="scss">

</style>
