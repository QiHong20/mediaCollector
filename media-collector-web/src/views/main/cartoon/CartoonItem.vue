<template>
  <div class="cartoon-item"
       @contextmenu.prevent="contextMenu"
       :class="{'new':!cartoonData.lastViewTime&&!cartoonData.viewed}"
       :style="{padding:padding+'px'}"
       v-loading="loading">
    <div style="display: block;background: rgba(0,0,0,0.38);"
         :style="{width:'100%',height:0,paddingBottom:heightRate+'%'}" v-if="!active"></div>
    <cover-image
        :src="`/resource/cartoon/${cartoonData.id}/cover/byte?width=${imgWidth}${cartoonData.coverVersion!==1?'&version='+cartoonData.coverVersion:''}`"
        class="poster"
        v-if="active&&cartoonData.id"
        :delay-init="posterDelayInit"
        :height-rate="heightRate"
        :lazy="posterLazy"
        :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
        :resize-image-width="resizeCoverImageWidth"
        :lazy-distance="lazyDistance">
      <template #mask="{status:{isHover}}">
        <template v-if="active">
          <template v-if="isHover||isSelected">
            <div class="mask" :class="{selectMode:isSelected}" @click="cartoonClickHandle(cartoonData)">
              <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
                 @click.stop="selectItem"></i>
              <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editCartoon"
                 v-if="!isSelectMode"></i>
              <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="contextMenu"
                 v-if="!isSelectMode"></i>
              <i v-show="showPlayBtn" class="el-icon-video-play play"
                 @click.stop="viewCartoon" v-if="!isSelectMode"></i>
            </div>
          </template>
          <div class="entity-progress-box" v-if="cartoonData.viewed===-1&&cartoonData.viewedPercent&&cartoonData.viewedPercent>0&&cartoonData.viewedPercent<1">
            <div class="entity-progress" :style="{width:cartoonData.viewedPercent*100+'%'}"></div>
          </div>
        </template>
      </template>
    </cover-image>
    <template v-if="showTitle && active">
      <template v-if="cartoonData.type!==3">
        <div class="one-line main-desc" v-show="showTitle" :title="cartoonData.title">
          <div class="land"></div>
          <span class="text ">{{ cartoonData.title }}</span>
        </div>
        <div class="one-line second-desc" v-show="showSecondDesc">
          <div class="land"></div>
          <span class="text " v-if="secondDescCustom">{{ secondDescCustom }}</span>
          <span class="text " v-else-if="cartoonData.pageAmount">共{{ cartoonData.pageAmount }}页</span>
          <span class="text " v-else-if="cartoonData.childAmount">共{{ cartoonData.childAmount }}集</span>
        </div>
        <div class="one-line third-desc" v-show="showThirdDesc">
          <div class="land"></div>
          <span v-if="thirdDescProperty.indexOf('Rate')>=0">
            <rate-label :rate="cartoonData.extendProperty" :type="thirdDescProperty" v-if="thirdDescProperty!=='userRate'&&thirdDescProperty!=='userAvgRate'&&cartoonData.extendProperty"></rate-label>
            <user-rate-label :library-id="cartoonData.libraryId" :key="cartoonData.id" :rate="cartoonData.userRate" :entity-id="cartoonData.id" v-if="thirdDescProperty==='userRate'"></user-rate-label>
            <user-rate-label :rate="cartoonData.extendProperty" v-if="thirdDescProperty==='userAvgRate'"></user-rate-label>
          </span>
          <span class="text " v-else-if="thirdDescProperty!=='userRate'">
            {{ cartoonData.extendProperty }}
          </span>
        </div>
      </template>
      <template v-else>
        <el-tooltip popper-class="tooltip-box" effect="dark" :content="cartoonData.title" placement="top">
          <div class="one-line">
            <div class="land"></div>
            <span v-show="!cartoonData.edit" @click="cartoonData.edit=true" class="text">{{
                cartoonData.title
              }}</span>

            <div v-show="cartoonData.edit" style="position: absolute;z-index: 99999">
              <el-input v-model="cartoonData.title">
                <el-button slot="append" icon="el-icon-check" @click="updateCartoonEpisode(cartoonData)"></el-button>
              </el-input>
            </div>
          </div>
        </el-tooltip>
      </template>
    </template>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import '@/styles/CartoonItem.scss'
import {Base64} from 'js-base64';
import {DEFAULT_CARTOON_DETAIL} from "@/utils/FunUtils";
import RateLabel from "@/views/main/component/RateLabel.vue";
import UserRateLabel from "@/views/main/component/UserRateLabel.vue";


