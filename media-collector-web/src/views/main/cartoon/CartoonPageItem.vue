<template>
  <div class="cartoonPage-item"
       @contextmenu.prevent="contextMenu(cartoonPageData)"
       :style="{padding:padding+'px'}"
       v-loading="loading">
    <div style="display: block;background: rgba(0,0,0,0.38);"
         :style="{width:'100%',height:0,paddingBottom:heightRate+'%'}" v-if="!active"></div>
    <cover-image
        :src="cartoonPageData.isVideo?`/resource/movieFile/${cartoonPageData.id}/poster/byte?width=${imgWidth}`:`/resource/cartoon/${cartoonPageData.cartoonId}/${cartoonPageData.uuid}/byte?width=${imgWidth}`"
        class="poster"
        ref="imageBox"
        v-if="active&&cartoonPageData.id"
        :height-rate="heightRate"
        :lazy="posterLazy"
        :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
        :resize-image-width="resizeCoverImageWidth"
        :lazy-distance="lazyDistance">

      <template #mask="{status:{isHover}}">
        <template v-if="isHover||isSelected">
          <div class="mask" :class="{selectMode:isSelected}" @click="showCartoon">
            <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
               @click.stop="selectItem"></i>
          </div>
          <div style="position: absolute;bottom: 0;left: 0;right: 0;background: #aaa;border-radius: 2px;height: 4px"
               v-if="cartoonPageData.viewed===-1&&cartoonPageData.viewedPercent&&cartoonPageData.viewedPercent>0&&cartoonPageData.viewedPercent<1">
            <div style="position: absolute;bottom: 0;top:0;left: 0;background: #ffa500;border-radius: 2px;"
                 :style="{width:cartoonPageData.viewedPercent*100+'%'}"></div>
          </div>
        </template>
      </template>
    </cover-image>
    <template v-if="showTitle && active">
      <el-tooltip popper-class="tooltip-box" effect="dark" :content="cartoonPageData.title" placement="top"
      >
        <div class="one-line">
          <div class="land"></div>
          <span class="text">{{ cartoonPageData.title }}</span>
        </div>
      </el-tooltip>

    </template>

  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import '@/styles/CartoonPageItem.scss'


export default {
  name: 'cartoonPage-item',
  components: {CoverImage,},
  props: {
    /**
     * 影片信息
     */
    cartoonPage: Object,
    padding: {
      type: Number,
      default: 10
    },
    imgWidth: {
      type: Number,
      default: 360,
    },
    /**
     * 是否活跃（是否需要渲染）
     */
    active: {
      type: Boolean,
      default: true
    },
    resizeCoverImageWidth: {
      type: Number,
      default: 360
    },
    coverImagePaintHandleFun: Function,
    /**
     * 是否延迟加载封面
     */
    posterLazy: {
      type: Boolean,
      default: true
    },
    lazyDistance: {
      type: Number,
      default: 200
    },
    showSelectBtn: {
      type: Boolean,
      default: true
    },
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 150,
    },
    //是否禁用图片点击事件
    preventClickEvent: {
      type: Boolean,
      default: false
    },
    showTitle: {
      type: Boolean,
      default: true
    },
  },
  data() {
    return {
      cartoonPageData: {
        posterUrl: null,
        previewUrl: null,
        title: null,
        id: null,
        edit: false,
        isVideo: false,
        viewed: null,
        lastViewTime: null,
        episodeName: null
      },
      libraryId: null,
      matchMovieDialog: false,
      loading: false,
      cartoonPageDetail: {lastViewPageId: null},
      pageList: []
    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    /**
     * 选择模式
     */
    isSelectMode() {
      return this.$store.state.multipleSelectHeader.selectedIdList.length > 0;
    },
    /**
     * 当前是否呗选中
     */
    isSelected() {
      return this.$store.state.multipleSelectHeader.type === 22 && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.cartoonPage.id) >= 0;
    },
  },
  watch: {
    cartoonPage() {
      this.cartoonPageData = Object.assign(this.cartoonPageData, this.cartoonPage)
    },
  },
  created() {
  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.cartoonPageData = Object.assign(this.cartoonPageData, this.cartoonPage)
  },
  methods: {
    async refresh() {
      console.debug("cartoonPage refresh");
      this.loading = true;
      let result = await this.$http.get('/cartoonPage/info/' + this.cartoonPage.id, {})
      if (result.data) {
        this.cartoonPageData = Object.assign(this.cartoonPageData, result.data);
        this.$emit("update:cartoonPage",result.data)
      }
      this.loading = false;
    },
    showCartoon() {
      if (this.preventClickEvent) {
        return;
      }


      if (!this.isSelectMode) {
        if (this.cartoonPageData.isVideo) {
          this.$playerEvent.$emit("play", {
            movieFileId: this.cartoonPage.id,
            // playList: this.playList
          });
        } else {
          this.$viewerEvent.$emit("play", {
            cartoonId: this.cartoonPage.cartoonId,
            viewerUuid: this.cartoonPage.uuid,
          })
        }
      } else {
        this.selectItem();
      }

    },
    refreshEventFun(item) {
      if (item.subEvent !== 'cartoonPage') {
        return;
      }
      if (item.payload !== this.cartoonPage.id) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.refresh();
    },
    selectItem() {
      this.$emit("select", this.cartoonPage, this.isSelected);
      this.$store.dispatch('multipleSelectHeader/select', {entity: this.cartoonPage, isToggle: true});
    },

    contextMenu(cartoonPage) {
      this.$contextmenu({
        items: [
          {
            label: "设为封面",
            divided: false,
            onClick: () => {
              console.debug(cartoonPage)
              this.$http.post("/cartoonPage/cover/" + cartoonPage.id);
            }
          },
          {
            label: cartoonPage.isFavorite ? "取消收藏" : "收藏",
            divided: false,
            onClick: async () => {
              console.debug(cartoonPage)
              try {
                if (cartoonPage.isFavorite) {
                  await this.$http.post("/user/favorite/cancel/cartoonPage/" + cartoonPage.id);
                } else {
                  await this.$http.post("/user/favorite/add/cartoonPage/" + cartoonPage.id);
                }
                this.init();
              } finally {
                this.loading = false
              }
            }
          },

          {
            label: "刷新",
            divided: false,
            onClick: async () => {
              console.debug(cartoonPage)
              try {
                await this.$http.post("/cartoon/page/operate/refresh/" + cartoonPage.id);
                this.init();
              } finally {
                this.loading = false
              }
            }
          },
          // {
          //   label: "下载",
          //   divided: false,
          //   onClick: async () => {
          //     console.debug(cartoonPage)
          //     this.$refs.imageBox.downloadImage(cartoonPage.fileName.substring(0, cartoonPage.fileName.lastIndexOf(".")));
          //   }
          // },

          {
            label: "下载原图",
            divided: false,
            onClick: async () => {
              console.log("this.cartoonPage", this.cartoonPage);
              let res = (await this.$http.post(`/resource/download/cartoon/page/${this.cartoonPage.id}`)).data;
              console.debug(res);
              window.open(`/resource/download/cartoon/page/${this.cartoonPage.id}?token=${res}`);
              // let link = document.createElement("a");
              //
              //
              // let downloadUrl = URL.createObjectURL(blob);
              // link.download = fileName + "." + imageType;
              // link.href = downloadUrl;
              // link.click();
            }
          },
          {
            label: "重新下载",
            divided: false,
            disabled: cartoonPage.source !== 1,
            onClick: () => {
              console.debug(cartoonPage)
              this.$http.post("/cartoonPage/download/" + cartoonPage.id);
            }
          },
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

</style>
