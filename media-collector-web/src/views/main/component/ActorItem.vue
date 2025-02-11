<template>
  <div class="actor-item"
       :class="{death:!!actorDetail.deathday}"
       :style="{padding:padding+'px'}"
       @contextmenu.prevent="actorContextMenu(actorDetail)"
       v-loading="loading">
    <!--    :trigger="(isTouchMode||isSmallScreen)?'manual':'hover'"-->
    <!--    <cover-image-->
    <!--        v-if="active&&actorDetail.actorId"-->
    <!--        :src="`/api/resource/actor/${actorDetail.actorId}/thumb/byte?width=${imgWidth}${actorDetail.thumbVersion!==1?'&version='+actorDetail.thumbVersion:''}`"-->
    <!--        :lazy="posterLazy"-->
    <!--        :delay-init="posterDelayInit"-->
    <!--        @click.native="showActorVideo"-->
    <!--        :border-radius="isCircular?'50%':undefined"-->
    <!--        :text-placeholder-font-size="40"-->
    <!--        :text-placeholder="actorDetail.name ? actorDetail.name[0] : ''"-->
    <!--        :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined">-->
    <!--    </cover-image>-->
    <el-popover
        :width="400"
        v-if="active"
        placement="right-start"
        :trigger="isTouchMode?'manual':'hover'"
        v-model="showDetail"
    >
      <div slot="reference">
        <cover-image
            v-if="active&&actorDetail.actorId"
            :src="`/api/resource/actor/${actorDetail.actorId}/thumb/byte?width=${imgWidth}${actorDetail.thumbVersion!==1?'&version='+actorDetail.thumbVersion:''}`"
            :lazy="posterLazy"
            :delay-init="posterDelayInit"
            @click.native="showActorVideo"
            :border-radius="isCircular?'50%':undefined"
            :text-placeholder-font-size="40"
            :text-placeholder="actorDetail.name ? actorDetail.name[0] : ''"
            :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined">
        </cover-image>
      </div>
      <actor-detail :actor="actorDetail"></actor-detail>
    </el-popover>
    <div class="one-line name  main-desc" v-show="showTitle" v-if="active">
      <div class="land"></div>
      <span class="text">{{ actorDetail.name }}</span>
    </div>
    <div class="one-line name second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span v-if="secondDescProperty.indexOf('bitRate')<0&&secondDescProperty.indexOf('frameRate')<0&&secondDescProperty.indexOf('Rate')>=0">
        <user-rate-label :type="9" :rate="actorDetail.userRate" :entity-id="actorDetail.id" v-if="secondDescProperty==='userRate'"></user-rate-label>
        <user-rate-label :rate="actorDetail.extendProperty" v-if="secondDescProperty==='userAvgRate'"></user-rate-label>
      </span>
      <span class="text " v-else-if="secondDescProperty!=='name'">
      {{ actorDetail.extendProperty }}

      </span>
    </div>
    <div class="role">{{ actorDetail.role }}</div>
  </div>

</template>

<script>
import CoverImage from "../component/CoverImage"
import ActorDetail from "../component/ActorDetail"
import UserRateLabel from "@/views/main/component/UserRateLabel.vue";
import RateLabel from "@/views/main/component/RateLabel.vue";

