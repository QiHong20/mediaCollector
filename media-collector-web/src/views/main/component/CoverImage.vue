<template>
  <div class="image-item"
       :style="{padding:padding+'px',borderRadius: borderRadius}"
       style="margin-left: auto;margin-right: auto"
       :class="imageClass"
       ref="image"
       @mouseenter="mouseEnter"
       @mouseleave="mouseLeave"
  >
    <div :class="{brown:background==='brown',default:background==='default'}"
         :style="{'padding-bottom':paddingBottom+'%'}"
         class="show-image"></div>
    <div class="img-canvas" :data-src="src" :style="{padding:padding+'px'}" :class="{rendered:rendered}">
      <canvas ref="canvas"
              class="image-canvas"
              :class="{border:showBorder}"
              v-if="useCanvas&&(isLoaded||rendered)"
              :style="{borderColor:this.borderColor,width:this.fullMode?(this.realHeight/this.realWidth<this.innerHeight/this.innerWidth?'auto':'100%'):(this.realHeight<=this.realWidth*this.heightRate/100?'auto':'100%'),
                height:this.fullMode?(this.realHeight/this.realWidth<this.innerHeight/this.innerWidth?'100%':'auto'):(this.realHeight<=this.realWidth*this.heightRate/100?'100%':'auto')}"/>
      <img ref="imageDom" class="image-dom"
           :class="{border:showBorder}"
           :style="{borderColor:this.borderColor}"
           v-if="!useCanvas&&(isLoading||isLoaded||rendered)"
           alt=""/>
      <template v-if="videoInited">
        <video ref="video" class="preview-item" autoplay style="width: 100%;height: auto;"
               :style="{padding:padding+'px'}"
               v-show="isShowFloatVideo||isOnlyShowVideo"></video>


      </template>
    </div>
    <template v-if="inited">
      <slot name="mask" v-bind:status="{isLoading,isLoaded,rendered,isHover:isMouseInBox}"></slot>
    </template>
    <div class="text-placeholder" v-if="textPlaceholder" :class="{show:!rendered&&textPlaceholder}"
         :style="{fontSize:textPlaceholderFontSize+'pt'}">
      {{ textPlaceholder }}
    </div>
  </div>
</template>

<script>

import {getStyle} from "element-ui/src/utils/dom";
import {throttle} from "throttle-debounce";
import {MD5} from 'crypto-js';
import {awaitTime} from "@/utils/FunUtils";

const on = (element, event, handler) => {
  if (element && event && handler) {
    element.addEventListener(event, handler, false);
  }
}
const off = (element, event, handler) => {
  if (element && event) {
    element.removeEventListener(event, handler, false);
  }
}

/**
 * 判断是否有滚动条
 */
const isScroll = (el, vertical) => {
  const determinedDirection = vertical !== null && vertical !== undefined;
  const overflow = determinedDirection
      ? vertical
          ? getStyle(el, 'overflow-y')
          : getStyle(el, 'overflow-x')
      : getStyle(el, 'overflow');
  return overflow.match(/(scroll|auto|overlay)/);
}

const getScrollContainer = (el, vertical) => {
  let parent = el;
  while (parent) {
    if ([window, document, document.documentElement].includes(parent)) {
      return window;
    }
    if (isScroll(parent, vertical)) {
      return parent;
    }
    parent = parent.parentNode;
  }

  return parent;
}

const isInContainer = (el, container, offset = 0) => {

  const elRect = el.getBoundingClientRect();
  let containerRect;

  if ([window, document, document.documentElement, null, undefined].includes(container)) {
    containerRect = {
      top: 0,
      right: window.innerWidth,
      bottom: window.innerHeight,
      left: 0
    };
  } else {
    containerRect = container.getBoundingClientRect();
  }
  return elRect.top < containerRect.bottom + offset &&
      elRect.bottom > containerRect.top - offset &&
      elRect.right > containerRect.left - offset &&
      elRect.left < containerRect.right + offset;
}


