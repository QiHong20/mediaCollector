<template>
  <div class="tv-episode-item"
       @contextmenu.prevent="tvEpisodeContextMenu"
       :style="{padding:padding+'px'}"
       :class="{'new':!tvEpisodeData.lastViewTime&&!tvEpisodeData.viewed}"
       v-loading="loading">
    <cover-image v-if="active&&tvEpisodeData.id"
                 :src="`/api/resource/tvEpisode/${tvEpisodeData.id}/${useBackground?'background':'poster'}/byte?width=${imgWidth}${tvEpisodeData.posterVersion!==1?'&version='+tvEpisodeData.posterVersion:''}`"
                 class="poster"
                 :heightRate="heightRate"
                 :lazy="posterLazy"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
                 :float-image-src="tvEpisodeData.previewGifUrl">

      <template #mask="{status:{isLoading,isLoaded,rendered}}">
        <template v-if="isLoading||isLoaded||rendered">
          <div class="mask" :class="{selectMode:isSelected}" @click="tvClickHandle(tvEpisodeData)">
            <!--左上角多选按钮-->
            <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
               @click.stop="selectItem"></i>
            <!--编辑按钮-->
            <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editTvEpisode" v-if="!isSelectMode"></i>
            <!--右下角设置按钮-->
            <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="tvEpisodeContextMenu"
               v-if="!isSelectMode"></i>
            <!--中间区域播放按钮-->
            <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>
          </div>
          <div style="position: absolute;bottom: 0;left: 0;right: 0;background: #aaa;border-radius: 2px;height: 4px"
               v-if="tvEpisodeData.viewedPercent&&tvEpisodeData.viewedPercent>0&&tvEpisodeData.viewedPercent<1">
            <div style="position: absolute;bottom: 0;top:0;left: 0;background: #ffa500;border-radius: 2px;"
                 :style="{width:tvEpisodeData.viewedPercent*100+'%'}"></div>
          </div>
        </template>
      </template>
    </cover-image>
    <div class="one-line" v-show="showTitle" :title="tvEpisodeData.title">
      <div class="land"></div>
      <span class="text ">{{ tvEpisodeData.title }}</span>
    </div>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
      <span class="text " v-else-if="secondDescProperty==='number'">第{{ tvEpisodeData[secondDescProperty] }}集</span>
      <span class="text " v-else>{{ tvEpisodeData[secondDescProperty] }}</span>
    </div>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import {DEFAULT_TV_EPISODE_DETAIL, isAndroid, isPC} from "@/utils/FunUtils";

