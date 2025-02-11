<template>
  <div class="movie-item"
       @contextmenu.prevent="contextMenu"
       :class="{'new':isNew(movieFileData)}"
       :style="{padding:padding+'px'}"
       v-loading="loading">
    <div style="display: block;background: rgba(0,0,0,0.38);"
         :style="{width:'100%',height:0,paddingBottom:heightRate+'%'}" v-if="!active"></div>
    <cover-image :key="movieFileData.id"
                 :src="`/api/resource/movieFile/${movieFile.id}/poster/byte?width=${imgWidth}`"
                 :float-image-src="`/api/resource/movieFile/${movieFile.id}/preview/byte`"
                 class="poster"
                 v-if="active&&movieFile.id"
                 :lazy="posterLazy"
                 :delay-init="posterDelayInit"
                 :heightRate="heightRate"
                 :lazy-distance="lazyDistance"
                 :use-real-scale="useRealScale"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
    >
      <template #mask="{status:{isHover}}">
        <template v-if="active">
          <template v-if="isHover||isSelected">
            <div class="mask" :class="{selectMode:isSelected}" @click="movieFileClickHandle(movieFileData)">
              <!--左上角多选按钮-->
              <i v-show="showSelectBtn" class="el-icon-circle-check select " :class="{selected:isSelected}"
                 @click.stop="selectItem"></i>
              <!--编辑按钮-->
              <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editMovieFile"
                 v-if="!isSelectMode"></i>
              <!--右下角设置按钮-->
              <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="contextMenu"
                 v-if="!isSelectMode"></i>
              <!--中间区域播放按钮-->
              <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>
            </div>
          </template>
          <div class="entity-progress-box" v-if="movieFileData.viewed===-1&&movieFileData.viewedPercent&&movieFileData.viewedPercent>0&&movieFileData.viewedPercent<1">
            <div class="entity-progress" :style="{width:movieFileData.viewedPercent*100+'%'}"></div>
          </div>
        </template>
      </template>
    </cover-image>
    <div class="one-line main-desc" v-show="showTitle" :title="movieFileData.fileName">
      <div class="land"></div>
      <span class="text ">{{ movieFileData.fileName }}</span>
    </div>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
      <span class="text " v-else v-show="movieFileData[secondDescProperty]">{{
          movieFileData[secondDescProperty]
        }} </span>
    </div>
    <div class="one-line third-desc" v-show="showThirdDesc">
      <div class="land"></div>
      <span v-if="thirdDescProperty.indexOf('bitRate')<0&&thirdDescProperty.indexOf('frameRate')<0&&thirdDescProperty.indexOf('Rate')>=0">
        <rate-label :rate="movieFileData.extendProperty" :type="thirdDescProperty" v-if="thirdDescProperty!=='userRate'&&thirdDescProperty!=='userAvgRate'&&movieFileData.extendProperty"></rate-label>
        <user-rate-label :library-id="movieFileData.libraryId" :rate="movieFileData.userRate" :entity-id="movieFileData.id" v-if="thirdDescProperty==='userRate'"></user-rate-label>
        <user-rate-label :rate="movieFileData.extendProperty" v-if="thirdDescProperty==='userAvgRate'"></user-rate-label>
      </span>
    </div>
  </div>
</template>

