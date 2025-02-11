<template>
  <div class="movie-item"
       @contextmenu.prevent="contextMenu"
       :class="{'new':isNew(movieData)}"
       :style="{padding:padding+'px'}"
       v-loading="loading">
    <div style="display: block;background: rgba(0,0,0,0.38);"
         :style="{width:'100%',height:0,paddingBottom:heightRate+'%'}" v-if="!active"></div>
    <cover-image :key="movieData.id"
                 :src="`/api/resource/movie/${movie.id}/${useBackground?'background':'poster'}/byte?width=${imgWidth}${movieData.posterVersion!==1?'&version='+movieData.posterVersion:''}`"
                 :float-image-src="`/api/resource/movie/${movieData.id}/preview/byte`"
                 class="poster"
                 v-if="active&&movie.id"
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
            <div class="mask" :class="{selectMode:isSelected}" @click="movieClickHandle(movieData)">
              <!--左上角多选按钮-->
              <i v-show="showSelectBtn" class="el-icon-circle-check select " :class="{selected:isSelected}"
                 @click.stop="selectItem"></i>
              <!--编辑按钮-->
              <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editMovie"
                 v-if="!isSelectMode"></i>
              <!--右下角设置按钮-->
              <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="contextMenu"
                 v-if="!isSelectMode"></i>
              <!--中间区域播放按钮-->
              <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>
            </div>
          </template>
          <div class="entity-progress-box" v-if="movieData.viewed===-1&&movieData.viewedPercent&&movieData.viewedPercent>0&&movieData.viewedPercent<1">
            <div class="entity-progress" :style="{width:movieData.viewedPercent*100+'%'}"></div>
          </div>
        </template>
      </template>
    </cover-image>
    <div class="one-line main-desc" v-show="showTitle" :title="movieData.title">
      <div class="land"></div>
      <span class="text ">{{ movieData.title }}</span>
    </div>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
      <span class="text " v-else v-show="movieData[secondDescProperty]">{{ movieData[secondDescProperty] }} </span>
    </div>
    <div class="one-line third-desc" v-show="showThirdDesc">
      <div class="land"></div>
      <span v-if="thirdDescProperty.indexOf('bitRate')<0&&thirdDescProperty.indexOf('frameRate')<0&&thirdDescProperty.indexOf('Rate')>=0">
        <rate-label :rate="movieData.extendProperty" :type="thirdDescProperty" v-if="thirdDescProperty!=='userRate'&&thirdDescProperty!=='userAvgRate'&&movieData.extendProperty"></rate-label>
        <user-rate-label :library-id="movieData.libraryId" :rate="movieData.userRate" :entity-id="movieData.id" v-if="thirdDescProperty==='userRate'"></user-rate-label>
        <user-rate-label :rate="movieData.extendProperty" v-if="thirdDescProperty==='userAvgRate'"></user-rate-label>
      </span>
      <span class="text " v-else-if="thirdDescProperty!=='userRate'">
      {{ movieData.extendProperty }}
      </span>
    </div>
  </div>
</template>

<script>
import '@/styles/MovieItem.scss'
import CoverImage from "../component/CoverImage"
import RateLabel from "../component/RateLabel"
import UserRateLabel from "../component/UserRateLabel.vue"
import {DEFAULT_MOVIE_DETAIL, isAndroid, isPC} from "@/utils/FunUtils";

