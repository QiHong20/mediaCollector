<template>
  <div class="multiple-operate" v-show="selectedIdList.length>0">
    <div class="left-box">已选择{{ selectedIdList.length }}个项目</div>

    <div class="center-box">
      <i class="el-icon-edit edit operate-item" @click.stop="multipleEdit" v-if="type!==22"></i>
      <i class=" iconfont operate-item icon-icon_piliangzhongmingming" @click.stop="batchRenameDialog=true"></i>
      <i class="  operate-item el-icon-plus" @click.stop="addSetting"></i>
      <i class="el-icon-setting operate-item setting " @click.stop="multipleSetting"></i>
    </div>
    <div class="right-box">
      <span class="right-btn" @click="selectAll" type="text" v-if="entityList&&entityList.length>0">全选</span>
      <span class="right-btn" @click="cancelSelected" type="text">取消选择</span>
    </div>
    <movie-merge-dialog :visible.sync="movieMergeDialog" :movie-list="selectedEntityList"
                        @done="cancelSelected"></movie-merge-dialog>
    <tv-merge-dialog :visible.sync="tvMergeDialog" :tv-list="selectedEntityList"
                     @done="cancelSelected"></tv-merge-dialog>


    <batch-rename :entity-list="selectedEntityList" :library-id="libraryId" :type="type" v-if="libraryId"
                  :visible.sync="batchRenameDialog" @done="renameDone"/>

  </div>
</template>

<script>
import MovieMergeDialog from "@/views/main/movie/MovieMergeDialog.vue";
import TvMergeDialog from "@/views/main/tv/TvMergeDialog.vue";
import BatchRename from "@/views/main/component/BatchRename.vue";

