<template>
  <div class="main-box" ref="detailBox" style="overflow: auto">
    <div class="profile-container">
      <div class="view-history-box">
        <custom-virtual-scroller
            class="scroller"
            :items="viewHistory"
            :direction="'horizontal'"
            :size-property="SizeEnum.downloadTaskLine"
            remark="下载任务"
            :remark-line-amount="2"
            :poster-rate="heightRate"
            :buffer="800"
            :viewRef="$refs.detailBox"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <template v-if="item.type===1">
              <download-task-item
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
                  :img-width="imgWidth"></download-task-item>
            </template>
          </template>

        </custom-virtual-scroller>
      </div>
    </div>
    <user-edit :visible.sync="userEditVisible" @done="init"></user-edit>
  </div>
</template>

<script>
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";
import UserEdit from "@/views/main/user/UserEdit.vue";
import DownloadTaskItem from "@/views/main/download/DownloadTaskItem.vue";

export default {
  name: 'MovieMain',
  components: {
    DownloadTaskItem,
    UserEdit,
    CustomVirtualScroller,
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
