<template>
  <div class="cartoon-viewer" ref="list"
       style="overflow: scroll"
       @scroll="scroll"
       tabindex="-1"
       :class="viewerClass"
       @click="showControlHandle">
    <div style="width: 100%;font-size: 0" ref="pageContainer" class="page-container" v-if="viewerStatus===2" tabindex="-1">
      <template v-for="(item,index) in pageList">
        <div style="display: block;background: rgba(0,0,0);margin-left: auto;margin-right: auto;padding: 0px;"
             tabindex="-1"
             :class="'page'+item.uuid"
             :showTop="item.showTop"
             :itemheight="item.height"
             :itemwidth="item.width"
             :vwwidth="width"
             :style="{width:width+'vw',height:(item.height/item.width*width)+'vw'}">
          <!--             :style="{width:width+'vw',height:item.showHeight+'px'}">-->
          <cover-image
              :width="width+'vw'"
              :use-real-scale="true"
              :key="item.uuid"
              :padding="0"
              :resize-image-width="-1"
              v-if="isShowItem(index,item)"
              :delay-init="500"
              :jmtt-parts="item.jmttParts"
              :lazy-distance="innerHeight*5"
              :lazy="true"
              :paint-fun-handle="paintFunHandle"
              @viewed="pageView(index,arguments)"
              @loaded="imageLoaded(index,arguments)"
              :need-listen-show-event="true"
              @contextmenu.native.prevent="cartoonPageContextMenu(item)"
              :src="`/resource/cartoon/${item.cartoonId}/${item.uuid}/byte?${item.jmttParts>0?'original=true&':''}quality=1&width=${item.jmttParts>0?-1:imgWidth}`"/>
        </div>

      </template>
    </div>
    <div class="viewer-control" v-show="showControl||isThumb" v-if="viewerStatus!==1" @click.stop="hideControlHandle">
      <div class="header" @click.stop="" v-show="isShow">
        <i class="el-icon-arrow-down control-btn" @click.stop="hide"></i>
        <div class="cartoon-title" v-if="cartoon.episode||cartoon.title" @click.stop="showInfo">
          {{ cartoon.episode }}{{ cartoon.title }}
        </div>
        <i class="el-icon-full-screen control-btn" @click.stop="fullScreen" @touchstart.stop.prevent="fullScreen"></i>
        <i class="el-icon-close control-btn close-btn" @click.stop="closeViewer" @touchstart.stop.prevent="closeViewer"></i>
      </div>
      <div class="content" v-show="isShow">
        <div class="content-top">
          <div class="info-box">
            <cartoon-info :data="cartoon" :show-play-btn="false" :key="cartoon.id" v-if="cartoon.id&&showCartoonInfo"></cartoon-info>
          </div>
          <div @click.stop="" style="height: 100%">
            <el-slider
                v-model="width"
                :step="1"
                :min="1"
                vertical
                :show-tooltip="false"
                :style="{height:'100%'}"
                @change="initPageShowHeight"
                height="100%"
                :max="100">
            </el-slider>
          </div>
        </div>
        <div class="content-bottom">
          <cartoon-preview :curr-index="currIndex" v-if="showPreview" :key="cartoonId" :parent-ref="$refs.list" :page-list="pageList" :cartoon-id="cartoonId"/>
        </div>
      </div>
      <div class="cartoon-viewer-control-footer" @click.stop="">
        <!--        最小化才显示-->

        <div style="width: 75px;flex-grow: 0">
          <cover-image
              v-if="uuid"
              :src="`/resource/cartoon/${cartoonId}/${uuid}/byte?width=360`"
              :use-real-scale="false"
              :padding="0"
              :delay-init="500"
              :lazy="true"
              :height-rate="75"
              :key="uuid"
              @click.native.stop="footerClick">
          </cover-image>
        </div>
        <div class="operate-box">
          <i class="iconfont control-btn icon-shangyiji" @click.stop="previous"></i>

          <i class="el-icon-d-arrow-left control-btn" @click.stop="backward"></i>
          <div class="page-index"> {{ nowShowIndex + 1 }}/{{ pageList.length }}</div>
          <i class="el-icon-d-arrow-right control-btn" @click.stop="forward"></i>
          <i class="iconfont control-btn icon-xiayiji" @click.stop="next"></i>
          <i class="el-icon-close control-btn close-btn" @click.stop="closeViewer" @touchstart.stop.prevent="closeViewer"></i>
        </div>
        <div class="setting-box" v-show="!(isThumb&&isSmallScreen)">
          <!--          <i class=" el-icon-s-fold control-btn" @click.stop="showPlayList"></i>-->
          <i class=" icon-album control-btn iconfont " @click.stop="showPreviewBox"></i>
          <!--          <i class=" el-icon-s-operation control-btn" @click.stop="showOperation"></i>-->
        </div>
      </div>

    </div>
  </div>

