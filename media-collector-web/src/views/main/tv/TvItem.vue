<template>
  <div class="tv-item"
       @contextmenu.prevent="contextMenu"
       :style="{padding:padding+'px'}"
       :class="{'new':!tvData.lastViewTime&&!tvData.viewed}"
       v-loading="loading">
    <div style="display: block;background: rgba(0,0,0,0.38);"
         :style="{width:'100%',height:0,paddingBottom:heightRate+'%'}" v-if="!active"></div>
    <cover-image v-if="active&&tvData.id"
                 :src="`/api/resource/tv/${tvData.id}/${useBackground?'background':'poster'}/byte?width=${imgWidth}${tvData.posterVersion!==1?'&version='+tvData.posterVersion:''}`"
                 class="poster"
                 :lazy="posterLazy"
                 :delay-init="posterDelayInit"
                 :height-rate="heightRate"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
                 :float-image-src="tvData.previewGifUrl">

      <template #mask="{status:{isLoading,isLoaded,rendered}}">
        <template v-if="isLoading||isLoaded||rendered">
          <div class="mask" :class="{selectMode:isSelected}" @click="tvClickHandle(tvData)">
            <!--左上角多选按钮-->
            <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
               @click.stop="selectItem"></i>
            <!--编辑按钮-->
            <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editTv"
               v-if="!isSelectMode"></i>
            <!--右下角设置按钮-->
            <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="contextMenu"
               v-if="!isSelectMode"></i>
            <!--中间区域播放按钮-->
            <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>
          </div>
        </template>
      </template>
    </cover-image>
    <div class="one-line main-desc" v-show="showTitle" :title="tvData.title">
      <div class="land"></div>
      <span class="text ">{{ tvData.title }}</span>
    </div>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
      <span class="text " v-else>共{{ tvData[secondDescProperty] }}季</span>
    </div>
    <div class="one-line third-desc" v-show="showThirdDesc">
      <div class="land"></div>
      <span v-if="thirdDescProperty.indexOf('Rate')>=0">
        <rate-label :rate="tvData.extendProperty" :type="thirdDescProperty" v-if="thirdDescProperty!=='userRate'&&thirdDescProperty!=='userAvgRate'&&tvData.extendProperty"></rate-label>
        <user-rate-label :library-id="tvData.libraryId" :rate="tvData.userRate" :entity-id="tvData.id" v-if="thirdDescProperty==='userRate'"></user-rate-label>

        <user-rate-label :rate="tvData.extendProperty" v-if="thirdDescProperty==='userAvgRate'"></user-rate-label>


      </span>
      <span class="text " v-else-if="thirdDescProperty!=='userRate'">
      {{ tvData.extendProperty }}
      </span>
    </div>

  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import RateLabel from "../component/RateLabel"
import '@/styles/TvItem.scss'

import {DEFAULT_TV_DETAIL} from "@/utils/FunUtils";
import UserRateLabel from "@/views/main/component/UserRateLabel.vue";