const TIME_UNIT = 50

export default {
  name: 'cover-image',
  components: {},
  props: {
    padding: {
      type: Number,
      default: 0
    },
    showBorder: {
      type: Boolean,
      default: false
    },
    borderColor: {
      type: String,
      default: '#fff'
    },
    borderRadius: {
      type: String,
      default: "unset",
    },
    textPlaceholder: String,
    textPlaceholderFontSize: {
      type: Number,
      default: 14
    },

    paintFunHandle: {
      type: Function,
      default: fun => {
        console.debug("默认实现，直接显示图片", fun);
        if (Array.isArray(fun)) {
          fun.forEach(v => setTimeout(() => {
            v().catch(e => {
              console.error(e)
            })
          }, 10))
        } else {
          setTimeout(() => {
            fun().catch(e => {
              console.error(e)
            })
          }, 10)
        }
      }
    },
    /**
     * 是否来源jmtt 并且分块
     */
    jmttParts: {
      type: Number,
      default: 0,
    },
    src: [String, Function],
    lazy: {
      type: Boolean,
      default: true
    },
    delayInit: {
      type: Number,
      default: 0
    },
    lazyDistance: {
      type: Number,
      default: 0
    },
    /**
     * 图片重绘大小 用于减少内存压力
     */
    resizeImageWidth: {
      type: Number,
      default: -1
    },

    width: {
      type: String,
      default: null
    },
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 150,
    },
    /**
     * 全部使用模式，true时 heightRate失效
     */
    fullMode: {
      type: Boolean,
      default: false,
    },
    //使用真实比例 false 则按照固定比例 heightRate 封面模式  true则加载后按照真实比例
    useRealScale: {
      type: Boolean,
      default: false,
    },
    /**
     * 是否监听显示事件
     */
    needListenShowEvent: {
      type: Boolean,
      default: false,
    },
    floatImageSrc: String
  },
  watch: {
    src() {
      if (this.src) {
        this.init()
      }
    },
    jmttParts() {
      this.init()
    },
  },
  data() {
    return {
      inited: false,
      floatVideoData: null,
      floatVideoLoading: false,
      isShowFloatVideo: false,
      mouseEnterTimer: null,
      mouseEnterTimeSum: 0,
      realHeight: null,
      realWidth: null,
      videoInited: false,
      isOnlyShowVideo: false,
      isLoading: false,
      isLoaded: false,
      rendered: false,
      showImage: true,
      tryErrorImage: null,
      subscribeObj: null,
      image: null,
      imageIsError: false,
      imageIsLoaded: false,
      imageIsAborted: false,
      isTryToDisposeImage: 0,
      intersectionObserver: null,
      isMouseInBox: false,
      axiosAbortController: new AbortController(),
      //noLeading 不立即执行 //noTrailing 不延迟执行

      lazyLoadHandler: throttle(350, this.handleLoad, {noLeading: true})
      // lazyLoadHandler: debounce(100, this.handleLoad, {atBegin: false})
      // this._lazyLoadHandler = debounce(400, false, this.handleLazyLoad);
    }
  },
  computed: {
    useCanvas() {
      return this.jmttParts > 0;
    },
    background() {
      return this.$store.state.style.background;
    },
    paddingBottom() {
      if (this.isLoaded && this.useRealScale) {
        return this.realHeight / this.realWidth * 100;
      } else {
        return this.heightRate
      }
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    imageClass() {
      let c = {}
      if (this.width) {
        c['width-' + this.width] = true
      }
      return c;
    },
  },

  mounted() {
    this.init();
  },
  beforeDestroy() {
    this.lazy && this.removeLazyLoadListener();
    this.tryToDisposeImage(9);
    this.clearTryErrorImage();
    this.releaseCanvas();
    this.tryToAbortHttpRequest();
    this.clearTimer()
    this.removeViewEventListener()
    this.subscribeObj?.unsubscribe()
  },
  updated() {
    // console.debug("updated", this.src);
    // this.handleLoad();
  },
  methods: {
    /**
     * 获取index 通过md5 取模 提高缓存命中率
     * @param src
     * @returns {number}
     */
    getServerIndex(src) {

      // 计算字符串的 MD5 哈希值
      const hash = MD5(src).toString();

// 将哈希值转换为整数
      const hashInt = parseInt(hash, 16);

// 对整数进行取模运算（mod 3）
      const modResult = hashInt % this.$store.state.app.domainList.length;
      // let length = this.$store.state.app.domainList.length;
      // let index = Math.floor(Math.random() * length);
      // console.log(index);
      // return  index
      console.debug(modResult);
      return modResult;


    },
    getSrc() {
      if (this.$store.state.app.domainList.length <= 0) {
        return this.src;
      } else {
        return this.$store.state.app.domainList[this.getServerIndex(this.src)] + "/api" + this.src;
      }
    },
    getVideoPreviewSrc() {
      if (this.$store.state.app.domainList.length <= 0) {
        return this.floatImageSrc;
      } else {
        return this.$store.state.app.domainList[this.getServerIndex(this.floatImageSrc)] + this.floatImageSrc;
      }
    },
    clearTimer() {
      if (this.isOnlyShowVideo) {
        return;
      }
      this.mouseEnterTimer && clearInterval(this.mouseEnterTimer);
      this.mouseEnterTimer = null;
      this.mouseEnterTimeSum = 0;
      this.isShowFloatVideo = false
      if (this.$refs.video) {
        this.$refs.video.pause();
      }
    },
    async showFloatVideo() {
      if (this.isOnlyShowVideo) {
        return;
      }
      if (!this.floatImageSrc || this.floatVideoLoading || this.isShowFloatVideo) {
        return;
      }
      this.floatVideoLoading = true;
      console.debug(this.floatVideoData, this.isMouseInBox)
      if (this.floatVideoData) {
        if (this.isMouseInBox) {
          this.$refs.video.currentTime = 0;
          this.$refs.video.play()
          this.isShowFloatVideo = true;
          this.floatVideoLoading = false;
        }
        return;
      }
      try {
        let res = await this.$http.imageRequest.get(this.getVideoPreviewSrc(), {
          // let res = await this.$http.imageRequest.get("http://127.0.0.1:8081/output2.webm", {
          responseType: 'blob',
          signal: this.axiosAbortController.signal
        });
        // console.debug("imageRequest", res);
        let data = res.data;

        this.showVideoWithBlob(data);
        if (this.isMouseInBox) {
          this.isShowFloatVideo = true;
        }
        this.floatVideoLoading = false;
      } catch (e) {
        console.error("video 片段 加载失败", e);

      }
    },
    async showVideoWithBlob(data) {
      // eslint-disable-next-line no-undef
      this.floatVideoData = (window.URL ? URL : webkitURL).createObjectURL(data);
      console.debug("this.floatVideoData is", this.floatVideoData)
      await awaitTime(200)
      console.debug("播放组件", this.$refs.video);
      this.$refs.video.autoplay = true;
      this.$refs.video.loop = true;
      this.$refs.video.muted = true;
      this.$refs.video.src = this.floatVideoData
      this.$refs.video.currentTime = 0;
      this.$refs.video.play()
    },

    tryToAbortHttpRequest() {
      if (!this.axiosAbortController.signal.aborted) {
        this.axiosAbortController.abort();
      }
    },
    /**
     * 下载图片
     */
    downloadImage(fileName = "image", imageType = "webp", imageQuality = 0.92) {
      let imgData
      if (this.useCanvas) {
        imgData = this.$refs.canvas.toDataURL({format: imageType, quality: imageQuality});
      } else {
        const canvas = document.createElement('canvas');
        const ctx = canvas.getContext('2d');
        // 设置 Canvas 的尺寸与图片尺寸一致
        canvas.width = this.image.width
        canvas.height = this.image.height

        // 在 Canvas 上绘制图片
        ctx.drawImage(this.image, 0, 0);

        // 获取 Canvas 的 Data URL
        imgData = canvas.toDataURL({format: imageType, quality: imageQuality});
      }
      let link = document.createElement("a");
      let blob = dataURLtoBlob(imgData);
      let downloadUrl = URL.createObjectURL(blob);
      link.download = fileName + "." + imageType;
      link.href = downloadUrl;
      link.click();

      function dataURLtoBlob(dataurl) {
        let arr = dataurl.split(','), mime = arr[0].match(/:(.*?);/)[1],
            bstr = atob(arr[1]), n = bstr.length, u8arr = new Uint8Array(n);
        while (n--) {
          u8arr[n] = bstr.charCodeAt(n);
        }
        return new Blob([u8arr], {type: mime});
      }

    },
    isDestroyed() {
      let isDestroyed = this._isDestroyed;
      // if (isDestroyed) {
      //   this.tryToAbortHttpRequest();
      // }
      return isDestroyed;
    },
    releaseCanvas() {
      if (!this.$refs.canvas) {
        return;
      }
      let d = 10
      this.$refs.canvas.width = this.$refs.canvas.width = d;
      let ctx = this.$refs.canvas.getContext("2d");
      ctx.fillRect(0, 0, d, d)
      this.$refs.canvas = null;
    },
    clearTryErrorImage() {
      this.tryErrorImage && clearInterval(this.tryErrorImage);
      this.tryErrorImage = null;
    },
    removeViewEventListener() {
      if (this.intersectionObserver) {
        this.intersectionObserver.unobserve(this.$refs.image)
        this.intersectionObserver.disconnect()
      }
    },
    initViewEventListener() {
      if (!this.needListenShowEvent) {
        return;
      }
      if (this.intersectionObserver) {
        this.removeViewEventListener();
      }
      this.intersectionObserver = new IntersectionObserver((entries, observer) => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            // 元素进入视口
            console.debug('元素可见', this.src);
            this.$emit("viewed")
          } else {
            // 元素离开视口
            console.debug('元素不可见', this.src);
          }
        });
      });
      this.intersectionObserver.observe(this.$refs.image);


    },
    async init() {
      // if (this.isLoaded) {
      //   //动画效果
      // }

      this.removeLazyLoadListener();
      this.initViewEventListener()
      if (!this.src) {
        // 错误分支
        return;
      }
      console.debug("init重新添加监听", this.src);
      this.isLoaded = false;
      this.rendered = false;
      this.isLoading = false;
      this.floatVideoData = null;
      this.isShowFloatVideo = false;


      if (!this.lazy) {
        setTimeout(() => {
          this.loadImage();
        }, this.delayInit)
      } else {
        this.addLoadListener();
      }
    },
    handleLoad() {
      if (this.isDestroyed()) {
        this.removeLazyLoadListener();
        return;
      }
      if (this.lazy && isInContainer(this.$el, this._scrollContainer, this.lazyDistance)) {
        this.loadImage();
        this.removeLazyLoadListener();
      }
    },
    addLoadListener() {
      //手动设置滚动容器
      // const {scrollContainer} = this;
      let _scrollContainer = null;
      //去除手动设置滚动容器
      // if (isHtmlElement(scrollContainer)) {
      //   _scrollContainer = scrollContainer;
      // } else if (isString(scrollContainer)) {
      //   _scrollContainer = document.querySelector(scrollContainer);
      // } else {
      //自动寻找最近的滚动容器
      _scrollContainer = getScrollContainer(this.$el);
      // }

      if (_scrollContainer) {
        // console.debug("scrollContainer", _scrollContainer)
        this._scrollContainer = _scrollContainer;

        on(_scrollContainer, 'scroll', this.lazyLoadHandler);
        setTimeout(() => {
          console.debug(`自动判断是否显示:${this.src}`, this.lazy && isInContainer(this.$el, this._scrollContainer, this.lazyDistance), this.$el, this._scrollContainer, this.lazyDistance)
          this.handleLoad();
        }, 500)
      }
    },

    removeLazyLoadListener() {

      const {_scrollContainer} = this;
      off(_scrollContainer, 'scroll', this.lazyLoadHandler);
      this._scrollContainer = null;
    },
    tryToDisposeImage(location) {
      if (this.image) {
        this.isTryToDisposeImage = location;
        if (this.image.src) {
          console.debug("清理blob", this.image.src)
          URL.revokeObjectURL(this.image.src);
        }
        this.image.src = "";
        this.image = null;
      }
      if (this.floatVideoData) {
        console.debug("清理video blob", this.floatVideoData)
        URL.revokeObjectURL(this.floatVideoData);
      }
    },

    imageOnErrorFun(error) {
      console.debug(`加载图片失败,src:${this.src}`, error);
      if (!this.tryErrorImage) {
        // this.toTryErrorImage();
      }
      this.imageIsError = true
      this.isLoading = true;
    },
    async imageOnloadFun() {
      this.imageIsLoaded = true
      if (this.isDestroyed()) {
        return;
      }
      this.isLoading = false;
      this.isLoaded = true;
      this.realWidth = this.image.naturalWidth;
      this.realHeight = this.image.naturalHeight;
      this.$emit("realSize", {width: this.realWidth, height: this.realHeight})
      console.debug(`图片加载成功,src:${this.src} ,width:${this.realWidth},height:${this.realHeight},naturalWidth:${this.image.naturalWidth}`);
      if (this.useCanvas) {
        await awaitTime(100);
        this.canvas()
            .then(() => {
              console.debug("图片绘制成功");
              setTimeout(() => this.rendered = true)
              this.$emit("rendered")
            })
            .finally(() => {
              this.$emit("loaded", this);
            })
      } else {
        console.debug(this.$refs.imageDom)
        this.$refs.imageDom.src = this.image.src;
        setTimeout(() => this.rendered = true)
        this.$emit("rendered")
        this.$emit("loaded", this);
      }


    },
    loadImage() {
      this.inited = true;
      if (!this.src) {
        // 错误图片
        return;
      }
      if (this.isDestroyed()) {
        console.debug("已经销毁，终止")
        return;
      }
      if (this.isLoading || this.isLoaded) {
        return;
      }
      this.isLoading = true;

      /**
       *
       * param isWebsocket 是否websocket
       * @returns {Promise<unknown>}
       */
      let paintFun = (isWebsocket = false) => {
        // return Promise.resolve();
        return new Promise((resolve, reject) => {
          if (this.isDestroyed()) {
            console.error("组件已销毁 URL is", this.src)
            reject("组件已销毁");
            return;
          }
          // if (this.image) {
          //   this.tryToDisposeImage(1);
          // }
          this.image = new Image();
          this.image.onload = this.imageOnloadFun
          this.image.onerror = this.imageOnErrorFun
          this.image.onabort = () => {
            console.error(`abort,src:${this.src}`, this.image, this.image.naturalWidth);
          }
          if (isWebsocket) {
            console.info("isWebsocket image", this.image, this.isTryToDisposeImage, this.src,`/resource/img/${btoa(this.src)}`);
            // 使用websocket
            let base64Url = btoa(this.src);
            base64Url=  base64Url.replaceAll("/","_")
            this.$store.dispatch("websocket/subscribe", {
              // topic: `/resource/img/${Buffer.from(this.src, 'base64')}`, data: this.src, handler: (message) => {
              topic: `/resource/img/${base64Url}`,
              handler: (message) => {
                console.debug("img message", message, this.subscribeObj)
                this.imageOnloadWithBlob(this.base64ToBlob(message.payload));
                this.subscribeObj?.unsubscribe()
              }
            }).then((res) => {
              this.subscribeObj = res
              resolve()
            })

          } else {
            let imgSrc = this.getSrc()
            console.debug("正在下载图片", imgSrc);
            if (this.isDestroyed()) {
              reject("销毁退出")
            }
            //下载图片
            this.$http.imageRequest.get(imgSrc, {
              responseType: 'blob',
              signal: this.axiosAbortController.signal
            }).then(async res => {
              resolve()
              let data = res.data;
              console.debug("图片下载成功", imgSrc, res);
              if (res.headers["content-type"].indexOf("video") >= 0) {
                //直接显示视频
                console.log("直接显示视频")
                this.isOnlyShowVideo = true
                this.videoInited = true;
                await this.showVideoWithBlob(data)
                this.$emit("rendered")
                this.$emit("loaded", this);
              } else {
                //设置图片数据
                this.imageOnloadWithBlob(data)
              }

            }).catch((error) => {
              if (error.message !== "canceled") {
                console.error("下载图片异常", error, imgSrc);
                reject(error);
              }
            });

          }
        })

      };
      console.debug("stompClient", this.$store.state.websocket.stompClient)
      if (this.$store.state.app.domainList.length > 0) {
        paintFun().catch(e => {
          console.debug(e);
        })
      } else if (this.$store.state.websocket.stompClient
          && this.$store.state.websocket.stompClient.connected
          && this.$store.state.websocket.stompClient.ws
          && this.$store.state.websocket.stompClient.ws.transport === "websocket"
      ) {
        console.debug("websocket-------", this.image, this.isTryToDisposeImage);
        paintFun(true)
        // paintFun(false)
      } else {
        this.paintFunHandle(paintFun);
      }
    },
    base64ToBlob(base64String) {
      let byteCharacters = atob(base64String);
      let byteArrays = [];

      for (let offset = 0; offset < byteCharacters.length; offset += 1024) {
        let slice = byteCharacters.slice(offset, offset + 1024);

        let byteNumbers = new Array(slice.length);
        for (let i = 0; i < slice.length; i++) {
          byteNumbers[i] = slice.charCodeAt(i);
        }

        let byteArray = new Uint8Array(byteNumbers);
        byteArrays.push(byteArray);
      }

      return new Blob(byteArrays);
    },
    imageOnloadWithBlob(data) {
      // const reader = new FileReader();
      // reader.readAsDataURL(data);
      // reader.onloadend = function () {
      //   const base64String = reader.result;
      //   console.debug('Base64 String - ', base64String);
      // }
      if (!this.image) {
        console.error("==================123123==========123", this.isTryToDisposeImage)
      }
      this.image.src = (window.URL ? URL : webkitURL).createObjectURL(data);
      console.debug("img", this.image.src);
    },
    /**
     * 绘图逻辑
     */
    canvas() {
      if (this.isDestroyed()) {
        return Promise.reject("销毁退出3");
      }

      let targetWidth = this.realWidth;
      let rate = 1.0
      if (this.resizeImageWidth > 0) {
        targetWidth = this.resizeImageWidth
        rate = targetWidth / this.realWidth
      }
      this.$refs.canvas.width = targetWidth;
      this.$refs.canvas.height = targetWidth * (this.realHeight / this.realWidth)

      console.debug(`画布宽度：${this.$refs.canvas.width},画布高度：${this.$refs.canvas.height}`)
      let context = this.$refs.canvas.getContext("2d");

      //禁漫天堂图片切割
      if (this.jmttParts > 0) {
        return this.reComposeShowImg(context, this.jmttParts, true, rate);
      } else {
        return this.reComposeShowImg(context, 1, false, rate);
      }
    },
    /**
     *
     * @param context canvas
     * @param parts 分割部分 10 则表示十份
     * @param isReverse 是否反转（jmtt会反转）
     * @param rate 缩小比例
     */
    async reComposeShowImg(context, parts, isReverse = true, rate = 1) {
      //先%碎片数量，然后减去取的余 ，再整除 ，多出的添加至最后一块
      let more = this.realHeight % parts;
      //每一块的起始高度
      let everyHeight = (this.realHeight - more) / parts;

      // console.debug("图片宽度：", this.realWidth);
      // console.debug("图片高度：", this.realHeight);
      // console.debug("每块碎片高度：", everyHeight);
      // console.debug("最后一块碎片高度：", everyHeight + more);
      let imgData = []
      let fragmentHeight = 0;
      let currHeight = 0;
      for (let i = 0; i < parts; i++) {
        fragmentHeight = everyHeight;

        if (i === parts - 1) {
          fragmentHeight += more;
        }
        //保证画面尽量显示居中内容
        if (parts === 1 && !this.useRealScale) {
          let offsetRate = 0;
          let type = 1;
          if (!this.useRealScale) {
            if ((this.realHeight / this.realWidth) > (this.heightRate / 100)) {
              offsetRate = (this.realHeight / this.realWidth - (this.heightRate / 100)) / 4
            } else if ((this.realHeight / this.realWidth) < (this.heightRate / 100)) {
              type = 2;
              offsetRate = -((this.realHeight / this.realWidth - (this.heightRate / 100)) / 4)
            }
          }
          imgData.push({
            //源图像的xy和宽高
            // x: 0,
            x: type === 2 ? this.realWidth * offsetRate : 0,
            y: type === 1 ? this.realHeight * offsetRate : 0,
            // width: this.realWidth,
            width: this.realWidth,
            height: fragmentHeight,
            //canvas 的目标xy和宽高
            targetX: 0,
            targetY: currHeight,
            targetWidth: Math.ceil(this.realWidth * rate),
            targetHeight: Math.ceil(fragmentHeight * rate)
          });

        } else {

          imgData.push({
            //源图像的xy和宽高
            x: 0,
            y: i * everyHeight,
            width: this.realWidth,
            height: fragmentHeight,
            //canvas 的目标xy和宽高
            targetX: 0,
            targetY: currHeight,
            targetWidth: Math.ceil(this.realWidth * rate),
            targetHeight: Math.ceil(fragmentHeight * rate)
          });
        }


        currHeight += Math.ceil((fragmentHeight * rate))
      }

      let src = await this.getSrc();
      if (src.indexOf("version") >= 0) {
        console.debug("this.url is ", src)
        console.debug("imgData is ", imgData)
        console.debug("resizeImageWidth is ", this.resizeImageWidth)
        console.debug("realWidth is ", this.realWidth)
        console.debug("this.realHeight is ", this.realHeight)
        console.debug("this.heightRate is ", this.heightRate / 100)
      }
      // let currHeight = 0;

      // let count = 0;

      if (isReverse) {
        let ori = imgData.map(v => {
          return Object.assign({}, v);
        })
        imgData = imgData.reverse();
        for (let i = 0; i < imgData.length; i++) {

          imgData[i].targetX = ori[i].targetX
          imgData[i].targetY = ori[i].targetY
          imgData[i].targetWidth = ori[i].targetWidth
          imgData[i].targetHeight = ori[i].targetHeight
        }

      }
      let index = 1;

      let paintFunList = []
      for (let v of imgData) {
        // let _currHeight = currHeight
        let _index = index++;


        paintFunList.push(() => {
          if (this.isDestroyed()) {
            return;
          }

          try {
            context.drawImage(this.image,
                //源图像的xy和宽高
                v.x, v.y, v.width, v.height,
                //canvas 的目标xy和宽高
                v.targetX, v.targetY, v.targetWidth, v.targetHeight);
          } catch (e) {
            console.log(`绘制失败,src:${this.src}`, this.image.complete, this.image.naturalWidth)
            console.error(this.image, this.isDestroyed(), this.isTryToDisposeImage);
            console.error(e);
          }

          if (_index === parts) {
            console.debug("绘制完成");
          }
        })
        if (this.isDestroyed()) {
          return;
        }

        // currHeight += Math.ceil((v.height * rate))

      }
      let destList = []

      paintFunList.forEach((item, index) => {
        if (index % 2 === 0) {
          destList.push(item)
        }
      })
      paintFunList.forEach((item, index) => {
        if (index % 2 === 1) {
          destList.push(item)
        }
      })
      return Promise.all(destList.map(v => new Promise(resolve => {
            setTimeout(() => {
              v()
              resolve()
            }, 30)
          })
      ))

      // this.paintFunHandle(destList);
    },
    mouseEnter() {

      console.debug("mouseEnter", this.movie, this);
      this.isMouseInBox = true;
      if (!this.isLoading && !this.isLoaded) {
        this.handleLoad()
      }
      this.clearTimer();
      this.mouseEnterTimer = setInterval(() => {
        this.mouseEnterTimeSum = this.mouseEnterTimeSum + TIME_UNIT;
        if (this.mouseEnterTimeSum > 750) {
          this.showFloatVideo()
          this.videoInited = true
        }
        // console.debug(this.mouseEnterTimeSum)
      }, TIME_UNIT);
    },
    mouseLeave() {
      console.debug("mouseLeave", this.movie, this, this.mouseEnterTimer)
      this.isMouseInBox = false;
      // console.debug("======", this.mouseEnterTimer)
      this.clearTimer()
    },
  }
}