export default {
  name: 'TvSeasonItem',
  components: {CoverImage,},
  props: {
    /**
     * 影片信息
     */
    tvEpisode: Object,
    tvSeason: Object,
    padding: {
      type: Number,
      default: 0
    },
    /**
     * 是否活跃（是否需要渲染）
     */
    active: {
      type: Boolean,
      default: true
    },
    useBackground: {
      type: Boolean,
      default: false
    },
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 56,
    },
    /**
     *  是否显示第二行的描述
     */
    showSecondDesc: {
      type: Boolean,
      default: false
    },
    secondDescProperty: {
      type: String,
      default: 'number'
    },
    secondDescCustom: String,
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
    selectMode: {
      type: Boolean,
      default: false
    },

    showSelectBtn: {
      type: Boolean,
      default: true
    },
    preventClickEvent: {
      type: Boolean,
      default: false
    },
    showEditBtn: {
      type: Boolean,
      default: true
    },
    showPlayBtn: {
      type: Boolean,
      default: true
    },
    posterLazy: {
      type: Boolean,
      default: true
    },
    showTitle: {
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
      tvEpisodeData: Object.assign({}, DEFAULT_TV_EPISODE_DETAIL),
      tvList: [],
      libraryId: null,
      configNumberDialog: false,
      isSelected: false,
      isSelectMode: false,
      loading: false,

    }
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
    tvEpisode() {
      this.tvEpisodeData = Object.assign(this.tvEpisodeData, DEFAULT_TV_EPISODE_DETAIL, this.tvEpisode)
    },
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
    console.debug(" this.tvEpisode", this.tvEpisode);
    this.tvEpisodeData = Object.assign(this.tvEpisodeData, this.tvEpisode)
  },
  methods: {
    async play() {
      this.$playerEvent.$emit("play", {tvEpisodeId: this.tvEpisodeData.id})

    },

    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/tv/episode/info/' + this.tvEpisode.id, {})

      if (result.data) {
        this.tvEpisodeData = Object.assign(this.tvEpisodeData, result.data);
      } else {
        this.$emit("onDelete")
      }
      this.loading = false;
    },
    selectItem() {
      // console.debug(this.isSelectMode, this.selectMode);

      this.isSelected = !this.isSelected
      this.$emit("select", this.tvEpisode, this.isSelected);
    },
    async viewedTvEpisode() {
      // 上报该影片已看消息
      await this.$http.post(`/user/entity/tvEpisode/viewed/${this.tvEpisode.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedTvEpisode() {
      // 上报该影片未看消息
      await this.$http.post(`/user/entity/tvEpisode/unViewed/${this.tvEpisode.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    tvClickHandle(tvEpisode) {
      console.debug("tvClickHandle", tvEpisode);
      if (this.preventClickEvent) {
        return;
      }
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/tvEpisodeDetail",
            query: {
              tvEpisodeId: tvEpisode.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/tvEpisodeDetail",
            query: {
              tvEpisodeId: tvEpisode.id
            }
          });
        }
      } else {
        this.selectItem();
      }

    },
    getEpisodeArr() {
      console.debug("this.tvSeason", this.tvSeason);
      let res = this.tvSeason.episodes
          .filter(v => v.matchedId)
          .map(v => v.number)
          .map(v => {
            return {
              label: "第" + v + "集",
              divided: false,
              onClick: async () => {
                await this.$http.post("/tv/episode/setNumber", {id: this.tvEpisode.id, number: v});
                this.$emit("refresh")
              }
            }
          })

      res.push({
        label: "手动设置",
        divided: false,
        onClick: () => {
          this.$prompt('请输入集数', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputPattern: /^\d+$/,
            inputErrorMessage: '请输入数字'
          }).then(async ({value}) => {
            console.debug(value)
            await this.$http.post("/tv/episode/setNumber", {id: this.tvEpisode.id, number: value});
            this.$emit("refresh")
          })
        }
      });
      return res;
    },
    getFileContextMenu(tvEpisode) {
      let arr = [{
        label: "检测并取回本地",
        divided: false,
        onClick: () => {
          this.$http.post("/tv/episode/checkAndRecoveryData/" + this.tvEpisode.id);
        }
      }];
      if (tvEpisode.videoFileId) {
        arr.push({
          label: "下载",
          divided: false,
          onClick: async () => {

            let url = `/api/resource/download/tvEpisode/movieFile/${tvEpisode.videoFileId}`;
            let res = (await this.$http.post(url)).data;
            console.debug(res);
            window.open(`/api/${url}?token=${res}`);

          }
        });
      }
      return arr
    },
    editTvEpisode() {
      this.$store.dispatch("tvEpisodeEdit/show", {tvEpisodeId: this.tvEpisodeData.id})
    },
    tvEpisodeContextMenu(event) {
      let tvEpisode = this.tvEpisodeData
      console.info(tvEpisode, "menu", this.loading);

      if (this.loading) {
        return;
      }
      let arr = [];

      if (tvEpisode.viewed === 1) {
        arr.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTvEpisode()
            this.loading = false
          }
        });
      } else if (tvEpisode.viewed === -1) {
        arr.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTvEpisode()
            this.loading = false
          }
        });
        arr.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTvEpisode()
            this.loading = false
          }
        });

      } else {
        //未播放
        arr.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTvEpisode()
            this.loading = false
          }
        });
      }

      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          ...arr,
          {
            label: "文件操作",
            divided: false,
            children: this.getFileContextMenu(tvEpisode)
          },
          {
            label: "视频操作",
            divided: false,
            children: [
              ...(isAndroid() ? [
                {
                  label: "通过mxPlayer播放",
                  onClick: () => {

                    // this.$http.post("/movie/operate/convertVideoAddMetadata/" + this.movie.id);
                    this.$playerEvent.$emit("play", {tvEpisodeId: this.tvEpisode.id, playerType: "mxPlayer"})

                  }
                }] : []),
              ...(isPC() ? [{
                label: "通过potPlayer播放",
                onClick: () => {

                  // this.$http.post("/movie/operate/convertVideoAddMetadata/" + this.movie.id);
                  this.$playerEvent.$emit("play", {tvEpisodeId: this.tvEpisode.id, playerType: "potPlayer"})

                }
              }] : []),
              {
                label: "复制播放链接",
                onClick: () => {
                  this.$playerEvent.$emit("play", {tvEpisodeId: this.tvEpisode.id, playerType: "copy"})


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
                  this.editTvEpisode()
                }
              },
              ...(this.tvSeason ? [{
                label: "设置集数",
                divided: false,
                children: this.getEpisodeArr(),
              }] : []),

              {
                label: "修改所属季",
                divided: false,
                onClick: () => {
                  this.$prompt('请输入季', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    inputPattern: /^\d+$/,
                    inputErrorMessage: '请输入数字'
                  }).then(async ({value}) => {
                    console.debug(value)
                    await this.$http.post("/tv/episode/setSeasonNumber", {id: this.tvEpisode.id, number: value});
                    this.$emit("refresh")
                  })
                }

              },
              {
                label: "获取信息",
                divided: false,
                onClick: () => {
                  this.$store.dispatch("movieFileInfo/show", {movieFileId: this.tvEpisodeData.videoFileId})
                }
              }],

          },


        ],

      });
      return false;
    },


  }
}

</script>

<style lang="scss">


.tv-episode-item {
  width: 100%;
  position: relative;
  margin: 0;
  box-sizing: border-box;

  .image-item {
    border-radius: 5px;
    overflow: hidden;
    cursor: pointer;
  }

  &.new {
    .poster {
      //border:1px #ff0000;
      //border-style:dotted;
      //border-style:solid none none none;
      //border-style:none none solid none;

      &::before {
        content: '';
        position: absolute;
        width: 10%;
        height: 7%;
        top: 0;
        right: 0;
        background: #ffa500;
        z-index: 1;
        clip-path: polygon(0 0, 100% 0, 100% 100%); /*三角*/
      }
    }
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