export default {
  name: 'multiple-select-header',
  components: {BatchRename, TvMergeDialog, MovieMergeDialog},
  props: {
    libraryId: Number,
    entityList: Array,
  },
  data() {
    return {
      movieMergeDialog: false,
      tvMergeDialog: false,
      batchRenameDialog: false,
    };
  },

  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    selectedIdList() {
      return this.$store.state.multipleSelectHeader.selectedIdList;
    },
    selectedEntityList() {
      return this.$store.state.multipleSelectHeader.selectedEntityList;
    },
    type() {
      return this.$store.state.multipleSelectHeader.type;
    },
  },
  watch: {},
  beforeDestroy() {
    console.debug("beforeDestroy", this.source)
  },
  mounted() {
  },
  methods: {
    cancelSelected() {
      this.$store.dispatch("multipleSelectHeader/unselectAll");
    },
    /**
     * 选中全部
     */
    selectAll() {
      for (let entity of this.entityList) {
        this.$store.dispatch("multipleSelectHeader/select", {entity, isToggle: false});
      }
    },
    /**
     * 批量修改
     */
    multipleEdit() {
      console.log(this.type);
      if (this.type === 1) {
        this.$store.dispatch("movieEdit/show", {movieIdList: this.selectedIdList})
      } else if (this.type === 2) {
        this.$store.dispatch("cartoonEdit/show", {cartoonIdList: this.selectedIdList})
      } else if (this.type === 3) {
        this.$store.dispatch("tvEdit/show", {tvIdList: this.selectedIdList})
      }

    },
    movieSetting(event) {
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "合并",
            divided: false,
            onClick: () => {
              this.movieMergeDialog = true;
            }
          },
          {
            label: "刷新",
            divided: false,
            children: [
              {
                label: "更新影片内容",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/match/refreshBindData/" + movieId);
                  }
                }
              },
              {
                label: "刷新影片评分",
                divided: false,
                onClick: async () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/refreshRate/" + movieId);
                  }
                }
              },
              {
                label: "自动匹配Dmm",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/autoMatchByDmm/" + movieId);
                  }

                }
              },
              {
                label: "检测并取回本地",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/checkAndRecoveryData/" + movieId);
                  }

                }
              },

            ]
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
                for (let movieId of this.selectedIdList) {
                  this.$http.post("/movie/delete/" + movieId);
                }

              }).catch(() => {

              });

            }
          },
          {
            label: "视频转换",
            divided: false,
            children: [
              {
                label: "同步影片信息至metadata区",
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/convertVideoAddMetadata/" + movieId);
                  }
                }
              },


              {
                label: "上传百度云",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/uploadBd/" + movieId);
                  }
                }
              },
              {
                label: "上传百度云预览图",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/generateVideoPreview/" + movieId);
                  }
                }
              },
              {
                label: "整理文件",
                divided: false,
                onClick: () => {
                  for (let movieId of this.selectedIdList) {
                    this.$http.post("/movie/operate/organize/" + movieId);
                  }
                }
              },
            ]
          },
        ]
      });
    },
    tvSetting(event) {
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "合并",
            divided: false,
            onClick: () => {
              this.mergeDialog = true;
            }
          },
          {
            label: "视频转换",
            divided: false,
            children: [
              {
                label: "同步影片信息至metadata区",
                onClick: () => {
                  for (let tvId of this.selectedIdList) {
                    this.$http.post("/tv/operate/convertVideoAddMetadata/" + tvId);
                  }
                }
              },

              {
                label: "上传百度云",
                divided: false,
                onClick: () => {
                  for (let tvId of this.selectedIdList) {
                    this.$http.post("/tv/operate/uploadBd/" + tvId);
                  }
                }
              },
              {
                label: "整理文件",
                divided: false,
                onClick: () => {
                  for (let tvId of this.selectedIdList) {
                    this.$http.post("/tv/operate/organize/" + tvId);
                  }
                }
              },
            ]
          },
        ]
      });
    },
    cartoonSetting(event) {
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [
          {
            label: "漫画操作",
            divided: false,
            children: [
              {
                label: "整理",
                onClick: () => {
                  for (let id of this.selectedIdList) {
                    this.$http.post("/cartoon/operate/organize/" + id);

                  }
                  // for (let movieId of selectedIdList) {
                  //   this.$http.post("/movie/operate/convertVideoAddMetadata/" + movieId);
                  // }
                }
              }, {
                label: "上传百度云",
                onClick: () => {
                  for (let id of this.selectedIdList) {
                    this.$http.post("/cartoon/operate/uploadBd/" + id);
                  }
                }
              },
              {
                label: "合并",
                onClick: () => {
                  this.$http.post("/cartoon/operate/merge", {cartoonList: this.selectedIdList});
                }
              },
              {
                label: "尝试自动匹配nhentai",
                onClick: () => {
                  this.$http.post("/cartoon/operate/autoMatch", {cartoonIdList: this.selectedIdList});
                }
              },
              {
                label: "重新生成nfo文件",
                divided: false,
                onClick: async () => {
                  this.selectedIdList.forEach(v => this.$http.post("/cartoon/operate/generateNfo/" + v))
                }
              }, {
                label: "刷新漫画文件信息",
                divided: false,
                onClick: async () => {
                  this.selectedIdList.forEach(v => this.$http.post("/cartoon/operate/refreshInfo/" + v))
                }
              },
              {
                label: "重新尝试下载",
                onClick: () => {
                  this.selectedIdList.forEach(v => this.$http.post("/cartoon/operate/downloadFailedPage/" + v))

                }
              },
            ]
          },
        ]
      });
    },
    renameDone() {
      this.$emit("renameDone");
    },
    addSetting(event) {
      this.$contextmenu({
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20, // 主菜单最小宽度
        items: [{
          label: "添加到收藏集",
          onClick: async () => {
            //  打开选择收藏集页面
            this.$store.dispatch("entityBindCollection/show", {
              libraryId: this.libraryId,
              entityIdList: this.selectedIdList
            })
          }
        }]
      });
    },
    multipleSetting(event) {
      if (this.type === 1) {
        this.movieSetting(event);
      } else if (this.type === 2) {
        this.cartoonSetting(event);
      } else if (this.type === 3) {
        this.tvSetting(event);
      }
    },
  }
}

</script>

<style lang="scss">


</style>