export default {
  name: 'actor-item',
  components: {RateLabel, UserRateLabel, CoverImage, ActorDetail},
  props: {
    /**
     * 演员
     */
    actor: Object,
    libraryId: Number,
    isCircular: {
      type: Boolean,
      default: true
    },
    /**
     * 是否活跃（是否需要渲染）
     */
    active: {
      type: Boolean,
      default: true
    },
    posterDelayInit: {
      type: Number,
      default: 0
    },
    padding: {
      type: Number,
      default: 0
    },
    posterLazy: {
      type: Boolean,
      default: true
    },
    /**
     * 是否选中
     */
    selected: {
      type: Boolean,
      default: false
    },
    imgWidth: {
      type: Number,
      default: 360
    },
    coverImagePaintHandleFun: Function,
    showTitle: {
      type: Boolean,
      default: true
    },
    isTv: {
      type: Boolean,
      default: true
    },
    showSecondDesc: {
      type: Boolean,
      default: false
    },
    secondDescProperty: {
      type: String,
      default: 'name'
    },

  },

  data() {
    return {
      isSelected: false,
      isSelectMode: false,
      loading: false,
      showMask: true,
      actorDetail: {
        name: null,
        role: null,
        thumbVersion: null,
        alias: null,
        detailUrl: null,
        id: null,
        actorId: null,
        deathday: null,
        thumbResourceUuid: null
      },
      showDetail: false
    }
  },
  computed: {
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
  },
  watch: {
    async showDetail() {
      console.debug(12312312321, this.actorDetail)
      if (this.showDetail) {
        if (this.actorDetail.tmdbId && !this.actorDetail.alias) {
          await this.$http.post("/actor/refreshInfo/" + this.actorDetail.actorId, {isAsync: true});
          this.init();
        }
      }
    },
    selected() {
      this.isSelected = this.selected;
    },
    selectMode() {
      this.isSelectMode = this.selectMode;
    },

  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    console.debug("this.actor", this.actor);
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.actorDetail = Object.assign(this.actorDetail, this.actor);
  },
  methods: {
    refreshEventFun(item) {
      if (item.subEvent !== 'actor') {
        return;
      }
      if (item.payload !== this.actor.actorId) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.init();
    },
    showActorVideo() {
      console.log(this.actorDetail);

      let type = !this.actorDetail.role ? "actor" : this.actorDetail.role.indexOf("导演") >= 0 ? "director" : this.actorDetail.role.indexOf("writer") >= 0 ? "writer" : "actor";


      if (this.isTv) {
        this.$router.push({
          path: "/main/tv",
          query: {
            queryProperty2Value: this.actorDetail.actorId,
            queryProperty2ValueName: this.actorDetail.name,
            queryProperty2: type,
            pageType: 2
          }
        });
      } else {
        this.$router.push({
          path: "/main/index",
          query: {
            queryProperty2Value: this.actorDetail.actorId,
            queryProperty2ValueName: this.actorDetail.name,
            queryProperty2: type,
            pageType: 2
          }
        });
      }

    },
    hideMask() {
      this.showMask = false;
    },
    async init() {
      let actorInfo = await this.$http.post("/actor/info/" + this.actorDetail.actorId);
      this.actorDetail = Object.assign(this.actorDetail, actorInfo.data);
    },
    actorContextMenu(actor) {
      console.debug(actor)

      let detailMenu = []
      if (actor.detailUrl) {
        detailMenu.push({
          label: "跳转详情",
          divided: false,
          onClick: () => {
            window.open(actor.detailUrl)
          }
        })
      }

      this.$contextmenu({
        items: [
          {
            label: "编辑",
            divided: false,
            onClick: async () => {
              this.$store.dispatch("actorEdit/show", {actorId: actor.actorId})
            }
          },
          {
            label: "刷新信息",
            divided: false,
            onClick: async () => {
              await this.$http.post("/actor/refreshInfo/" + actor.actorId, {});
              this.init();
            }
          },
          {
            label: "显示详情",
            divided: false,
            onClick: () => {
              this.showDetail = true
            }
          },
          ...detailMenu,
        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },


  }
}

</script>
<style lang="scss">


.actor-item {

  width: 100%;
  position: relative;
  margin: 0;
  box-sizing: border-box;

  &.death {
    filter: grayscale(100%);
  }

  .image-item {
    overflow: hidden;
    cursor: pointer;
  }


  .role {
    font-size: 9pt;
    color: #cecece;
    text-align: center;
  }

  .name {
    text-align: center;
  }

  .preview-item {
    position: absolute;
    left: 0;
  }

  .mask {
    background: rgba(0, 0, 0, 0.5);
    opacity: 0;
    position: absolute;
    top: 0;
    right: 0;
    left: 0;
    bottom: 0;

    &:hover {
      opacity: 1;
      cursor: pointer;

    }

    &.selectMode {
      opacity: 1;
    }

    .select {
      top: 10px;
      left: 10px;

      position: absolute;

      &:hover {
        color: #ff7147;
      }

      &.selected {
        color: #ff7147;
      }
    }

    .edit {
      bottom: 10px;
      left: 10px;

      position: absolute;

      &:hover {
        color: #ff7147;
      }
    }

    .play {
      //top: 50%;
      //bottom: 50%;
      //left: 50%;
      //right: 50%;
      color: rgba(143, 94, 94, 0.83);
      transform: translate(-50%, -50%);
      left: 50%;
      top: 50%;
      font-size: 50pt;
      position: absolute;

      &:hover {
        color: #ff7147;
      }
    }

    .setting {
      bottom: 10px;
      right: 10px;

      position: absolute;

      &:hover {
        color: #ff7147;
      }
    }


  }


}
</style>
