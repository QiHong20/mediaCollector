<template>
  <div class="movie-player"
       @click.stop="videoToggle"
       @mouseenter=""
       @mouseleave="mouseLeave"
       @mouseover="mouseOver"
       @mousemove="mouseMove"
       @mouseup="mouseUp"
       ref="playerBox"
       :class="{ thumb:isThumb,hide:this.playerStatus === 1,'is-touch-mode':isTouchMode,'is-control-hide':!showControl,'is-small-screen':isSmallScreen}">
    <div class="video-box"
         ref="videoBox"
         @click="videoToggle"
         @touchmove.stop.prevent="videoTouchMove"
         @touchstart.stop.prevent="videoTouchStart"
         @touchend.stop.prevent="videoTouchEnd"
         @touchcancel.stop.prevent="videoTouchEnd">
      <video
          id="movie-player-obj"
          ref="player"
          class="video-js vjs-fluid"
          v-if="isInitedVideo">
      </video>
      <div class="video-thumb-max-box" v-if="this.isThumb" @click.stop="show" @touchstart.stop.prevent="show">
        <i class="el-icon-arrow-up control-btn"></i>
      </div>
    </div>

    <div class="movie-player-control" :class="{ thumb:isThumb}" v-show="showControl">
      <!--      上部分区域-->
      <div class="header" @click.stop="" v-show="isShow">
        <i class="el-icon-arrow-down control-btn" @click.stop="hide" @touchstart.stop.prevent="hide"></i>
        <div class="movie-title">
          <span style="cursor: pointer;" @click.stop="showVideoInfo" v-if="videoInfo.isMovie">{{
              videoInfo.title
            }}</span>

          <span style="cursor: pointer;" @click.stop="showVideoInfo" v-if="videoInfo.isTv">第{{
              videoInfo?.tvSeasonInfo?.number
            }}季 · 第{{ videoInfo.number }}集 -
                {{ videoInfo.title }}
          </span>

        </div>
        <i class="el-icon-full-screen control-btn" @click.stop="fullScreen" @touchstart.stop.prevent="fullScreen"></i>
      </div>
      <!--      中间区域-->
      <div class="content"
           v-show="isShow&&(showControl||!initedVideoComponent)"
           :class="{active:showVideoInfoExtendBox}"

      >
        <!--        影片信息-->
        <template v-if="showVideoInfoExtendBox">
          <div class="info-box" @click.stop="">
            <movie-info :show-play-btn="false" :prevent-click-event="true" :data="videoInfo" :key="videoInfo.id"
                        v-if="videoInfo.id&&videoInfo.isMovie"></movie-info>
            <tv-episode-info :data="videoInfo" :key="videoInfo.id" v-if="videoInfo.id&&videoInfo.isTv"></tv-episode-info>
          </div>
        </template>
        <template v-if="showNextExtendBox">
          <player-next :video-info="nextVideoInfo" :key="nextVideoInfo.id"></player-next>
        </template>
        <div style="flex-grow: 1" v-if="!showVideoInfoExtendBox&&!showPreviewExtendBox&&!showSettingExtendBox&&isTouchMode&&!showPlayerListExtendBox"
             @touchmove.stop.prevent="videoTouchMove"
             @touchstart.stop.prevent="videoTouchStart"
             @touchend.stop.prevent="videoTouchEnd"
             @touchcancel.stop.prevent="videoTouchEnd"></div>
        <!--        设置弹出区域-->
        <template v-if="showSettingExtendBox">
          <div style="flex-grow: 1" v-if="needEmptyBlock"
               @touchmove.stop.prevent="videoTouchMove"
               @touchstart.stop.prevent="videoTouchStart"
               @touchend.stop.prevent="videoTouchEnd"
               @touchcancel.stop.prevent="videoTouchEnd"></div>
          <player-play-setting :video-info="videoInfo" :config.sync="config"/>
        </template>
        <!--预览选择区域-->
        <template v-if="showPreviewExtendBox">
          <div style="flex-grow: 1" @click.stop="" v-if="needEmptyBlock"
               @touchmove.stop.prevent="videoTouchMove"
               @touchstart.stop.prevent="videoTouchStart"
               @touchend.stop.prevent="videoTouchEnd"
               @touchcancel.stop.prevent="videoTouchEnd"></div>
          <player-preview :video-info="videoInfo" :movie-file-id="movieFileId" :key="videoInfo.id" :parent-ref="$refs.playerBox"/>
        </template>
        <!--播放列表区域-->
        <template v-if="showPlayerListExtendBox">
          <player-play-list :movie-file-id="movieFileId" @hide="showPlayerListExtendBox=false" :play-list="playList" :key="videoInfo.id" :parent-ref="$refs.playerBox"/>
        </template>


      </div>
      <!-- 下部分操作区     -->
      <div class="footer" ref="footer" @click.stop="">
        <div class="progress-volume">
          <!--进度条区域-->
          <customer-slider :style="{flexGrow: 1}" :showText="playerStatus===2" :progress="progress"
                           :progress-text="progressText" @change="progressChange"
                           @curr="currProgressChange"></customer-slider>
          <!--音量区域-->
          <div class="volume-box" v-if="!isSmallScreen">
            <i class=" icon-shengyinguan control-btn iconfont volume-icon" @click.stop="volumeToggle" v-if="isMute"></i>
            <i class=" icon-shengyinkai control-btn iconfont volume-icon" @click.stop="volumeToggle" v-if="!isMute"></i>
            <customer-slider :style="{flexGrow: 1}" :showText="playerStatus===2" :progress="volume"
                             @change="volumeChange" @curr="currVolumeChange"
                             :progress-text="volumeText"></customer-slider>
          </div>
        </div>
        <div class="info-operate-box" style="position: relative">
          <div class="info-box player-time-box" :class="{'isThumb-isSmallScreen':isThumb&&isSmallScreen}">
            <!--            <div class="title">{{ videoInfo.title }}</div>-->
            <!--            <div class="year" v-show="videoInfo.year&&videoInfo.year>0">{{ videoInfo.year }}</div>-->
            <div class="time">{{ timeText }}</div>
          </div>

          <div class="player-operate-box" :class="{'isThumb-isSmallScreen':isThumb&&isSmallScreen}">

            <i class="iconfont control-btn icon-shangyiji" @click.stop="previous" v-if="playList.length>0"></i>

            <i class="el-icon-d-arrow-left control-btn" @click.stop="backward"></i>
            <i class="el-icon-video-play control-btn" @click.stop="play" v-show="!videoIsPlaying"></i>
            <i class="el-icon-video-pause control-btn" @click.stop="pause" v-show="videoIsPlaying"></i>
            <i class="el-icon-d-arrow-right control-btn" @click.stop="forward"></i>
            <i class="iconfont control-btn icon-xiayiji" @click.stop="next" v-if="playList.length>0"></i>
            <i class="el-icon-close control-btn" @click.stop="closePlayer"></i>
          </div>

          <div class="player-setting-box" v-show="!(isThumb&&isSmallScreen)" :class="{'isThumb-isSmallScreen':isThumb&&isSmallScreen}">

            <i class=" el-icon-s-fold control-btn" @click.stop="showPlayList" v-if="playList.length>0"></i>
            <i class=" icon-album control-btn iconfont " @click.stop="showPreview"></i>
            <i class=" el-icon-s-operation control-btn" @click.stop="showOperation"></i>
          </div>

        </div>


      </div>

    </div>
    <!-- 移动端音量提示-->
    <div class=" progress-volume-tip" v-show="(isSmallScreen||isTouchMode)&&!showVideoInfoExtendBox" @click.stop="">
      <div class="progress-tip" style="position: absolute" :class="{active:isIndicating}">{{ progressText }}</div>
      <div class="volume-tip" style="position: absolute" :class="{active:isAdjustVolume}">{{ volumeText }}</div>
    </div>
  </div>
