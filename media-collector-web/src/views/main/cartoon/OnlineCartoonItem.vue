<template>
  <div class="online-cartoon-item" @contextmenu.prevent="contextMenu(cartoonData)" v-loading="loading"
       :class="{'is-small-screen':isSmallScreen}">
    <i class="el-icon-check downloaded" v-if="cartoon.cartoonId"></i>
    <cover-image :key="cartoonData.matchId"
                 :src="cartoonData.coverUrl"
                 v-if="active"
                 :lazy="posterLazy"
                 class="poster"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined">
      <template #mask="{status:{isLoading,isLoaded,rendered}}">
        <template v-if="isLoading||isLoaded||rendered">
        <div class="mask" :class="{selectMode:isSelected}" @click="cartoonClickHandle(cartoonData)">
        </div>
        </template>
      </template>
    </cover-image>
    <el-tooltip popper-class="tooltip-box" effect="dark" :content="cartoonData.title" placement="top">
      <div class="one-line">
        <span class="text">
        {{ cartoonData.title }}
          </span>
      </div>
    </el-tooltip>

  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"

export default {
  name: 'cartoon-item',
  components: {CoverImage},
  props: {
    /**
     * 影片信息
     */
    cartoon: Object,
    libraryId: Number,
    coverImagePaintHandleFun: Function,
    posterLazy: {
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
  },

  data() {
    return {
      cartoonData: {posterUrl: null, previewUrl: null, title: null, matchId: null},
      cartoonList: [],
      matchMovieDialog: false,
      cartoonEditDialog: false,
      isSelected: false,
      isSelectMode: false,
      loading: false,

    }
  },
  watch: {

    cartoon() {
      this.cartoonData = Object.assign(this.cartoonData, this.cartoon)
    },
    selected() {
      this.isSelected = this.selected;
    },
    selectMode() {
      this.isSelectMode = this.selectMode;
    },

  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  mounted() {
    this.isSelected = this.selected;
    this.isSelectMode = this.selectMode;
    this.cartoonData = Object.assign(this.cartoonData, this.cartoon)
  },
  methods: {
    async refresh() {
      console.debug("cartoon refresh");
      this.loading = true;
      let result = await this.$http.get('/cartoon/info/' + this.cartoon.id, {needInfo: true})

      if (result.data) {
        this.cartoonData = Object.assign(this.cartoonData, result.data);
      } else {
        this.$emit("onDelete")
      }
      this.loading = false;
    },
    selectItem() {
      // console.debug(this.isSelectMode, this.selectMode);

      this.isSelected = !this.isSelected
      this.$emit("select", this.cartoon, this.isSelected);
    },
    cartoonClickHandle(cartoon) {
      if (!this.isSelectMode) {
        if (cartoon.cartoonId) {
          this.$router.push({
            path: "/main/cartoonDetail",
            query: {
              cartoonId: cartoon.cartoonId
            }
          });
        } else {
          this.$router.push({
            path: "/main/onlineCartoonDetail",
            query: {
              matchId: cartoon.matchId,
              scraperType: cartoon.scraperType
            }
          });
        }

      } else {
        this.selectItem();
      }

    },
    contextMenu(cartoon) {

      if (this.loading) {
        return;
      }
      this.$contextmenu({
        items: [
          {
            label: "下载漫画",
            divided: false,
            disabled: cartoon.cartoonId,
            onClick: () => {
              this.$http.post("/cartoon/online/download", {
                "matchedId": this.cartoon.matchId,
                "scraperType": this.cartoon.scraperType,
                "libraryId": this.libraryId
              });
            }
          },

        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 50 // 主菜单最小宽度
      });
      return false;
    },


  }
}

</script>

<style lang="scss">

.online-cartoon-item {
  width: 100%;
  position: relative;
  margin: 0;
  padding: 5px;
  box-sizing: border-box;

  &.is-small-screen {
    padding: 2px;
  }

  .downloaded {
    color: #565656;
    position: absolute;
    right: 10px;
    top: 10px;
    font-size: 20pt;
    z-index: 999;
    background: #f00;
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