</script>
<style lang="scss">


</style>

<style lang="scss">
.image-canvas {
  box-sizing: border-box
}


</style>

<style lang="scss" scoped>
@import '@/styles/Var.scss';

.image-canvas {
  border: none;

  &.border {
    border: solid 1px;
  }
}

.image-dom {
  max-width: none;
  max-height: none;
  width: 100%;
  height: 100%;
  border: none;
  box-sizing: border-box;
  object-fit: cover;

  &.border {
    border: solid 1px;
  }
}

.image-item {
  position: relative;
  overflow: hidden;
  transition: width 0.3s ease-in-out 0.3s;

  .text-placeholder {
    transform: translate(-50%, -50%);
    left: 50%;
    top: 50%;
    position: absolute;
    opacity: 0.0;
    transition: opacity 0.5s ease-in-out 0.5s;

    &.show {
      opacity: 1.0;
    }
  }

  &:hover {
    .image-canvas {
      &.border {
        border-bottom: #b96c42 solid 1px;
      }

    }

  }

  .mask {
    //z-index: 3;
  }

  @for $i from 0 through 100 {
    &.width-#{$i}vw {
      width: #{$i}vw;
    }
  }

  .img-canvas {
    &.rendered {
      .show-image {
        //background: transparent;
      }

      canvas {
        opacity: 1.0;
      }

      .image-dom {
        opacity: 1.0;
      }
    }
  }

  .show-image {
    pointer-events: none;

    &.default {
      background: $background-img-default;
    }

    &.brown {
      background: $background-img-brown;
    }

    //filter: blur(5px);
    filter: brightness(60%);

    img {
      width: 100%;
      height: 100%;
      position: absolute;
    }

  }

  .img-canvas {
    width: 100%;
    position: absolute;
    top: 0;
    left: 0;
    bottom: 0;
    right: 0;
    pointer-events: none;
    box-sizing: border-box;

    display: flex;
    justify-content: center;
    align-items: center;

    canvas {
      pointer-events: none;
      opacity: 0.0;
      transition: opacity 0.8s ease-in-out 0.8s;
    }

    img {
      pointer-events: none;
      opacity: 0.0;
      transition: opacity 0.8s ease-in-out 0.8s;
    }
  }

  .show-image {
    width: 100%;
    height: 0;
    //通过padding 顶出图片占位空间
    //padding-bottom: 150%;

    img, .el-image__inner {
      width: 100%;
      height: 100%;
      position: absolute;
    }
  }

  .preview-item {
    position: absolute;
    transform: translate(0%, -50%);
    left: 0;
    right: 0;
    top: 50%;

    box-sizing: border-box;
    //position: absolute;
    //left: 0;
    //bottom: 0;
    //top: 0;
    //right: 0;
  }
}
</style>