</template>

<script>
import {debounce} from "throttle-debounce";
import generateHandle from "@/utils/ImagePaint";
import '@/styles/cartoonViewer/CartoonViewer.scss'
import CartoonInfo from "@/views/main/component/CartoonInfo";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {getImageWidth} from "@/utils/RenderUtils";

import {RecycleScroller} from 'vue-virtual-scroller'
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import Vue from "vue";
import CartoonPreview from "@/views/main/component/cartoonViewer/CartoonPreview.vue";
import CoverImage from "@/views/main/component/CoverImage";

export default {
  name: 'CartoonViewer',
  components: {CoverImage, CartoonPreview, RecycleScroller, CustomVirtualScroller, CartoonInfo},
  props: {
    previewImgWidth: {
      type: Number,
      default: 180,
    }
  },
  data() {
    return {
      inited: false,
      //状态 1 隐藏 2 显示 3 略缩
      viewerStatus: 1,
      movieFileInfo: [],
      width: this.$store.state.screen.isSmallScreen ? 100 : 50,
      showControl: false,
      showPreview: false,
      showCartoonInfo: false,
      /**
       * 当前正在看的页的index
       */
      nowShowIndex: 0,
      reportView: debounce(2000, (page, index) => {
        console.debug("debounce", page, index, this.cartoon);
        if (this.cartoon.id) {
          this.$http.post(`/user/entity/viewing`, {
            libraryId: this.cartoon.libraryId,
            entityId: this.cartoon.id,
            viewPoint: page.id

          });
        }
      }, {atBegin: false}),
      paintFunHandle: generateHandle(2, this.isDestroyed),
      cartoonId: null,
      cartoon: {episode: null},
      pageList: [],
      //当前正在看的pageUuid
      uuid: null,
      currPage: null,
      currIndex: null,
      isFullScreen: false,
      nowScrollTop: 0,
    }
  },
  computed: {
    isShow() {
      return this.viewerStatus === 2;
    },
    viewerClass() {
      let clazz = {thumb: this.isThumb, hide: this.viewerStatus === 1}
      clazz[`is-touch-mode`] = this.isTouchMode;
      clazz[`is-small-screen`] = this.isSmallScreen;

      return clazz
    },
    isThumb() {
      return this.viewerStatus === 3
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    imgWidth() {
      let innerWith = this.$store.state.screen.innerWidth;
      return getImageWidth(innerWith);
    },

  },
  watch: {
    innerWidth() {
      this.initPageShowHeight(true);
    }
  },
  beforeDestroy() {
    this.removeListener();
  },
  mounted() {
    this.removeListener();
    this.initEventListener();
  },
  methods: {
    showPreviewBox() {
      this.showPreview = !this.showPreview;
    },
    next() {

    },
    backward() {
      // if (this.nowShowIndex <= 0) {
      //   return;
      // }
      // this.scrollToUuidPage(this.pageList[this.nowShowIndex - 1].uuid)
      this.scrollToLastPage();
    },
    forward() {
      // if (this.nowShowIndex >= this.pageList.length - 1) {
      //   return;
      // }
      // this.scrollToUuidPage(this.pageList[this.nowShowIndex + 1].uuid)
      this.scrollToNextPage()
    },
    previous() {

    },
    footerClick() {
      if (this.viewerStatus === 3) {
        this.viewerStatus = 2
        this.$viewerEvent.$emit("play", {
          cartoonId: this.cartoonId,
          viewerUuid: this.uuid
        })
      }
    },
    showInfo() {
      this.showCartoonInfo = !this.showCartoonInfo
    },
    scroll(e) {
      // console.log(e);
      console.debug(e.srcElement.scrollTop, e.target.scrollTop)
      this.nowScrollTop = e.srcElement.scrollTop;
    },
    /**
     * 是否显示
     * @param index 第几个
     * @param item 元素
     */
    isShowItem(index, item) {
      if (item.showTop > (this.nowScrollTop - this.innerHeight * 10) && item.showTop < this.nowScrollTop + this.innerHeight * 10) {
        return true;
      }
      return false;
    },
    fullScreen() {
      if (this.isFullScreen) {
        this.isFullScreen = false;
        document.exitFullscreen();
      } else {
        this.isFullScreen = true;
        this.$refs.list.requestFullscreen();
      }

    },
    closeViewer() {
      if (this.isFullScreen) {
        document.exitFullscreen()
      }
      this.viewerStatus = 1;
      this.pageList.splice(0, 999999)
      this.cartoonId = null;
      this.cartoon.id = null;
    },

    removeListener() {
      this.$viewerEvent.$off("keydown")
      this.$viewerEvent.$off("play")
    },
    closeALlOperation() {
      this.showCartoonInfo = false;
      this.showPreview = false;
    },
    async playEvent({viewerUuid, cartoonId}) {

      if (this.isDestroyed()) {
        return;
      }
      this.showCartoonInfo = false;
      console.log("开始播放漫画", {viewerUuid, cartoonId}, this.cartoon.id);
      this.viewerStatus = 2;
      this.uuid = viewerUuid
      this.cartoonId = cartoonId
      this.showControl = false;
      if (this.cartoon.id !== this.cartoonId) {
        await this.init();
        this.closeALlOperation()
      } else {
        if (viewerUuid) {
          await this.scrollToUuidPage(viewerUuid);
        }
      }

      console.log("开始播放漫画end", {viewerUuid, cartoonId}, this.cartoon.id);
    },
    async keydownEvent(e) {

      if (this.isDestroyed()) {
        return;
      }
      if (this.viewerStatus !== 2) {
        return;
      }
      //空格键
      if (e.keyCode === 32) {
        // this.videoToggle();
      }
      //方向键左
      if (e.keyCode === 37) {
        // this.backward();
      }
      //方向键上
      if (e.keyCode === 38) {
        this.scrollToLastPage();
      }
      //方向键右
      if (e.keyCode === 39) {
        // this.forward();
      }
      //方向键下
      if (e.keyCode === 40) {
        this.scrollToNextPage();
      }

      console.debug(this.viewerStatus, e);
    },
    initEventListener() {
      this.$playerEvent.$on("keydown", this.keydownEvent);

      this.$viewerEvent.$on("play", this.playEvent)

    },
    cartoonPageContextMenu(cartoonPage) {
      console.debug(cartoonPage);
      if (this.loading) {
        return;
      }
      this.$contextmenu({
        items: [
          {
            label: cartoonPage.isFavorite ? "取消收藏" : "收藏",
            divided: false,
            onClick: () => {
              console.debug(cartoonPage)
              try {
                if (cartoonPage.isFavorite) {
                  this.$http.post("/user/favorite/cancel/cartoonPage/" + cartoonPage.id);
                } else {
                  this.$http.post("/user/favorite/add/cartoonPage/" + cartoonPage.id);

                }
              } finally {
                this.loading = false
              }
            }
          },
          {
            label: "下载原图",
            divided: false,
            onClick: async () => {
              console.log("this.cartoonPage", cartoonPage);
              let res = (await this.$http.post(`/resource/download/cartoon/page/${cartoonPage.id}`)).data;
              console.debug(res);
              window.open(`/resource/download/cartoon/page/${cartoonPage.id}?token=${res}`);
              // let link = document.createElement("a");
              //
              //
              // let downloadUrl = URL.createObjectURL(blob);
              // link.download = fileName + "." + imageType;
              // link.href = downloadUrl;
              // link.click();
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
    hide() {
      if (this.isFullScreen) {
        document.exitFullscreen()
      }
      this.viewerStatus = 3
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    pageView(index) {
      console.info(`page viewed ${index}`, this.pageList.length)
      this.nowShowIndex = index;
      let viewedPage = this.pageList[index];
      this.currPage = viewedPage;
      this.currIndex = index;
      this.uuid = viewedPage.uuid;
      this.reportView(viewedPage, index);
      if (index === this.pageList.length - 1) {
        // 上报该漫画已看消息
        this.$http.post(`/user/entity/cartoon/viewed/${this.cartoon.id}`)
      }
    },
    imageLoaded(index, emitArguments) {
      let childImageComponent = emitArguments[0]
      let viewedPage = this.pageList[index];

      console.debug("childImageComponent is ", childImageComponent)
      if (!viewedPage.width && !viewedPage.height) {
        this.$http.post(`/cartoonPage/updateWH`, {
          id: viewedPage.id,
          width: childImageComponent.realWidth,
          height: childImageComponent.realHeight
        })

      }
    },
    showControlHandle() {
      console.debug(this.$store.state.app);
      this.showControl = true
      setTimeout(() => {
        // this.$refs["list"].focus();
        console.debug(document.activeElement);
      }, 100)


    },
    hideControlHandle() {
      console.debug(this.$store.state.app);
      this.showControl = false
      setTimeout(() => {
        // this.$refs["list"].focus();
        this.$refs["pageContainer"].focus();
        console.debug(document.activeElement);
      }, 100)
    },
    /**
     *
     * @param needBack 是否需要移动至当前播放点
     */
    initPageShowHeight(needBack = true) {
      let nowHeight = 0;
      for (let v of this.pageList) {
        let showHeight = this.innerWidth * (v.height / v.width) * (this.width / 100)
        Vue.set(v, "showHeight", showHeight);
        Vue.set(v, "showTop", nowHeight);
        nowHeight += showHeight;
      }
      if (needBack) {
        let currUuid = this.uuid;
        setTimeout(() => {
          this.scrollToUuidPage(currUuid)
        }, 500)
      }
    },
    async init() {
      this.inited = false
      let res = await this.$http.post(`/cartoon/info/${this.cartoonId}`, {needInfo: true, needPreview: true})
      let tempCartoon = Object.assign({}, res.data);
      console.debug("tempCartoon is", tempCartoon);
      if (tempCartoon.type === 2) {
        //判断是否有上一次浏览点
        if (tempCartoon.lastViewPageId) {
          let resChild = await this.$http.post(`/cartoon/info/${tempCartoon.lastViewPageId}`, {
            needInfo: true,
            needPreview: true
          })
          tempCartoon = Object.assign({}, resChild.data);
        } else {
          let resChild = await this.$http.post(`/cartoon/info/${tempCartoon.episodeList[0].id}`, {
            needInfo: true,
            needPreview: true
          })
          tempCartoon = Object.assign({}, resChild.data);
        }
      }

      let pageList = tempCartoon.pageList
          .filter(v => !v.isVideo)
          .map(v => Object.assign({edit: false}, v));


      console.debug("pageList is ", pageList);
      let viewUuid = null;
      if (this.uuid) {
        viewUuid = this.uuid;
      } else {
        if (tempCartoon.lastViewPageId) {
          let lastPageIndex = pageList.findIndex(v => v.id === tempCartoon.lastViewPageId);
          if (lastPageIndex >= 0) {
            viewUuid = pageList[lastPageIndex].uuid
          }
        }
      }
      this.pageList = pageList
      this.initPageShowHeight(false)
      console.info("viewUuid is ", viewUuid);

      this.cartoon = Object.assign(this.cartoon, tempCartoon);
      await this.scrollToUuidPage(viewUuid)
      this.inited = true
    },

    scrollToUuidPage(viewUuid) {
      console.log("scrollToUuidPage===========", viewUuid)
      if (this.viewerStatus === 3) {
        this.viewerStatus = 2;
      }
      return new Promise(resolve => {
        if (viewUuid) {
          setTimeout(() => {
            this.$refs["list"].querySelector(`.page${viewUuid}`).scrollIntoView();
            resolve()
          }, 500);
        } else {
          setTimeout(() => {
            if (this.pageList.length > 0) {
              this.$refs["list"].querySelector(`.page${this.pageList[0].uuid}`).scrollIntoView();
            }
            resolve()
          });
        }
      });

    },
    scrollToLastPage() {
      if (this.nowShowIndex === 0) {
        return;
      }
      setTimeout(() => {
        this.$refs["list"].scrollBy({
          top: -window.innerHeight * 0.8,
          left: 0,
          behavior: "smooth" // 平滑滚动效果
        });
      }, 1)
    },
    scrollToNextPage() {
      if (this.isDestroyed()) {
        return;
      }
      if (this.nowShowIndex === this.pageList.length - 1) {
        return;
      }
      console.log(this.$refs["list"], this)
      setTimeout(() => {
        this.$refs["list"].scrollBy({
          top: window.innerHeight * 0.8,
          left: 0,
          behavior: "smooth" // 平滑滚动效果
        });
      }, 1)

    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },


  }
}
</script>
