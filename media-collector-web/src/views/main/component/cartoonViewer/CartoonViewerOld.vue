<template>
  <div class="cartoon-viewer" ref="list"
       style="overflow: hidden"
       :class="viewerClass"
       @click="showControlHandle">
    <div style="width: 100%;" ref="pageContainer" class="page-container" v-if="viewerStatus===2">
      <RecycleScroller
          class="scroller"
          :items="pageList"
          :gridItems="1"
          :sizeField="'showHeight'"
          ref="pageList"
          :style="{
            height: innerHeight+'px',
            minHeight:'200px'
          }"
          :buffer="innerHeight*4"
          :skipHover="true"
          :key-field="'id'"
      >
        <template v-slot="{ item,index,active }">
          <!--          <div style="display: block; background: rgba(255,0,0,0.84);" :key="item.uuid" :style="{width:'100%',height:(item.showHeight-100)+'px'}">-->
          <!--            {{ item }}-->
          <!--                 {{ item.showHeight }}-->
          <!--          </div>-->
          <!--                    {{ item.showHeight }}|||-->
          <!--                    {{ index }}-->
          <cover-image
              :class="item.showHeight+'px'"
              :width="width+'vw'"
              :use-real-scale="true"
              :key="item.uuid"
              :padding="0"
              v-if="active"
              :resize-image-width="-1"
              :jmtt-parts="item.jmttParts"
              :lazy="false"
              :paint-fun-handle="paintFunHandle"
              @viewed="pageView(index,arguments)"
              @loaded="imageLoaded(index,arguments)"
              :need-listen-show-event="true"
              @contextmenu.native.prevent="cartoonPageContextMenu(item)"
              :src="`/api/resource/cartoon/${item.cartoonId}/${item.uuid}/byte?${item.jmttParts>0?'original=true&':''}quality=1&width=${item.jmttParts>0?-1:imgWidth}`"/>
          <!--          :src="`/api/resource/cartoon/${item.cartoonId}/${item.uuid}/byte?quality=1&width=-1`"/>-->
          <!--              :src="`/api/resource/cartoon/${item.cartoonId}/${item.uuid}/stream?quality=1&width=${item.jmttParts>0?-1:imgWidth}`"/>-->
        </template>
      </RecycleScroller>
    </div>
    <div class="viewer-control" v-show="showControl||isThumb" v-if="viewerStatus!==1" @click.stop="hideControlHandle">
      <div class="header">
        <i class="el-icon-arrow-down control-btn" @click.stop="hide"></i>
        <div class="cartoon-title" v-if="cartoon.episode||cartoon.title">
          {{ cartoon.episode }}{{ cartoon.title }}
        </div>
      </div>
      <div class="content" :style="{top:headerHeight+'px'}">
        <div class="info-box">
          <cartoon-info :data="cartoon" :show-play-btn="false" :key="cartoon.id" v-if="cartoon.id"></cartoon-info>
        </div>
        <div @click.stop="">
          <el-slider
              v-model="width"
              :step="1"
              :min="1"
              vertical
              :show-tooltip="false"
              @change="initPageShowHeight"
              height="600px"
              :max="100">
          </el-slider>
        </div>
      </div>
      <div class="footer" @click.stop="">
        <custom-virtual-scroller
            class="scroller"
            :items="pageList"
            remark="漫画图片预览"
            :poster-rate="posterRate"
            :direction="'horizontal'"
            :viewRef="$refs.list"
            ref="thumbList"
            item-key="id"
        >
          <template #mask="{status:{item,imgWidth,active}}">
            <div style="width: 100%">
              <cover-image
                  v-if="active"
                  :src="`/api/resource/cartoon/${item.cartoonId}/${item.uuid}/byte?width=360`"
                  :paint-fun-handle="thumbPaintFunHandle"
                  :use-real-scale="true"
                  :padding="10"
                  :key="item.uuid"
                  @click.native.stop="scrollToUuidPage(item.uuid)"
                  :resize-image-width="imgWidth">
              </cover-image>
            </div>
          </template>
        </custom-virtual-scroller>
        <i class="el-icon-close control-btn close-btn" @click.stop="closeViewer"></i>
        <div class="page-index"> {{ nowShowIndex + 1 }}/{{ pageList.length }}</div>
      </div>

    </div>
  </div>

</template>

<script>
import CoverImage from "../component/CoverImage";
import {debounce} from "throttle-debounce";
import generateHandle from "@/utils/ImagePaint";
import '@/styles/cartoonViewer/CartoonViewer.scss'
import CartoonInfo from "@/views/main/component/CartoonInfo";
import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {getImageWidth} from "@/utils/RenderUtils";

import {RecycleScroller} from 'vue-virtual-scroller'
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import Vue from "vue";

