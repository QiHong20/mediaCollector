<template>
  <div class="movie-file-item" v-loading="loading" @contextmenu.prevent="movieFileContextMenu(movieFile)">
    <template v-if="showType===1">
      <template v-if="movieFile.typeName">
        <div class="type-name">
          {{ movieFile.typeName }}:
        </div>
      </template>
      <div class="file-box" v-if="isBelong(movieFile)">
        <div class="file-title"> {{
            movieFile.fileName
          }}<span class="remark" v-if="movieFile.isBackup"> (已备份)</span></div>
        <el-button size="mini" @click="previewImage" v-if="movieFile.isImage">预览</el-button>
        <el-button size="mini" @click="unbind" v-if="!movieFile.isVideo">解除绑定</el-button>
      </div>
      <div class="file-box" v-else>
        <div class="file-title"> {{ movieFile.fileName }}
          <span class="remark" v-if="movieFile.isBackup"> (已备份)</span></div>
        <el-button size="mini" @click="previewImage" v-if="movieFile.isImage">预览</el-button>
        <el-button size="mini" @click="bind" v-if="isNotBelong(movieFile)">
          绑定
        </el-button>
        <el-button size="mini" @click="bind" v-else>解除并绑定</el-button>
      </div>
    </template>

    <template v-else>
      <cover-image :key="movieFile.url"
                   @click.native="movieFile.isImage&&previewImage()"
                   :src="movieFile.isImage?movieFile.url:null"
                   @rendered="hideMask"
                   class="poster"
                   :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
      >
        <template slot="mask">
          <transition name="el-fade-in">
            <div class="placeholder" v-if="showMask">
              <div class="movie-file-type" :data-type="movieFile.type">
                <!--                <template v-if="movieFile.isVideo">视频</template>-->
                <!--                <template v-if="movieFile.isSubtitle">字幕</template>-->
                <!--                <template v-if="movieFile.isNfo">NFO</template>-->
                <!--                <template v-if="movieFile.isImage">图片</template>-->
                {{ movieFile.typeName }}
              </div>
            </div>
          </transition>
        </template>
      </cover-image>
      <el-tooltip popper-class="tooltip-box" effect="dark" :content="movieFile.fileName" placement="top">
        <div class="one-line" v-show="showTitle">
          <div class="land"></div>
          <span class="text">{{ movieFile.fileName }}</span>
        </div>
      </el-tooltip>
    </template>


    <template v-if="movieFile.isImage">
      <el-dialog
          :visible.sync="previewImageVisible"
          :show-close="true"
          :append-to-body="true"
          :width="isSmallScreen?'95%':'70%'">
        <cover-image :key="current.id"
                     :src="current.url"
                     :lazy="false"/>
      </el-dialog>
    </template>

    <el-divider class="divider"></el-divider>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import 'viewerjs/dist/viewer.css'