<script>
import '@/styles/MovieItem.scss'
import CoverImage from "../component/CoverImage"
import RateLabel from "../component/RateLabel"
import UserRateLabel from "../component/UserRateLabel.vue"
import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'movie-file-item',
  components: {RateLabel, CoverImage, UserRateLabel},
  props: {
    /**
     * 影片信息
     */
    movieFile: Object,
    coverImagePaintHandleFun: Function,
    imgWidth: {
      type: Number,
      default: 360
    },
    posterDelayInit: {
      type: Number,
      default: 0
    },
    padding: {
      type: Number,
      default: 0
    },
    useBackground: {
      type: Boolean,
      default: false
    },
    //使用真实比例 false 则按照固定比例 heightRate 封面模式  true则加载后按照真实比例
    useRealScale: {
      type: Boolean,
      default: false,
    },
    showSelectBtn: {
      type: Boolean,
      default: true
    },
    //是否禁用图片点击事件
    preventClickEvent: {
      type: Boolean,
      default: false
    },
    lazyDistance: {
      type: Number,
      default: 0
    },
    showEditBtn: {
      type: Boolean,
      default: true
    },
    /**
     *  是否显示第二行的描述
     */
    showSecondDesc: {
      type: Boolean,
      default: true
    },
    secondDescProperty: {
      type: String,
      default: 'year'
    },
    secondDescCustom: String,


    showThirdDesc: {
      type: Boolean,
      default: false
    },
    thirdDescProperty: {
      type: String,
      default: 'title'
    },
    showPlayBtn: {
      type: Boolean,
      default: true
    },
    posterLazy: {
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
    showTitle: {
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
    /**
     * 跳转方式 push replace
     */
    routeMode: {
      type: String,
      default: 'push'
    }
  },
  data() {
    return {
      movieFileData: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      movieFileList: [],
      loading: false,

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
      return this.$store.state.multipleSelectHeader.type === 1 && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.movieFile.id) >= 0;
    },
  },
  watch: {
    movieFile() {
      this.movieFileData = Object.assign(this.movieFileData, DEFAULT_MOVIE_DETAIL, this.movieFile)
    },
    isSelected(v) {
      if (v) {
        this.$emit("selected");
      } else {
        this.$emit("unselected");
      }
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
    this.movieFileData = Object.assign(this.movieFileData, this.movieFile)
  },
  methods: {
    isNew(movieFileData) {
      return (!movieFileData.lastViewTime) && (!movieFileData.viewed)
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'movieFile') {
        return;
      }
      if (item.payload !== this.movieFile.id) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.refresh();
    },
    async play() {
      // await this.refresh()
      this.$playerEvent.$emit("play", {movieFileId: this.movieFile.id})
    },
    editMovieFile() {
      this.$store.dispatch("movieEdit/show", {movieId: this.movieFileData.id})
    },
    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/movieFile/info/' + this.movieFile.id, {})

      if (result.data) {
        this.movieFileData = Object.assign(this.movieFileData, result.data);
        this.$emit("refresh", result.data)
      } else {
        this.$emit("onDelete")
      }
      this.loading = false;
    },
    selectItem() {
      this.$emit("select", this.movieFile, this.isSelected);
      this.$store.dispatch('multipleSelectHeader/select', {entity: this.movieFileData, isToggle: true});
    },
    movieFileClickHandle(movieFile) {
      if (this.preventClickEvent) {
        return;
      }
      // if (!this.isSelectMode) {
      //   if (this.routeMode === 'push') {
      //     this.$router.push({
      //       path: "/main/movieFileDetail",
      //       query: {
      //         movieFileId: movieFile.id
      //       }
      //     });
      //   } else {
      //     this.$router.replace({
      //       path: "/main/movieFileDetail",
      //       query: {
      //         movieFileId: movieFile.id
      //       }
      //     });
      //   }
      // } else {
      //   this.selectItem();
      // }

    },
    async viewedMovieFile() {
      // 上报该影片已看消息
      await this.$http.post(`/user/entity/movieFile/viewed/${this.movieFile.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedMovieFile() {
      // 上报该影片未看消息
      await this.$http.post(`/user/entity/movieFile/unViewed/${this.movieFile.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    async getCollectionMenu(movieFile) {
      //获取集合
      let menu = [{
        label: "添加到收藏集",
        onClick: async () => {
          //  打开选择收藏集页面
          this.$store.dispatch("entityBindCollection/show", {
            libraryId: movieFile.libraryId,
            entityIdList: [movieFile.id]
          })
        }
      }];

      return menu;
    },
    getViewedMenu(movieFile) {

      let viewedMenu = [];
      return viewedMenu;
      // if (movieFile.viewed === 1) {
      //   viewedMenu.push({
      //     label: "标记为未播放",
      //     onClick: async () => {
      //       this.loading = true
      //       await this.unViewedMovieFile()
      //       this.loading = false
      //     }
      //   })
      // } else if (movieFile.viewed === -1) {
      //   viewedMenu.push({
      //     label: "标记为已播放",
      //     onClick: async () => {
      //       this.loading = true
      //       await this.viewedMovieFile()
      //       this.loading = false
      //     }
      //   })
      //   viewedMenu.push({
      //     label: "标记为未播放",
      //     onClick: async () => {
      //       this.loading = true
      //       await this.unViewedMovieFile()
      //       this.loading = false
      //     }
      //   })
      //
      // } else {
      //   //未播放
      //   viewedMenu.push({
      //     label: "标记为已播放",
      //     onClick: async () => {
      //       this.loading = true
      //       await this.viewedMovieFile()
      //       this.loading = false
      //     }
      //   })
      // }
      // return viewedMenu;
    },
    async contextMenu(event) {
      let movieFile = this.movieFileData
      console.info("event is ", event);
      if (this.loading) {
        return;
      }
      this.loading = true


      let viewedMenu = this.getViewedMenu(movieFile)
      let collectionMenu = await this.getCollectionMenu(movieFile)
      this.loading = false
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          // {
          //   label: "匹配",
          //   divided: false,
          //   onClick: () => {
          //     this.$store.dispatch("movieFileMatch/show", {
          //       movieFileId: this.movieFile.id,
          //       title: this.movieFileData.title
          //     })
          //   }
          // },
          // ...viewedMenu,
          {
            label: "刷新数据",
            children: [
              {
                label: "刷新元数据",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movieFile/operate/updateVAS/" + this.movieFile.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
            ]
          },
          {
            label: "视频操作",
            divided: false,
            children: [
              // {
              //   label: "同步影片信息至metadata区",
              //   onClick: () => {
              //     this.$http.post("/movieFile/operate/convertVideoAddMetadata/" + this.movieFile.id);
              //   }
              // },
              // {
              //   label: "上传百度云",
              //   divided: false,
              //   onClick: async () => {
              //     this.loading = true
              //     try {
              //       await this.$http.post("/movieFile/operate/uploadBd/" + this.movieFile.id);
              //     } finally {
              //       this.loading = false
              //     }
              //   }
              // },
              // {
              //   label: "仅上传百度云预览图",
              //   divided: false,
              //   onClick: async () => {
              //     this.loading = true
              //     try {
              //       await this.$http.post("/movieFile/operate/generateVideoPreview/" + this.movieFile.id);
              //     } finally {
              //       this.loading = false
              //     }
              //   }
              // },
              {
                label: "下载",
                divided: false,
                onClick: async () => {
                  let res = (await this.$http.post(`/api/resource/download/movie/movieFile/${this.movieFile.id}`)).data;
                  console.debug(res);
                  window.open(`/api/resource/download/movie/movieFile/${this.movieFile.id}?token=${res}`);

                }
              },
            ]
          },
          {
            label: "影片信息",
            divided: false,
            children: [
              {
                label: "文件信息",
                onClick: () => {
                  this.$store.dispatch("movieFileInfo/show", {movieFileId: this.movieFile.id})
                }
              },

            ]
          },
          {
            label: "播放历史",
            divided: false,
            onClick: () => {
              //TODO
              this.$router.push({
                path: "/main/viewLog",
                query: {
                  movieFileId: movieFile.id
                }
              })
              this.$store.dispatch('background/changeBackground', `/api/resource/movieFile/${movieFile.id}/background/byte?${movieFile.backgroundVersion !== 1 ? '&version=' + movieFile.backgroundVersion : ''}`);
            }
          },

        ]
      });
      return false;
    },


  }
}

</script>

<style lang="scss">

</style>