export default {
  name: 'CartoonViewerOld',
  components: {RecycleScroller, CustomVirtualScroller, CartoonInfo, CoverImage,},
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
      thumbPaintFunHandle: generateHandle(2, this.isDestroyed),
      cartoonId: null,
      cartoon: {episode: null},
      pageList: [],
      //当前正在看的pageUuid
      uuid: null,
      currPage: null,
      currIndex: null

    }
  },
  computed: {
    posterRate() {
      if (this.$store.state.app.currentLibrary) {
        return this.$store.state.app.currentLibrary.posterRate;
      }
      return undefined;

    },
    viewerClass() {
      let clazz = {thumb: this.isThumb, hide: this.viewerStatus === 1}
      clazz[`cartoon-footer-height-${this.footerHeight}px`] = true;
      clazz[`cartoon-header-height-${this.headerHeight}px`] = true;
      clazz[`cartoon-size-slider-height-${this.sliderHeight}px`] = true
      clazz[`is-touch-mode`] = this.isTouchMode;
      clazz[`is-small-screen`] = this.isSmallScreen;

      return clazz
    },
    isThumb() {
      return this.viewerStatus === 3
    },
    footerHeight() {
      if (this.isTouchMode) {
        return 75;
      }
      return 150;
    },
    headerHeight() {
      return 30;
    },
    sliderHeight() {
      return this.innerHeight - this.headerHeight - this.footerHeight;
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
  watch: {},
  created() {
    this.initEventListener();
  },
  mounted() {

  },
  methods: {
    closeViewer() {
      this.viewerStatus = 1;
      this.pageList.splice(0, 999999)
      this.cartoonId = null;
      this.cartoon.id = null;
    },


    initEventListener() {
      this.$viewerEvent.$off("keydown")
      this.$playerEvent.$on("keydown", async (e) => {
        if (this.viewerStatus !== 2) {
          return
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
      });
      this.$viewerEvent.$off("play")
      this.$viewerEvent.$on("play", async (data) => {
        console.log("开始播放漫画", data, this.cartoon.id);
        this.viewerStatus = 2;
        this.uuid = data.viewerUuid
        this.cartoonId = data.cartoonId
        if (this.cartoon.id !== this.cartoonId) {
          await this.init();
        } else {
          if (data.viewerUuid) {
            await this.scrollToUuidPage(data.viewerUuid);
          }
        }

        console.log("开始播放漫画end", data, this.cartoon.id);
      })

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
          }
        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },
    hide() {
      this.viewerStatus = 3
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    pageView(index) {
      console.debug(`page viewed ${index}`, this.pageList.length)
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
      this.scrollToUuidThumbPage(this.uuid)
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
    initPageShowHeight() {
      console.log("刷新每页高度")
      this.pageList.forEach(v => {
        // Vue.set(v, "showHeight", Math.floor(this.innerWidth * (v.height / v.width) * (this.width / 100) - 4.7));
        Vue.set(v, "showHeight", Math.floor(this.innerWidth * (v.height / v.width) * (this.width / 100)) + 0.5);
      })
    },
    async init() {
      this.inited = false
      let res = await this.$http.post(`/cartoon/info/${this.cartoonId}`, {needInfo: true, needPreview: true})
      let tempCartoon = Object.assign({}, res.data);
      console.debug("tempCartoon is", tempCartoon);
      if (tempCartoon.type === 2) {
        //判断是否有上一次浏览点
        if (tempCartoon.lastViewPageId) {
          let resChild = await this.$http.post(`/cartoon/info/${tempCartoon.lastViewPageId}`, {needInfo: true})
          tempCartoon = Object.assign({}, resChild.data);
        } else {
          let resChild = await this.$http.post(`/cartoon/info/${tempCartoon.episodeList[0].id}`, {needInfo: true})
          tempCartoon = Object.assign({}, resChild.data);
        }
      }

      let pageList = tempCartoon.pageList.map(v => Object.assign({edit: false}, v));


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
      this.initPageShowHeight()
      this.cartoon = Object.assign(this.cartoon, tempCartoon);
      await this.scrollToUuidPage(viewUuid)
      this.inited = true
    },
    scrollToUuidThumbPage(viewUuid) {
      return new Promise(resolve => {
        if (viewUuid) {
          setTimeout(() => {
            // this.$refs["thumbList"].querySelector(`.thumbPage${viewUuid}`).scrollIntoView();
            console.log("移动略缩图位置,", this.currIndex, this.$refs["thumbList"]);
            this.$refs["thumbList"].scrollToItem(this.currIndex);
            resolve()
          });
        }
      });

    },
    scrollToUuidPage(viewUuid) {
      console.log("scrollToUuidPage===========", viewUuid)
      if (this.viewerStatus === 3) {
        this.viewerStatus = 2;
      }
      return new Promise(resolve => {
        if (viewUuid) {
          setTimeout(() => {
            this.$refs["pageList"].scrollToItem(this.pageList.findIndex(v => v.uuid === viewUuid));
            // this.$refs["pageList"].scrollToPosition(700000);
            // this.$refs["list"].querySelector(`.page${viewUuid}`).scrollIntoView();
            resolve()
          }, 500);
        } else {
          setTimeout(() => {
            this.$refs["pageList"].scrollToItem(0);
            // this.$refs["list"].querySelector(`.page${this.pageList[0].uuid}`).scrollIntoView();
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
      if (this.nowShowIndex === this.pageList.length - 1) {
        return;
      }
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