export default {
  name: 'TvItem',
  components: {UserRateLabel, CoverImage, RateLabel},
  props: {
    /**
     * 影片信息
     */
    tv: Object,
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
    padding: {
      type: Number,
      default: 0
    },
    posterDelayInit: {
      type: Number,
      default: 0
    },
    /**
     *  是否显示第二行的描述
     */
    showSecondDesc: {
      type: Boolean,
      default: false
    },
    secondDescCustom: String,
    secondDescProperty: {
      type: String,
      default: 'seasonAmount'
    },
    showThirdDesc: {
      type: Boolean,
      default: false
    },
    thirdDescProperty: {
      type: String,
      default: 'title'
    },
    coverImagePaintHandleFun: Function,
    useBackground: {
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
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 150,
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
      tvData: Object.assign({}, DEFAULT_TV_DETAIL),
      tvList: [],
      libraryId: null,
      matchTvDialog: false,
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
      return this.$store.state.multipleSelectHeader.type === 3 && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.tv.id) >= 0;
    },
  },
  watch: {
    tv() {
      this.tvData = Object.assign(this.tvData, DEFAULT_TV_DETAIL, this.tv)
    },
    isSelected(v) {
      if (v) {
        this.$emit("selected");
      } else {
        this.$emit("unselected");
      }
    },
  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo");
  },
  mounted() {
    this.$pageEvent.$on("refreshInfo", (item) => {
      if (item.subEvent !== 'tv') {
        return;
      }
      if (item.data !== this.tv.id) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.refresh();
    })
    this.tvData = Object.assign(this.tvData, this.tv)
  },
  methods: {
    async play() {
      // await this.refresh()
      this.$playerEvent.$emit("play", {tvId: this.tvData.id})
    },
    editTv() {
      this.$store.dispatch("tvEdit/show", {tvId: this.tv.id})
    },
    async refresh() {
      this.loading = true;
      let result = await this.$http.post('/tv/info/' + this.tv.id, {})

      if (result.data) {
        this.tvData = Object.assign(this.tvData, result.data);
        this.$emit("update:tv",result.data)
      }
      setTimeout(() => {
        this.loading = false;
      }, 1000)
    },
    selectItem() {
      this.$emit("select", this.tv, this.isSelected);
      this.$store.dispatch('multipleSelectHeader/select', {entity: this.tv, isToggle: true});
    },
    tvClickHandle(tv) {
      if (this.preventClickEvent) {
        return;
      }
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/tvDetail",
            query: {
              tvId: tv.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/tvDetail",
            query: {
              tvId: tv.id
            }
          });
        }
      } else {
        this.selectItem();
      }

    },
    async viewedTv() {
      // 上报该影片已看消息
      await this.$http.post(`/user/entity/tv/viewed/${this.tv.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedTv() {
      // 上报该影片未看消息
      await this.$http.post(`/user/entity/tv/unViewed/${this.tv.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    getViewedMenu(tv) {
      let viewedMenu = [];
      if (tv.viewed === 1) {
        viewedMenu.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTv()
            this.loading = false
          }
        })
      } else if (tv.viewed === -1) {
        viewedMenu.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTv()
            this.loading = false
          }
        })
        viewedMenu.push({
          label: "标记为未播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedTv()
            this.loading = false
          }
        })

      } else {
        //未播放
        viewedMenu.push({
          label: "标记为已播放",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedTv()
            this.loading = false
          }
        })
      }

      return viewedMenu;
    },
    async getCollectionMenu(tv) {
      //获取集合
      let menu = [{
        label: "添加到收藏集",
        onClick: async () => {
          //  打开选择收藏集页面
          this.$store.dispatch("entityBindCollection/show", {libraryId: tv.libraryId, entityIdList: [tv.id]})
        }
      }];

      return menu;
    },
    async contextMenu(event) {
      let tv = this.tvData
      console.debug(tv);
      if (this.loading) {
        return;
      }
      let viewedMenu = this.getViewedMenu(tv);
      let collectionMenu = await this.getCollectionMenu(tv)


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
              this.matchTvDialog = true
              this.$store.dispatch("tvMatch/show", {tvId: this.tv.id, title: this.tvData.title})

            }
          },
          ...viewedMenu,
          {
            label: "刷新数据",
            divided: false,
            children: [
              {
                label: "刷新元数据",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/tv/operate/updateVAS/" + this.tv.id);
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
                    await this.$http.post("/tv/match/refreshBindData/" + this.tv.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "更新评分",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/tv/operate/refreshRate/" + this.tv.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "扫描文件夹",
                onClick: () => {
                  this.$http.post("/tv/operate/scan/" + this.tv.id);
                }
              },
            ]
          },


          {
            label: "视频操作",
            divided: false,
            children: [

              {
                label: "重新生成nfo",
                onClick: () => {
                  this.$http.post("/tv/operate/reGenerateNfo/" + this.tv.id);
                }
              },
              {
                label: "上传百度云",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/tv/operate/uploadBd/" + this.tv.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "整理文件",
                onClick: () => {
                  this.$http.post("/tv/operate/organize/" + this.tv.id);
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
                  this.editTv()
                }
              },
              {
                label: "添加到",
                children: [
                  ...collectionMenu]
              },
              {
                label: "文件信息",
                divided: false,
                onClick: () => {
                  this.$store.dispatch("movieFileInfo/show", {tvId: this.tv.id})
                }
              },
            ]
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {

              this.$confirm('是否确认删除tv, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/tv/delete/" + this.tv.id);
              }).catch(() => {

              });
            }
          },
          {
            label: "播放历史",
            divided: false,
            onClick: () => {
              this.$router.push({
                path: "/main/viewLog",
                query: {
                  tvId: tv.id
                }
              })
              this.$store.dispatch('background/changeBackground', `/api/resource/tv/${tv.id}/background/byte?${tv.backgroundVersion !== 1 ? '&version=' + tv.backgroundVersion : ''}`);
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


</style>
