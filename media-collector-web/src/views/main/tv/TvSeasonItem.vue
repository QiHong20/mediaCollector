<template>
  <div class="tv-season-item"
       @contextmenu.prevent="contextMenu"
       :style="{padding:padding+'px'}"
       :class="{'new':!tvSeasonData.lastViewTime&&!tvSeasonData.viewed}"
       v-loading="loading">
    <cover-image :key="tvSeasonData.id"
                 v-if="active"
                 :src="`/api/resource/tvSeason/${tvSeasonData.id}/${useBackground?'background':'poster'}/byte?width=${imgWidth}`"
                 class="poster"
                 :heightRate="heightRate"
                 :lazy="posterLazy"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
                 :float-image-src="tvSeasonData.previewGifUrl">
      <template #mask="{status:{isLoading,isLoaded,rendered}}">
        <template v-if="isLoading||isLoaded||rendered">
          <div class="mask" :class="{selectMode:isSelected}" @click="tvClickHandle(tvSeasonData)">
            <!--左上角多选按钮-->
            <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
               @click.stop="selectItem"></i>
            <!--编辑按钮-->
            <!--            <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="tvEditDialog = true" v-if="!isSelectMode"></i>-->
            <!--右下角设置按钮-->
            <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="contextMenu"
               v-if="!isSelectMode"></i>
            <!--中间区域播放按钮-->
            <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>

          </div>
        </template>
      </template>
    </cover-image>
    <div class="one-line" v-show="showTitle" :title="tvSeasonData.title">
      <div class="land"></div>
      <span class="text ">{{ tvSeasonData.title }}</span>
    </div>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
      <span class="text " v-else-if="secondDescProperty==='number'">第{{ tvSeasonData[secondDescProperty] }}季</span>
      <span class="text " v-else>{{ tvSeasonData[secondDescProperty] }}</span>
    </div>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import TvMatch from "./TvMatch"
import {DEFAULT_TV_SEASON_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'TvSeasonItem',
  components: {CoverImage, TvMatch},
  props: {
    /**
     * 影片信息
     */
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
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 150,
    },
    useBackground: {
      type: Boolean,
      default: false
    },
    /**
     * 是否选中
     */
    selected: {
      type: Boolean,
      default: false
    },
    coverImagePaintHandleFun: Function,
    selectMode: {
      type: Boolean,
      default: false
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
    showSelectBtn: {
      type: Boolean,
      default: true
    },
    preventClickEvent: {
      type: Boolean,
      default: false
    },
    imgWidth: {
      type: Number,
      default: 360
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
      tvSeasonData: Object.assign({}, DEFAULT_TV_SEASON_DETAIL),
      tvList: [],
      libraryId: null,
      matchTvDialog: false,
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
    tvSeason() {
      this.tvSeasonData = Object.assign(this.tvSeasonData, DEFAULT_TV_SEASON_DETAIL, this.tvSeason)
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
    console.debug(" this.tvSeason", this.tvSeason);
    this.tvSeasonData = Object.assign(this.tvSeasonData, this.tvSeason)
  },
  methods: {
    async play() {
      this.$playerEvent.$emit("play", {tvSeasonId: this.tvSeasonData.id})
    },

    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/tv/season/info/' + this.tvSeason.id, {})

      if (result.data) {
        this.tvSeasonData = Object.assign(this.tvSeasonData, result.data);
      } else {
        this.$emit("onDelete")
      }
      this.loading = false;
    },
    selectItem() {
      // console.debug(this.isSelectMode, this.selectMode);

      this.isSelected = !this.isSelected
      this.$emit("select", this.tvSeason, this.isSelected);
    },
    tvClickHandle(tvSeason) {
      console.debug("tvClickHandle", tvSeason);
      if (this.preventClickEvent) {
        return;
      }
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/tvSeasonDetail",
            query: {
              tvSeasonId: tvSeason.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/tvSeasonDetail",
            query: {
              tvSeasonId: tvSeason.id
            }
          });
        }
      } else {
        this.selectItem();
      }

    },
    async viewedTvSeason() {
      // 上报该影片已看消息
      await this.$http.post(`/user/entity/tvSeason/viewed/${this.tvSeason.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedTvSeason() {
      // 上报该影片未看消息
      await this.$http.post(`/user/entity/tvSeason/unViewed/${this.tvSeason.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    contextMenu(event) {
      let tvSeason = this.tvSeasonData
      console.debug(tvSeason);

      let arr = [];
      if (tvSeason.viewed === 1) {
        arr.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTvSeason()
            this.loading = false
          }
        })
      } else if (tvSeason.viewed === -1) {
        arr.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTvSeason()
            this.loading = false
          }
        })
        arr.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTvSeason()
            this.loading = false
          }
        })

      } else {
        //未播放
        arr.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTvSeason()
            this.loading = false
          }
        })
      }


      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          ...arr,
          {
            label: "视频操作",
            divided: false,
            children: [

              {
                label: "上传百度云",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/tv/operate/uploadBd/" + this.tvSeason.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              // {
              //   label: "整理文件",
              //   onClick: () => {
              //     this.$http.post("/tv/operate/organize/" + this.tvSeason.id);
              //   }
              // },
            ]
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {
              this.$confirm('是否确认删除季, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/tv/season/delete/" + this.tvSeason.id);
              }).catch(() => {

              });
            }
          },
          // {
          //   label: "分离",
          //   divided: false,
          //   onClick: () => {
          //     this.$http.post("/tv/operate/detach/" + this.tvSeason.id);
          //   }
          // },
          // {
          //   label: "自动匹配getchu",
          //   divided: false,
          //   onClick: () => {
          //     this.$http.post("/tv/operate/autoMatchByGetchu/" + this.tvSeason.id);
          //   }
          // },
          // {
          //   label: "删除",
          //   divided: false,
          //   onClick: () => {
          //
          //     this.$confirm('是否确认删除, 是否继续?', '提示', {
          //       confirmButtonText: '确定',
          //       cancelButtonText: '取消',
          //       type: 'warning'
          //     }).then(() => {
          //       this.$http.post("/tv/delete/" + this.tvSeason.id);
          //     }).catch(() => {
          //
          //     });
          //   }
          // },
          {
            label: "获取信息",
            divided: false,
            onClick: () => {
              this.$store.dispatch("movieFileInfo/show", {tvSeasonId: this.tvSeason.id})
            }
          },
        ],

      });
      return false;
    },


  }
}

</script>

<style lang="scss">


.tv-season-item {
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