export default {
  name: 'movie-item',
  components: {RateLabel, CoverImage, UserRateLabel},
  props: {
    /**
     * 影片信息
     */
    movie: Object,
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
      movieData: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      movieList: [],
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
      return this.$store.state.multipleSelectHeader.type === 1 && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.movie.id) >= 0;
    },
  },
  watch: {
    movie() {
      this.movieData = Object.assign(this.movieData, DEFAULT_MOVIE_DETAIL, this.movie)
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
    this.movieData = Object.assign(this.movieData, this.movie)
  },
  methods: {
    isNew(movieData) {
      return (!movieData.lastViewTime) && (!movieData.viewed)
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'movie') {
        return;
      }
      if (item.payload !== this.movie.id) {
        return;
      }
      console.info("refreshInfo On ", item);
      this.refresh();
    },
    async play() {
      this.$playerEvent.$emit("play", {movieId: this.movie.id})
    },
    editMovie() {
      this.$store.dispatch("movieEdit/show", {movieId: this.movieData.id})
    },
    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/movie/info/' + this.movie.id, {})

      if (result.data) {
        this.movieData = Object.assign(this.movieData, result.data);
        this.$emit("update:movie", result.data)
      }
      this.loading = false;
    },
    selectItem() {
      this.$emit("select", this.movie, this.isSelected);
      this.$store.dispatch('multipleSelectHeader/select', {entity: this.movieData, isToggle: true});
    },
    movieClickHandle(movie) {
      if (this.preventClickEvent) {
        return;
      }
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/movieDetail",
            query: {
              movieId: movie.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/movieDetail",
            query: {
              movieId: movie.id
            }
          });
        }
      } else {
        this.selectItem();
      }

    },
    async viewedMovie() {
      // 上报该影片已看消息
      await this.$http.post(`/user/entity/movie/viewed/${this.movie.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedMovie() {
      // 上报该影片未看消息
      await this.$http.post(`/user/entity/movie/unViewed/${this.movie.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    async getCollectionMenu(movie) {
      //获取集合
      let menu = [{
        label: "添加到收藏集",
        onClick: async () => {
          //  打开选择收藏集页面
          this.$store.dispatch("entityBindCollection/show", {libraryId: movie.libraryId, entityIdList: [movie.id]})
        }
      }];

      return menu;
    },
    getViewedMenu(movie) {

      let viewedMenu = [];
      if (movie.viewed === 1) {
        viewedMenu.push({
          label: "标记为未播放",
          onClick: async () => {
            this.loading = true
            await this.unViewedMovie()
            this.loading = false
          }
        })
      } else if (movie.viewed === -1) {
        viewedMenu.push({
          label: "标记为已播放",
          onClick: async () => {
            this.loading = true
            await this.viewedMovie()
            this.loading = false
          }
        })
        viewedMenu.push({
          label: "标记为未播放",
          onClick: async () => {
            this.loading = true
            await this.unViewedMovie()
            this.loading = false
          }
        })

      } else {
        //未播放
        viewedMenu.push({
          label: "标记为已播放",
          onClick: async () => {
            this.loading = true
            await this.viewedMovie()
            this.loading = false
          }
        })
      }
      return viewedMenu;
    },
    async contextMenu(event) {
      let movie = this.movieData
      console.info("event is ", event);
      if (this.loading) {
        return;
      }
      this.loading = true


      let viewedMenu = this.getViewedMenu(movie)
      let collectionMenu = await this.getCollectionMenu(movie)
      this.loading = false
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "匹配",
            divided: false,
            onClick: () => {
              this.$store.dispatch("movieMatch/show", {movieId: this.movie.id, title: this.movieData.title})
            }
          },
          ...viewedMenu,
          {
            label: "刷新数据",
            children: [
              {
                label: "刷新元数据",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movie/operate/updateVAS/" + this.movie.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "刷新影片评分",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movie/operate/refreshRate/" + this.movie.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "更新影片内容",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movie/match/refreshBindData/" + this.movie.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "自动匹配Dmm",
                divided: false,
                onClick: () => {
                  this.$http.post("/movie/operate/autoMatchByDmm/" + this.movie.id);
                }
              },
              {
                label: "检测并取回本地",
                divided: false,
                onClick: () => {
                  this.$http.post("/movie/operate/checkAndRecoveryData/" + this.movie.id);
                }
              },
            ]
          },
          {
            label: "视频操作",
            divided: false,
            children: [
              ...(isAndroid() ? [{
                label: "通过mxPlayer播放",
                onClick: () => {

                  // this.$http.post("/movie/operate/convertVideoAddMetadata/" + this.movie.id);
                  this.$playerEvent.$emit("play", {movieId: this.movie.id, playerType: "mxPlayer"})

                }
              }] : []),
              ...(isPC() ? [{
                label: "通过potPlayer播放",
                onClick: () => {

                  // this.$http.post("/movie/operate/convertVideoAddMetadata/" + this.movie.id);
                  this.$playerEvent.$emit("play", {movieId: this.movie.id, playerType: "potPlayer"})

                }
              }] : []),
              {
                label: "复制播放链接",
                onClick: () => {
                  this.$playerEvent.$emit("play", {movieId: this.movie.id, playerType: "copy"})


                }
              },
              {
                label: "同步影片信息至metadata区",
                onClick: () => {
                  this.$http.post("/movie/operate/convertVideoAddMetadata/" + this.movie.id);
                }
              },
              {
                label: "重新生成nfo",
                onClick: () => {
                  this.$http.post("/movie/operate/reGenerateNfo/" + this.movie.id);
                }
              },
              {
                label: "上传百度云",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movie/operate/uploadBd/" + this.movie.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "仅上传百度云预览图",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/movie/operate/generateVideoPreview/" + this.movie.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "整理文件",
                onClick: () => {
                  this.$http.post("/movie/operate/organize/" + this.movie.id);
                }
              },
              {
                label: "下载",
                divided: false,
                onClick: async () => {
                  let res = (await this.$http.post(`/api/resource/download/movie/movie/${this.movie.id}`)).data;
                  console.debug(res);
                  window.open(`/api/resource/download/movie/movie/${this.movie.id}?token=${res}`);

                }
              },


            ]
          },
          {
            label: "影片信息",
            divided: false,
            children: [
              {
                label: "编辑",
                onClick: () => {
                  this.editMovie()
                }
              },
              {
                label: "添加到",
                children: [
                  ...collectionMenu]
              },
              {
                label: "文件信息",
                onClick: () => {
                  this.$store.dispatch("movieFileInfo/show", {movieId: this.movie.id})
                }
              },

            ]
          },
          {
            label: "分离",
            divided: false,
            onClick: () => {
              this.$http.post("/movie/operate/detach/" + this.movie.id);
            }
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {

              this.$confirm('是否确认删除影片, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/movie/delete/" + this.movie.id);
              }).catch(() => {

              });
            }
          },
          {
            label: "播放历史",
            divided: false,
            onClick: () => {
              //TODO
              this.$router.push({
                path: "/main/viewLog",
                query: {
                  movieId: movie.id
                }
              })
              this.$store.dispatch('background/changeBackground', `/api/resource/movie/${movie.id}/background/byte?${movie.backgroundVersion !== 1 ? '&version=' + movie.backgroundVersion : ''}`);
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