</template>

<script>
import MovieInfo from "@/views/main/component/MovieInfo";
import CustomerSlider from "@/views/main/component/CustomerSlider";
import TvEpisodeInfo from "@/views/main/component/TvEpisodeInfo";
import {awaitTime, DEFAULT_MOVIE_DETAIL, secondToTime} from "@/utils/FunUtils";
import {clampNumber} from "@/utils/MathUtils";
import videojs from "video.js";
import {debounce, throttle} from "throttle-debounce";
import PlayerPlaySetting from "@/views/main/component/moviePlayer/PlayerPlaySetting.vue";
import PlayerPreview from "@/views/main/component/moviePlayer/PlayerPreview.vue";
import PlayerPlayList from "@/views/main/component/moviePlayer/PlayerPlayList.vue";
import PlayerNext from "@/views/main/component/moviePlayer/PlayerNext.vue";

/**
 *
 * @type {{playRate: number, subtitleId: null}}
 */
const DEFAULT_PLAYER_CONFIG = {subtitleId: null, playRate: 1.0}


export default {
  name: 'MoviePlayer',
  components: {
    PlayerNext,
    PlayerPlayList,
    PlayerPreview,
    PlayerPlaySetting, MovieInfo, TvEpisodeInfo, CustomerSlider
  },
  props: {
    imgWidth: {
      type: Number,
      default: 360,
    },
  },
  data() {
    return {
      //1 隐藏 2 显示 3 略缩
      playerStatus: 1,
      initedVideoComponent: false,
      isInitedVideo: false,
      //播放配置
      config: Object.assign({}, DEFAULT_PLAYER_CONFIG),
      videoInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      nextVideoInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      previousVideoInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      movieFileId: null,
      player: null,
      movieFileInfo: [],
      time: null,
      timeText: null,
      //显示视频信息
      showVideoInfoExtendBox: false,
      //显示播放下一话
      showNextExtendBox: false,
      //显示设置窗口
      showSettingExtendBox: false,
      //显示预览窗口
      showPreviewExtendBox: false,
      //播放列表区域
      showPlayerListExtendBox: false,
      //视频是否在播放
      videoIsPlaying: false,
      //视频数据是否读取完
      videoIsLoaded: false,
      //视频数据是否错误
      videoIsError: false,
      //控制栏存活时间
      life: 5000,
      //当前时间
      currentTime: 0,
      //音量
      volume: 0,
      //是否静音
      isMute: false,
      //总时间
      totalTime: 8000,
      //进度条文字
      progressText: '',
      volumeText: '',
      tempProgress: 0,
      tempVolume: 0,
      mouseClientX: null,
      //控制栏存活监听器
      lifeTimer: null,
      //调整进度时的X坐标
      indicatorClientX: 0,
      //长按监听
      longTapInterval: null,
      //双击监听
      doubleTapInterval: null,
      //双击事件模拟
      isDoubleTapStep: 0,
      //是否触摸移动（非点击）
      isTouchMoving: false,
      //是否在长按
      isLongTapTouch: false,
      //是否在双击
      isDoubleTapTouch: false,
      //是否正在调整进度
      isIndicating: false,
      //是否正在调整音量
      isAdjustVolume: false,
      //是否触摸进度条
      isTouchProgress: false,
      //是否触摸视频
      isTouchVideo: false,
      //触摸开始移动时的x
      touchStartClientX: null,
      //触摸开始移动时的y
      touchStartClientY: null,
      //触摸移动的X距离
      touchMovedX: null,
      //触摸移动的Y距离
      touchMovedY: null,
      //触摸开始时的时间
      touchStartCurrentTime: null,
      touchStartVolume: null,
      //触摸开始时的亮度
      touchStartBrightness: null,
      isFullScreen: false,
      //转换时间
      convertTimeText: throttle(200, () => {
        this.timeText = secondToTime(this.currentTime) + "/" + secondToTime(this.totalTime)
      }),
      //转换音量
      convertVolumeText: throttle(50, () => {
        // 转换成100制
        let curr;
        if (this.isTouchMode) {
          let number = clampNumber(100 * this.volume, 0, 100)
          curr = number.toFixed(0);
        } else {
          let number = clampNumber(100 * this.tempVolume, 0, 100)
          curr = number.toFixed(0);
        }
        if (curr) {
          this.volumeText = curr;
        }
      }),
      //转换进度
      convertProgressText: throttle(50, () => {
        // 转换成小时分钟
        let curr;
        if (this.isTouchMode && this.isTouchVideo) {
          curr = this.touchStartCurrentTime + (this.touchMovedX / this.innerWidth) * (this.totalTime / 4);
        } else {
          curr = this.totalTime * this.tempProgress;
        }
        curr = clampNumber(curr, 0, this.totalTime)

        if (curr) {
          this.progressText = secondToTime(curr);
        }
      }),
      moveEventLogPrint: throttle(500, (fun) => {
        fun()
      }),
      reportViewPoint: throttle(2000, () => {
        console.debug("debounce", this.currentTime, this.movie);
        this._reportViewPoint()
      }),
      //设置视频时间（节流）
      setVideoCurrentTime: debounce(400, (currentTime) => {
        if (this.isIndicating) {
          this.setCurrentTime(currentTime);
        }
      }, {atBegin: false}),
      setVolume: throttle(30, (volume) => {
        this._setVolume(volume)
      }),
      //播放列表
      playList: [],
      currIndex: 0,
      isDownloadTaskFile: false,
      movieId: null,
      secondToTime,
    }
  },

  computed: {
    /**
     * 是否content只需要空白补足（为了把content内容顶到下面
     */
    needEmptyBlock() {
      return !this.showVideoInfoExtendBox;
    },
    token() {
      return this.$store.state.user.token;
    },

    isThumb() {
      return this.playerStatus === 3
    },
    isShow() {
      return this.playerStatus === 2;
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    showControl() {
      console.debug(this.life, this.showSettingExtendBox, this.playerStatus, this.initedVideoComponent)
      return this.life > 0
          || this.showSettingExtendBox
          || this.playerStatus === 3
          || !this.initedVideoComponent
          || this.showPreviewExtendBox
          || this.showPlayerListExtendBox
          || this.showVideoInfoExtendBox
          || !this.videoIsPlaying
          ;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    progress() {
      return clampNumber(this.currentTime / this.totalTime, 0, 1)
    },


  },

  mounted() {
    console.debug("mounted", this)
    this.init();
  },
  beforeDestroy() {
    this.offEvent();
    this.clearLifeTimer();
    this.dispose();
    this.isInitedVideo = false
    this.playerStatus = 1;
  },
  created() {
    this.lifeTimer = setInterval(() => {
      if (this.life >= 0) {
        this.life = this.life - 500;
        if (this.life < 0 && this.isTouchMode) {
          this.isDoubleTapStep = 0;
        }

      }

    }, 500);
    this.initEventListener();
  },
  methods: {
    _reportViewPoint() {
      if (!this.videoInfo.id) {
        return;
      }
      if (!this.movieFileId) {
        return;
      }
      if (!this.currentTime) {
        return;
      }
      // if (!this.videoIsPlaying) {
      //   return;
      // }
      if (this.playerStatus !== 2) {
        return;
      }
      this.$http.post(`/user/entity/viewing`, {
        libraryId: this.videoInfo.libraryId,
        entityId: this.movieFileId,
        viewPoint: this.currentTime,
      });
    },
    settingUpload() {
      if (!this.videoInfo.id) {
        return;
      }
      if (!this.movieFileId) {
        return;
      }
      this.$http.post(`/user/entity/setting`, {
        libraryId: this.videoInfo.libraryId,
        entityId: this.videoInfo.id,
        config: this.config
      });
    },

    volumeToggle() {
      this.player.muted(!this.player.muted());
      this.isMute = this.player.muted();
    },
    offEvent() {
      //滚轮事件
      this.$playerEvent.$off("wheel", this.wheelFun);
      this.$playerEvent.$off("keydown", this.keydownEventFun);
      this.$playerEvent.$off("play", this.playEventFun);
      this.$playerEvent.$off("selectSubtitle", this.selectSubtitle);
      this.$playerEvent.$off("selectPlayRate", this.selectPlayRate);
      this.$playerEvent.$off("drop", this.dropEventFun);
    },
    initEventListener() {
      this.offEvent()
      this.$playerEvent.$on("wheel", this.wheelFun)
      //按键事件
      this.$playerEvent.$on("keydown", this.keydownEventFun);
      //播放事件
      this.$playerEvent.$on("play", this.playEventFun)
      //选择字幕
      this.$playerEvent.$on("selectSubtitle", this.selectSubtitle)
      //修改播放速度
      this.$playerEvent.$on("selectPlayRate", this.selectPlayRate)
      //拖拽事件
      this.$playerEvent.$on("drop", this.dropEventFun)

    },

    selectSubtitle(needUpload = true) {
      if (needUpload) {
        this.settingUpload();
      }
      this.player.remoteTextTracks().tracks_.forEach(v => this.player.removeRemoteTextTrack(v))
      if (!this.config.subtitleId) {
        return;
      }
      let index = this.videoInfo.subtitleList.findIndex(v => this.config.subtitleId === (v.id))
      let subtitleInfo = this.videoInfo.subtitleList[index]
      console.debug("subtitleInfo is", subtitleInfo);
      this.player.addRemoteTextTrack({
        src: `/api/movie/stream/subtitle/${subtitleInfo.id}/${subtitleInfo.source}/vtt`,
        mode: 'showing'
      }, true);
    },
    selectPlayRate(needUpload = true) {
      if (needUpload) {
        this.settingUpload();
      }
      console.log("this.selectPlayRate", this.player, this.config, this.videoIsPlaying)
      this.setPlayRate(this.config.playRate)
    },
    async wheelFun(e) {
      if (this.playerStatus !== 2) {
        return
      }
      if (this.showVideoInfoExtendBox || this.showSettingExtendBox || this.showPreviewExtendBox || this.showPlayerListExtendBox) {
        return;
      }

      console.debug("滚轮事件", e, this.volume);
      //音量减
      if (e.deltaY > 0) {
        this.volume = clampNumber(this.volume - 0.02, 0, 1);
        this.setVolume(this.volume);
      }
      //音量加
      if (e.deltaY < 0) {
        this.volume = clampNumber(this.volume + 0.02, 0, 1);
        this.setVolume(this.volume)
      }
    },

    async keydownEventFun(e) {
      if (this.playerStatus !== 2) {
        return
      }
      //空格键
      if (e.keyCode === 32) {
        this.videoToggle();
      }
      //方向键左
      if (e.keyCode === 37) {
        this.backward();
      }
      //方向键上
      if (e.keyCode === 38) {
        this.volume = clampNumber(this.volume + 0.02, 0, 1);
        this.setVolume(this.volume)
      }
      //方向键右
      if (e.keyCode === 39) {
        this.forward();
      }
      //方向键下
      if (e.keyCode === 40) {
        this.volume = clampNumber(this.volume - 0.02, 0, 1);
        this.setVolume(this.volume);
      }

      console.debug(this.playerStatus, e);
    },
    async dropEventFun(event) {
      console.debug("drop事件");
      if (this.playerStatus !== 2) {
        return
      }
      console.debug("drop", event);
      // 获取拖放的文件列表
      const files = event.dataTransfer.files;
      console.debug("files", files);

      // 处理每个文件
      for (let i = 0; i < files.length; i++) {
        const file = files[i];
        if (file.size > 1024 * 1024) {
          this.$message("字幕文件过大")
          continue;
        }

        // 在这里执行您想要的文件处理操作
        let fileName = file.name;
        console.debug('处理文件:', fileName);

        // 使用FileReader读取文件内容
        const reader = new FileReader();

        //读取文字
        // reader.onload = (e) => {
        //   console.debug(`${fileName} is`, e)
        //   const fileContent = e.target.result;
        //   console.debug(`${fileName}:文件内容:${fileContent}`);
        // };
        // reader.readAsText(file);


        //读取base64
        reader.onload = async (event) => {
          // 读取完成后的回调函数
          const base64String = event.target.result;
          let data = base64String.substring(base64String.indexOf(",") + 1);
          console.debug('Base64 编码:', data);
          console.debug(`准备绑定字幕，movieFileId:${this.movieFileId},FileName is ${fileName}`)

          //添加字幕
          let addSubtitleRes = await this.$http.post("/movie/file/addSubtitle", {
            movieFileId: this.movieFileId, fileData: data, fileName
          });
          console.debug("addSubtitle is ", addSubtitleRes);
          //刷新字幕列表
          await this.initMovieInfo()
          //选择字幕
          this.subtitleId = addSubtitleRes.data + ",0"
          this.subtitleChange()
        };
        reader.readAsDataURL(file);
      }
    },
    /**
     * 当前进度变化
     * @param progress
     */
    currProgressChange(progress) {
      this.tempProgress = progress
      this.convertProgressText();
    },
    /**
     * 进度条变化
     */
    progressChange(progress) {
      console.debug('progressChange', progress)
      this.tempProgress = progress
      this.touchToVideoProgress(true, progress)
      this.convertProgressText();
      this.reportViewPoint()
    },
    currVolumeChange(volume) {
      console.debug("currVolumeChange", volume)
      this.tempVolume = volume
      this.convertVolumeText();
      console.debug("volumeTest", this.volumeText, this.isTouchMode)
    },
    /**
     * 音量变化
     */
    volumeChange(volume) {
      console.debug(volume)
      this.tempVolume = volume
      this.setVolume(volume);
      this.convertVolumeText();
    },

    videoTouchMove(event) {
      if (this.isThumb) return;
      if (this.isDoubleTapTouch) return;
      console.debug(event);
      this.lifeReset("videoTouchMove")
      let movedX = event.changedTouches[0].clientX - this.touchStartClientX;
      let movedY = this.touchStartClientY - event.changedTouches[0].clientY;


      if (Math.abs(movedX) <= 5 && Math.abs(movedY) <= 5) {
        return;
      }
      this.touchMovedX = movedX
      this.touchMovedY = movedY
      this.isTouchMoving = true
      if (!this.isIndicating && !this.isAdjustVolume) {
        if (Math.abs(movedX) > Math.abs(movedY)) {
          this.isIndicating = true;
        } else {
          this.isAdjustVolume = true;
        }
      } else {
        //调整音量
        if (this.isAdjustVolume) {
          this.touchToAdjustVolume();
          this.convertVolumeText();
        }
        //调整进度
        else if (this.isIndicating) {
          this.touchToVideoProgress();
          this.convertProgressText();
        }
      }
      this.clearLongTapInterval();
      this.moveEventLogPrint(() => {
        console.info("x轴移动了" + movedX, "y轴移动了" + movedY)
        console.debug("是否在调整进度:" + this.isIndicating, ",是否在调整音量:" + this.isAdjustVolume, ",是否在移动触摸:" + this.isTouchMoving, ",是否在长按屏幕:" + this.isLongTapTouch)
      })
    },
    videoTouchStart(event) {
      console.info("touchStart", event, this.isThumb)
      // if (this.isThumb) return;
      this.isTouchVideo = true;
      this.touchStartClientX = event.changedTouches[0].clientX;
      this.touchStartClientY = event.changedTouches[0].clientY;
      this.touchStartCurrentTime = this.currentTime;
      this.touchStartVolume = this.volume;
      this.volume = this.getVolume();
      console.info("当前音量", this.volume)
      this.lifeReset("videoTouchStart")

      this.longTapInterval = setTimeout(() => {
        this.isLongTapTouch = true;
        this.setPlayRate(3.0)
      }, 1000);
    },
    videoTouchEnd(event) {
      this.clearLongTapInterval();
      // if (this.isThumb) return;
      console.debug("touchEnd", event);
      if (this.isDoubleTapStep === 1) {
        //双击事件
        this.isDoubleTapTouch = true;
        this.isDoubleTapStep = 0;
        this.videoToggle();
        this.isTouchVideo = false;
        this.resetTouch("isDoubleTapStep videoTouchEnd")
        return;
      }
      this.isDoubleTapStep = 1;

      this.doubleTapInterval = setTimeout(() => {
        this.isDoubleTapStep = 0;
      }, 300);
      this.lifeReset("videoTouchEnd")
      if (this.isIndicating && !this.isAdjustVolume) {
        this.touchToVideoProgress(true);
      }
      this.resetTouch("videoTouchEnd")
      this.isTouchVideo = false;
    },
    resetTouch(source) {
      console.debug("清除touch数据", source)
      this.clearLongTapInterval();
      this.touchMovedX = 0;
      this.touchMovedY = 0;
      this.isTouchMoving = false
      this.isIndicating = false;
      this.isAdjustVolume = false;
      this.isLongTapTouch = false;
      this.touchStartCurrentTime = null
      this.touchStartVolume = null
      this.touchStartBrightness = null
      this.isDoubleTapTouch = false

    },


    clearLongTapInterval() {
      this.setPlayRate(this.config.playRate)
      if (this.longTapInterval) {
        clearTimeout(this.longTapInterval);
        this.longTapInterval = null;
      }
    },
    setPlayRate(rate) {
      this.player.playbackRate(rate);
    },
    show() {
      this.playerStatus = 2;
      this.lifeReset("show")
      this.closeALlOperation();
    },
    getVolume() {
      return this.player.volume();
    },
    _setVolume(volume) {
      volume = clampNumber(volume, 0, 1);
      console.debug("设置音量", volume);
      console.debug("修改音量，old is ", this.volume, " to:", volume);
      this.player.volume(volume);
      this.volume = volume;
    },
    async backward() {
      await this.pause("backward")
      this.currentTime = Math.max(0, this.currentTime - 30)
      this.player.currentTime(this.currentTime);
      await this.play()
    },
    async forward() {
      await this.pause("forward")
      this.currentTime = Math.min(this.totalTime, this.currentTime + 30)
      this.player.currentTime(this.currentTime);
      await this.play()
    },
    /**
     * 下一集
     */
    async next() {
      if (this.currIndex + 1 >= this.playList.length) {
        return;
      }

      await this.pause("next")
      this.$playerEvent.$emit("play", {
        movieFileId: this.playList[this.currIndex + 1].movieFileId,
        playList: this.playList
      });
    },

    /**
     * 上一集
     */
    async previous() {
      if (this.currIndex - 1 < 0) {
        return;
      }
      await this.pause("previous")
      this.$playerEvent.$emit("play", {
        movieFileId: this.playList[this.currIndex - 1].movieFileId,
        playList: this.playList
      });
    },

    async touchToVideoProgress(play, progress) {
      let curr = null;
      if (progress) {
        curr = this.totalTime * progress;
      } else if (this.isTouchVideo) {
        curr = this.touchStartCurrentTime + (this.touchMovedX / this.innerWidth) * (this.totalTime / 4);
      }

      this.currentTime = curr
      this.setVideoCurrentTime(curr)

      if (play) {
        console.debug("结束调整进度：before:{},after:{}", this.touchStartCurrentTime, curr);
        this.setCurrentTime(curr)
        this.isIndicating = false
        await this.play()
      }
    },
    touchToAdjustVolume() {
      let curr = this.touchStartVolume + (this.touchMovedY / this.innerHeight)

      this.setVolume(curr);
    },
    clearLifeTimer() {
      if (this.lifeTimer) {
        clearInterval(this.lifeTimer)
      }
    },
    mouseLeave(event) {
      console.debug("mouseLeave", event)
      this.lifeReset("mouseLeave")
      this.mouseClientX = null
    },
    mouseOver(event) {
      console.debug("mouseOver", event)
      // this.lifeReset("mouseOver")
    },
    mouseUp(event) {
      console.debug("mouseUp", event)
      this.lifeReset("mouseUp")
      this.mouseClientX = null
    },
    mouseMove(event) {
      console.debug("player mouseMove", event)
      this.lifeReset("mouseMove")
      this.mouseClientX = event.clientX;
      this.convertProgressText()
    },
    lifeReset(remark) {
      console.debug("lifeReset", remark)
      this.life = 5000;
    },
    async play() {
      console.log("this.player", this.player)
      if (this.videoIsPlaying) {
        return;
      }
      this.player.play();
      while (true) {
        console.info("检测是否启动", this.videoIsLoaded, this.videoIsPlaying, this.videoIsError, this.videoIsPlaying || this.videoIsError)
        if (this.videoIsPlaying || this.videoIsError || this.isDestroyed()) {
          return;
        }
        await awaitTime(1000);
      }
    },
    check() {
      // console.log("正在检测是否暂停,", this.playerStatus);
      // if (this.playerStatus !== 2) {
      //   this.pause("check");
      // }
    },
    async pause(source) {
      console.log("this.player", this.player)
      if (!this.videoIsPlaying) {
        return;
      }
      this.player.pause();
      while (true) {
        console.info("检测是否暂停", source, this.videoIsPlaying, this.videoIsError, (!this.videoIsPlaying || this.videoIsError))
        if (!this.videoIsPlaying || this.videoIsError) {
          return;
        }
        await awaitTime(1000);
      }
    },
    setCurrentTime(currentTime) {
      console.debug("设定时间为" + currentTime);
      this.player.currentTime(currentTime);
    },
    async videoToggle() {
      console.info("videoToggle")
      if (this.videoIsPlaying) {
        await this.pause("videoToggle")
      } else {
        await this.play();
      }
    },
    closePlayer() {
      this.pause("closePlayer");
      if (this.isFullScreen) {
        document.exitFullscreen()
      }
      this.movieFileId = null;
      this.playerStatus = 1;
    },
    closeALlOperation() {
      this.showPreviewExtendBox = false;
      this.showSettingExtendBox = false;
      this.showPlayerListExtendBox = false
      this.showVideoInfoExtendBox = false;
      this.showNextExtendBox = false;
      this.playerStatus = 2
    },
    showOperation() {
      let old = this.showSettingExtendBox
      this.closeALlOperation()
      this.showSettingExtendBox = !old;
    },
    showVideoInfo() {
      let old = this.showVideoInfoExtendBox
      this.closeALlOperation()
      this.showVideoInfoExtendBox = !old;
    },
    showPreview() {
      let old = this.showPreviewExtendBox
      this.closeALlOperation()
      this.showPreviewExtendBox = !old;
    },
    showPlayList() {
      let old = this.showPlayerListExtendBox
      this.closeALlOperation()
      this.showPlayerListExtendBox = !old;
    },
    dispose() {
      if (this.player) {
        console.log("正在销毁player")
        this.player.dispose();
        this.player = null;
      }
    },
    isDestroyed() {
      return this._isDestroyed;
    },
    hide() {
      if (this.isFullScreen) {
        document.exitFullscreen()
      }
      this.playerStatus = 3
    },
    fullScreen() {
      if (this.isFullScreen) {
        this.isFullScreen = false;
        document.exitFullscreen();
      } else {
        this.isFullScreen = true;
        this.$refs.playerBox.requestFullscreen();
      }

    },
    async initMovieInfo() {
      if (this.isDownloadTaskFile) {
        return;
      }
      let videoInfoRes = await this.$http.post("/movie/file/parent/info/" + this.movieFileId);
      this.videoInfo = Object.assign(this.videoInfo, DEFAULT_MOVIE_DETAIL, videoInfoRes.data);
    },
    /**
     * 播放方法
     * @param downloadTaskFileId 下载文件id
     * @param movieFileId
     * @param movieId
     * @param tvId
     * @param tvSeasonId
     * @param tvEpisodeId
     * @param time
     * @param playList
     * @param playerType
     * @returns {Promise<void>}
     */
    async playEventFun({
                         downloadTaskFileId,
                         movieFileId,
                         movieId,
                         tvId,
                         tvSeasonId,
                         tvEpisodeId,
                         time,
                         playList,
                         playerType
                       }) {
      console.log("开始播放影片", this.movieFileId, movieFileId, downloadTaskFileId, time);
      if (!this.isInitedVideo) {
        await this.initVideoComponent()
      }
      let targetMovieFileId = undefined;
      let lastPlayInfo = undefined;

      if (playList) {
        this.playList = playList
      } else {
        this.playList = []
      }
      this.currIndex = -1;
      if (!downloadTaskFileId) {
        this.isDownloadTaskFile = false;
      }


      if (downloadTaskFileId) {
        targetMovieFileId = downloadTaskFileId;
        this.isDownloadTaskFile = true;
      } else if (movieFileId) {
        targetMovieFileId = movieFileId;
        lastPlayInfo = (await this.$http.post('/movie/file/lastPlayInfo/' + movieFileId)).data;
      } else if (movieId) {
        lastPlayInfo = (await this.$http.post('/movie/lastPlayInfo/' + movieId)).data;
        targetMovieFileId = lastPlayInfo.movieFileId;
        this.movieId = movieId;

      } else if (tvId) {
        lastPlayInfo = (await this.$http.post('/tv/lastPlayInfo/tv/' + tvId)).data;
        targetMovieFileId = lastPlayInfo.movieFileId;
        if (this.playList.length <= 0 && lastPlayInfo.episodes) {
          this.playList = lastPlayInfo.episodes.map(v => {
            return {
              title: `第${v.number}话 ${v.title}`,
              movieFileId: v.videoFileId
            };
          })
        }
      } else if (tvSeasonId) {
        lastPlayInfo = (await this.$http.post('/tv/lastPlayInfo/tvSeason/' + tvSeasonId)).data;
        targetMovieFileId = lastPlayInfo.movieFileId;
        if (this.playList.length <= 0 && lastPlayInfo.episodes) {
          this.playList = lastPlayInfo.episodes.map(v => {
            return {
              title: `第${v.number}话 ${v.title}`,
              movieFileId: v.videoFileId
            };
          })
        }
      } else if (tvEpisodeId) {
        lastPlayInfo = (await this.$http.post('/tv/lastPlayInfo/tvEpisode/' + tvEpisodeId)).data;
        targetMovieFileId = lastPlayInfo.movieFileId;
        if (this.playList.length <= 0 && lastPlayInfo.episodes) {
          this.playList = lastPlayInfo.episodes.map(v => {
            return {
              title: `第${v.number}话 ${v.title}`,
              movieFileId: v.videoFileId
            };
          })
        }
      } else {
        return;
      }

      if (playerType === 'mxPlayer') {
        let href = `intent:${location.protocol}//${location.host}/api/${this.isDownloadTaskFile ? 'downloadTaskFile' : 'movie'}/stream/play/${targetMovieFileId}.mkv?token=${this.token}#Intent;package=com.mxtech.videoplayer.ad;S.title=${this.videoInfo.title};end`;
        console.log(href)
        window.location.href = href
        return;
      }
      if (playerType === 'potPlayer') {

        let href1 = `potplayer://${location.protocol}//${location.host}/api/${this.isDownloadTaskFile ? 'downloadTaskFile' : 'movie'}/stream/play/${targetMovieFileId}.mkv?token=${this.token}`;
        console.log(href1)
        window.location.href = href1
        return;
      } else if (playerType === 'copy') {
        navigator.clipboard.writeText(`${location.protocol}//${location.host}/api/${this.isDownloadTaskFile ? 'downloadTaskFile' : 'movie'}/stream/play/${targetMovieFileId}.mkv?token=${this.token}`)
            .then(function () {
              console.log('文本已成功复制到剪贴板');
            }).catch(function (err) {
          console.error('复制失败: ', err);
        });
        return;
      } else if (this.movieFileId !== targetMovieFileId) {
        this.playerStatus = 2;
        this.movieFileId = targetMovieFileId
        this.videoIsError = false;
        this.videoIsLoaded = false;
        this.videoIsPlaying = false;
        this.closeALlOperation();
        await this.reloadVideo(time ? time : lastPlayInfo ? lastPlayInfo.time : 0)
      } else {
        this.playerStatus = 2;
        await this.play()
        if (time) {
          console.log("修改播放进度", time);
          await this.setCurrentTime(time)
        }
      }
      if (this.playList.length > 0) {
        this.currIndex = this.playList.findIndex(v => v.movieFileId === this.movieFileId || this.movieId === v.movieId)
        console.log("this.currIndex", this.currIndex, this.playList);

        // if(!this.playList[this.currIndex].movieFileId){
        this.playList[this.currIndex].movieFileId = this.movieFileId
        // }
        console.log("this.playList", this.playList);

      }
      this.check();
      console.log("开始播放影片end", this.movieFileId, time);
    },
    /**
     * 初始化播放器
     * @param time 起始时间点
     */
    async reloadVideo(time) {
      this.pause("reloadVideo")
      this.config = Object.assign(this.config, DEFAULT_PLAYER_CONFIG);
      this.showSettingExtendBox = false;
      this.videoInfo = Object.assign(this.videoInfo, DEFAULT_MOVIE_DETAIL)
      await this.initMovieInfo();
      this.config = Object.assign(this.config, this.videoInfo.viewConfig);
      console.log("this.config", this.config, this.videoInfo)
      this.player.src({
        src: `/api/${this.isDownloadTaskFile ? 'downloadTaskFile' : 'movie'}/stream/play/${this.movieFileId}?token=${this.token}`,
        type: 'video/mp4'
      });
      console.info("播放器" + this.player);

      this.initTime(time)
      await this.selectSubtitle(false);
      await this.setVolume(1);
      await this.play()
      this.selectPlayRate(false);
    },
    async initVideoComponent() {
      this.isInitedVideo = true;
      await awaitTime(1);
      // await this.initMovieInfo();
      return new Promise((resolve) => {
        this.$nextTick(() => {
          // let src = `/api/movie/stream/play/${this.movieFileId}`;
          // console.debug('initVideoComponentFun', this.movie, src);
          this.player = videojs('movie-player-obj', {
            userActions: {
              click: false
            },
            // sources: [{
            //   src,
            //   type: 'video/mp4'
            // }],
            // sources: [],
            preload: 'auto',
            muted: false,
            controls: false,
            autoplay: false,
            // width:'100%',
            // fluid: true,
            // height: '100%',
            // fullscreen: true
          }, async () => {
            videojs.log('Your player is ready!', this.videoInfo, `/api/movie/stream/play/${this.movieFileId}`, this.player);
            this.initedVideoComponent = true
            this.addPlayerListener()
            // await this.getDuration()
            // this.volume = this.getVolume();
            resolve();
          });
        })
      });

    },
    initTime(time) {
      console.info("初始化时间" + this.player, time)
      if (time) {
        this.setCurrentTime(time);
      } else if (this.videoInfo.lastViewPoint && this.videoInfo.lastViewPoint > 0) {
        this.setCurrentTime(this.videoInfo.lastViewPoint);
      } else {
        this.setCurrentTime(0);
      }
    },
    init() {
      console.log("正在初始化=======================================================")
      this.isIndicating = false;
      this.initedVideoComponent = false
      //挂载事件
      console.log("播放器", this.$playerEvent);
    },
    /**
     * 获取最大播放时长
     */
    async getDuration() {
      // eslint-disable-next-line use-isnan
      if (!Number.isNaN(this.player.duration())) {
        this.totalTime = this.player.duration();
      } else {
        for (let i = 0; i < 100; i++) {
          await awaitTime(100);
          if (!Number.isNaN(this.player.duration())) {
            this.totalTime = this.player.duration();
            return;
          }
        }
      }
    },
    addPlayerListener() {
      this.player.on("pause", () => {
        console.debug("视频暂停播放")
        this.videoIsPlaying = false
      });

      this.player.on("waiting", () => {
        console.debug("等待数据")
        this.videoIsPlaying = false
      });

      this.player.on("play", () => {
        console.debug("视频开始播放")
        this.videoIsPlaying = true
      });
      this.player.on("playing", () => {
        console.debug("视频播放中")
        this.check();

        this.videoIsPlaying = true
      });

      this.player.on("timeupdate", () => {
        this.check();

        let curr = this.player.currentTime()
        console.debug("播放时长改变", curr);
        if (this.isIndicating) {
          return
        }
        this.currentTime = curr
        this.convertTimeText()
        this.reportViewPoint();
      })

      this.player.on("loadstart", () => {
        console.debug("开始请求数据 ");
      })
      this.player.on("progress", () => {
        console.debug("正在请求数据 ");

      })
      this.player.on("loadedmetadata", (data) => {
        this.videoIsLoaded = true
        console.info("获取资源长度完成 ", data)
        console.info("总时长：", this.player.duration(), "当前时间：", this.time)
        setTimeout(() => {
          let audioTracks = this.player.audioTracks()
          console.info("audioTracks", this.player, audioTracks);
        }, 5000)

        this.getDuration()

      })
      this.player.on("canplaythrough", () => {
        console.debug("视频源数据加载完成")
      })


      this.player.on("ended", async () => {
        console.debug("视频播放结束");
        await this.getNext()
        this.closeALlOperation();
        this.showNextExtendBox = true
      });
      this.player.on("error", () => {
        this.videoIsError = true;
        console.debug("加载错误")
      });
      this.player.on("seeking", () => {
        console.debug("视频跳转中");
      })
      this.player.on("seeked", () => {
        console.debug("视频跳转结束");
      })
      this.player.on("ratechange", () => {
        console.debug("播放速率改变")
      });

      this.player.on("volumechange", () => {
        console.debug("音量改变");
      })
      this.player.on("stalled", () => {
        console.debug("网速异常");
      })
    },
  }
}
</script>

<style lang="scss">
@import '@/styles/moviePlayer/index.scss';
@import '@/styles/moviePlayer/videoPlugin.scss';
@import '@/styles/moviePlayer/playerPlayList.scss';
@import '@/styles/moviePlayer/responsive.scss';


</style>