export default {
  name: 'movie-file-item',
  components: {CoverImage},
  props: {
    /**
     * 影片信息
     */
    movieFile: Object,
    showType: Number,
    movieId: Number,
    tvId: Number,
    tvSeasonId: Number,
    tvEpisodeId: Number,
    /**
     * 是否选中
     */
    selected: {
      type: Boolean,
      default: false
    },
    filePath: {
      type: String,
      default: ""
    },
    libraryId: null,
    coverImagePaintHandleFun: Function,
    selectMode: {
      type: Boolean,
      default: false
    },
    showSelectBtn: {
      type: Boolean,
      default: true
    },
    showEditBtn: {
      type: Boolean,
      default: true
    },
    showPlayBtn: {
      type: Boolean,
      default: true
    },
    showTitle: {
      type: Boolean,
      default: true
    },
  },

  data() {
    return {
      isSelected: false,
      isSelectMode: false,
      previewImageVisible: false,
      current: {id: null, url: null},
      loading: false,
      showMask: true,
    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    selected() {
      this.isSelected = this.selected;
    },
    selectMode() {
      this.isSelectMode = this.selectMode;
    },
  },
  mounted() {
    this.isSelected = this.selected;
    this.isSelectMode = this.selectMode;
  },
  methods: {
    isNotBelong(v) {
      if (this.tvEpisodeId) {
        return !v.tvEpisodeId
      }
      if (this.tvId) {
        return !v.tvId
      }
      if (this.tvSeasonId) {
        return !v.tvSeasonId
      }
      if (this.movieId) {
        return !v.movieId
      }
    },
    isBelong(movieFile) {
      if (this.movieId) {
        return movieFile.movieId === this.movieId;
      }

      if (this.tvEpisodeId) {
        return movieFile.tvEpisodeId === this.tvEpisodeId;
      }

      if (this.tvSeasonId) {
        return movieFile.tvSeasonId === this.tvSeasonId;
      }

      if (this.tvId) {
        return movieFile.tvId === this.tvId;
      }
      return false;


    },

    clickHandle() {
      this.$emit("click");
    },
    selectItem() {
      // console.debug(this.isSelectMode, this.selectMode);

      this.isSelected = !this.isSelected
      this.$emit("select", this.movieFile, this.isSelected);
    },
    movieFileClickHandle(movieFile) {
      if (!this.isSelectMode) {
        this.$router.push({
          path: "/main/movieFileDetail",
          query: {
            movieFileId: movieFile.id
          }
        });
      } else {
        this.selectItem();
      }

    },
    movieFileContextMenu(movieFile) {
      console.info(movieFile, "右键事件");
      this.$contextmenu({
        items: [
          {
            label: "获取信息",
            divided: false,
            onClick: () => {
            }
          },
          {
            label: this.isNotBelong(this.movieFile) ? "绑定" : !this.isBelong(this.movieFile) ? "解除并绑定" : "解绑",
            divided: false,
            onClick: async () => {
              if (this.isNotBelong(this.movieFile)) {
                await this.$http.post(`/movie/file/bind`, {
                  movieId: this.movieId,
                  tvEpisodeId: this.tvEpisodeId,
                  tvSeasonId: this.tvSeasonId,
                  tvId: this.tvId,
                  movieFileId: this.movieFile.id
                });
                this.$message.success("绑定成功");
                this.$emit("binded")
              } else {
                await this.$http.post(`/movie/file/unbind/${this.movieFile.id}`)
                this.$message.success("解绑成功");
                this.$emit("unbind")
              }
            }
          },

          {
            label: "修改类型",
            divided: false,
            children: [
              ...(movieFile.isVideo ? [{
                label: "影片主体",
                divided: false,
                onClick: async () => {
                  await this.$http.post(`/movie/file/${movieFile.id}/type/to/0`)
                  this.$emit("changeType")
                }
              }, {
                label: "采访花絮",
                divided: false,
                onClick: async () => {
                  await this.$http.post(`/movie/file/${movieFile.id}/type/to/15`)
                  this.$emit("changeType")
                }
              }, {
                label: "额外视频",
                divided: false,
                onClick: async () => {
                  await this.$http.post(`/movie/file/${movieFile.id}/type/to/16`)
                  this.$emit("changeType")
                }
              }] : []),
              ...(movieFile.isImage ? [{
                label: "海报",
                divided: false,
                onClick: async () => {
                  await this.$http.post(`/movie/file/${movieFile.id}/type/to/3`)
                  this.$emit("changeType")
                }
              },
                {
                  label: "光盘封面",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/5`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "横幅图",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/7`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "同人画",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/8`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "原稿海报",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/9`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "略缩图",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/10`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "清晰的标志",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/11`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "护套封面",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/12`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "背景图片",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/14`)
                    this.$emit("changeType")
                  }
                },
                {
                  label: "电影图片",
                  divided: false,
                  onClick: async () => {
                    await this.$http.post(`/movie/file/${movieFile.id}/type/to/13`)
                    this.$emit("changeType")
                  }
                },] : [])

            ]
          },
        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 2284, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },
    async previewImage() {
      // this.current = Object.assign(this.current, this.movieFile);
      // this.previewImageVisible = true;
      let res = await this.$http.imageRequest.get(this.movieFile.url, {
        responseType: 'blob',
      })
      console.debug(res,);
      // console.debug(Base64.stringify(res.data), );

      let data = res.data
      // window.URL.createObjectURL(new Blob(res.data));
      let src = (window.URL ? URL : webkitURL).createObjectURL(data)
      console.debug(res, src);
      this.$viewerApi({
        // images: [this.movieFile.url],
        images: [src],
      })
    },
    hideMask() {
      // this.showMask = false;
    },
    async bind() {
      await this.$http.post(`/movie/file/bind`, {
        movieId: this.movieId,
        tvEpisodeId: this.tvEpisodeId,
        tvSeasonId: this.tvSeasonId,
        tvId: this.tvId,
        movieFileId: this.movieFile.id
      })
      this.$message.success("绑定成功");
      this.$emit("binded")
    },
    async unbind() {
      await this.$http.post(`/movie/file/unbind/${this.movieFile.id}`)
      this.$message.success("解绑成功");
      this.$emit("unbind")
    },

  }
}

</script>

<style lang="scss">

.movie-file-item {
  width: 100%;
  position: relative;
  margin: 0;
  box-sizing: border-box;

  .remark {
    font-size: 8pt;
    color: #b0b0b0;
  }

  .divider {
    margin: 6px 0;
  }

  .file-title {
    line-height: 28px;
    height: 28px;
  }

  .movie-file-type {
    font-size: 18px;
    transform: translate(-50%, -50%);
    left: 50%;
    top: 50%;
    position: absolute;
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