export default {
  name: 'cartoon-item',
  components: {UserRateLabel, RateLabel, CoverImage,},
  props: {
    /**
     * 影片信息
     */
    cartoon: Object,
    padding: {
      type: Number,
      default: 0
    },
    imgWidth: {
      type: Number,
      default: 360,
    },
    resizeCoverImageWidth: {
      type: Number,
      default: 360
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
    // secondDescProperty: {
    //   type: String,
    //   default: 'pageAmount'
    // },
    secondDescCustom: String,
    showThirdDesc: {
      type: Boolean,
      default: false
    },
    thirdDescProperty: {
      type: String,
      default: 'title'
    },
    coverImagePaintHandleFun: Function,
    /**
     * 是否延迟加载封面
     */
    posterLazy: {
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
    lazyDistance: {
      type: Number,
      default: 200
    },
    showSelectBtn: {
      type: Boolean,
      default: true
    },
    showEditBtn: {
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
    showPlayBtn: {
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
      cartoonData: Object.assign({}, DEFAULT_CARTOON_DETAIL),
      cartoonList: [],
      libraryId: null,
      matchMovieDialog: false,
      loading: false,
      cartoonDetail: {lastViewPageId: null},
      pageList: []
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
      return this.$store.state.multipleSelectHeader.type === 2 && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.cartoon.id) >= 0;
    },
  },
  watch: {
    cartoon() {
      this.cartoonData = Object.assign(this.cartoonData, DEFAULT_CARTOON_DETAIL, this.cartoon)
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
    this.cartoonData = Object.assign(this.cartoonData, this.cartoon)
  },
  methods: {
    refreshEventFun(item) {
      if (item.subEvent !== 'cartoon') {
        return;
      }
      if (item.payload !== this.cartoon.id) {
        return;
      }
      console.debug("refreshItemInfo On ", item);
      this.refresh();
    },
    viewCartoon(cartoonId, uuid) {
      let showCartoonId = cartoonId && !(cartoonId instanceof PointerEvent) ? cartoonId : this.cartoon.id
      this.$viewerEvent.$emit("play", {
        cartoonId: showCartoonId,
        viewerUuid: uuid,
      })
    },
    async viewedCartoon() {
      // 上报该漫画已看消息
      await this.$http.post(`/user/entity/cartoon/viewed/${this.cartoon.id}`)
      this.refresh()
      this.$emit("refresh")
    },

    async unViewedCartoon() {
      // 上报该漫画未看消息
      await this.$http.post(`/user/entity/cartoon/unViewed/${this.cartoon.id}`)
      this.refresh()
      this.$emit("refresh")
    },
    updateCartoonEpisode(cartoon) {
      this.$http.post('/cartoon/updateEpisodeName', {id: cartoon.id, episodeName: cartoon.episodeName})
      cartoon.edit = false;
    },
    async refresh() {
      console.debug("cartoon refresh");
      this.loading = true;
      let result = await this.$http.post('/cartoon/info/' + this.cartoon.id, {})

      if (result.data) {
        this.cartoonData = Object.assign(this.cartoonData, result.data);
          this.$emit("update:cartoon",result.data)
      }
      this.loading = false;
    },
    editCartoon() {
      this.$store.dispatch("cartoonEdit/show", {cartoonId: this.cartoon.id})
    },

    selectItem() {
      this.$emit("select", this.cartoon, this.isSelected);
      this.$store.dispatch('multipleSelectHeader/select', {entity: this.cartoon, isToggle: true});
    },
    cartoonClickHandle(cartoon) {
      if (!this.isSelectMode) {
        if (this.routeMode === 'push') {
          this.$router.push({
            path: "/main/cartoonDetail",
            query: {
              cartoonId: cartoon.id
            }
          });
        } else {
          this.$router.replace({
            path: "/main/cartoonDetail",
            query: {
              cartoonId: cartoon.id
            }
          });
        }


      } else {
        this.selectItem();
      }

    },
    getViewedMenu(cartoon) {
      let viewedMenu = [];
      if (cartoon.viewed === 1) {
        viewedMenu.push({
          label: "标记为未观看",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedCartoon()
            this.loading = false
          }
        })
      } else if (cartoon.viewed === -1) {
        viewedMenu.push({
          label: "标记为已观看",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedCartoon()
            this.loading = false
          }
        })
        viewedMenu.push({
          label: "标记为未观看",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.unViewedCartoon()
            this.loading = false
          }
        })

      } else {
        //未播放
        viewedMenu.push({
          label: "标记为已观看",
          divided: false,
          onClick: async () => {
            this.loading = true
            await this.viewedCartoon()
            this.loading = false
          }
        })
      }

      return viewedMenu;
    },
    async getCollectionMenu(cartoon) {
      //获取集合
      let menu = [{
        label: "添加到收藏集",
        onClick: async () => {
          //  打开选择收藏集页面
          this.$store.dispatch("entityBindCollection/show", {libraryId: cartoon.libraryId, entityIdList: [cartoon.id]})
        }
      }];

      return menu;
    },
    async contextMenu(event) {
      let cartoon = this.cartoonData
      console.debug(cartoon);
      if (this.loading) {
        return;
      }
      let viewedMenu = this.getViewedMenu(cartoon);
      let collectionMenu = await this.getCollectionMenu(cartoon)
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [

          ...viewedMenu,
          {
            label: "漫画操作",
            divided: false,
            children: [
              {
                label: "整理漫画文件",
                divided: false,
                onClick: async () => {
                  console.debug("整理漫画文件")
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/organize/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "上传百度云",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/uploadBd/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "下载pdf",
                divided: false,
                onClick: async () => {
                  // 触发下载
                  // this.$http.request({
                  //   url:"/cartoon/operate/pdf/"+this.cartoon.id,
                  //   responseType: 'blob'
                  // })
                  let res = await this.$http.post(`/cartoon/operate/pdf/${this.cartoon.id}`)
                  console.debug(res);
                  console.debug(Base64.toUint8Array(res.data));

                  const blob = new Blob([Base64.toUint8Array(res.data)], {type: 'application/pdf;charset=utf-8'});
                  const url = window.URL.createObjectURL(blob);
                  const aLink = document.createElement("a");
                  aLink.style.display = "none";
                  aLink.href = url;
                  aLink.setAttribute("download", decodeURI("test1.pdf"));
                  document.body.appendChild(aLink);
                  aLink.click();
                  document.body.removeChild(aLink); //下载完成移除元素
                  window.URL.revokeObjectURL(url); //释放掉blob对象
                }
              },
              {
                label: "发送pdf",
                divided: false,
                onClick: async () => {
                  this.$prompt('请输入邮件地址', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    // inputPattern: /^\d+$/,
                    // inputErrorMessage: '请输入数字'
                  }).then(async ({value}) => {
                    await this.$http.post(`/cartoon/operate/pdf/${this.cartoon.id}/send/${value}`)
                  })


                }
              },
              {
                label: "重新生成nfo文件",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/generateNfo/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }
                }
              },

            ]
          },
          {
            label: "刷新数据",
            divided: false,
            children: [
              {
                label: "刷新漫画文件信息",
                divided: false,
                onClick: async () => {
                  console.debug("整理漫画文件")
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/refreshInfo/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }
                }
              },
              {
                label: "重新尝试下载",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/downloadFailedPage/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }

                }
              },
              {
                label: "检测并下载缺失页面",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/operate/checkAndDownloadPage/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }

                }
              },
              {
                label: "重新刮削数据",
                divided: false,
                onClick: async () => {
                  this.loading = true
                  try {
                    await this.$http.post("/cartoon/online/reScraper/" + this.cartoon.id);
                  } finally {
                    this.loading = false
                  }

                }
              },
              {
                label: "重新下载",
                divided: false,
                onClick: () => {
                  this.$confirm('是否确认重新下载, 是否继续?', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                  }).then(async () => {
                    this.loading = true
                    try {
                      await this.$http.post("/cartoon/operate/reDownload/" + this.cartoon.id);
                    } finally {
                      this.loading = false
                    }
                  })
                }
              },
            ]
          },
          {
            label: "漫画信息",
            divided: false,
            children: [
              {
                label: "编辑",
                onClick: () => {
                  this.editCartoon();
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
                  this.$store.dispatch("cartoonFileInfo/show", {cartoonId: this.cartoon.id})
                }
              },/**/
            ]
          },

          {
            label: "删除",
            divided: false,
            onClick: () => {
              this.$confirm('是否确认删除漫画, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(() => {
                this.$http.post("/cartoon/delete/" + this.cartoon.id);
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
                  cartoonId: cartoon.id
                }
              })
              this.$store.dispatch('background/changeBackground', `/resource/cartoon/${cartoon.id}/cover/byte?${cartoon.coverVersion !== 1 ? '&version=' + cartoon.coverVersion : ''}`);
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
