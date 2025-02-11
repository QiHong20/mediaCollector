<template>
  <div class="directory-item" @contextmenu.prevent="directoryContextMenu(directoryData)" v-loading="loading">
    <cover-image :key="directoryData.filePath"
                 @click.native="clickHandle"
                 :src="getDirectoryThumbSrc"
                 class="poster"
                 :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined"
    >
      <template slot="mask">
        <div class="mask" :class="{selectMode:isSelected}">

          <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"
             @click.stop="selectItem"></i>
          <i v-show="showEditBtn" class="el-icon-setting setting" @click.stop="directoryContextMenu(directoryData)"
             v-if="!isSelectMode"></i>
          <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>

        </div>

      </template>
    </cover-image>
    <el-tooltip popper-class="tooltip-box" effect="dark" :content="directoryData.title" placement="top">
      <div class="one-line" v-show="showTitle">
        <div class="land"></div>
        <span>{{ directoryData.title }}</span>
      </div>
    </el-tooltip>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import TvEdit from "./TvEdit"

export default {
  name: 'directory-item',
  components: {CoverImage, TvEdit},
  props: {
    /**
     * 影片信息
     */
    directory: Object,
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
      directoryData: {posterUrl: null, previewUrl: null, title: null, id: null, lastViewPoint: null},
      directoryList: [],
      matchDirectoryDialog: false,
      directoryFileInfoDialog: false,
      isSelected: false,
      isSelectMode: false,
      loading: false,

    }
  },
  computed: {},
  watch: {
    directory() {
      this.directoryData = Object.assign(this.directoryData, this.directory)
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
    this.directoryData = Object.assign(this.directoryData, this.directory)
  },
  methods: {
    getDirectoryThumbSrc() {
      if (this.directoryData.uuid) {
        return Promise.resolve("/api/resource/byte/" + this.directoryData.uuid);
      }

      return new Promise((resolve, reject) => {

        this.$http.post('/library/generateDirectoryThumb', {
          libraryId: this.libraryId,
          filePath: this.directoryData.filePath
        }).then(res => {
          resolve("/api/resource/byte/" + res.data);
        }).catch(error => {
          reject(error);
        })

      });
    },
    clickHandle() {
      this.$emit("click");
    },
    selectItem() {
      // console.debug(this.isSelectMode, this.selectMode);

      this.isSelected = !this.isSelected
      this.$emit("select", this.directory, this.isSelected);
    },
    directoryClickHandle(directory) {
      if (!this.isSelectMode) {
        this.$router.push({
          path: "/main/directoryDetail",
          query: {
            directoryId: directory.id
          }
        });
      } else {
        this.selectItem();
      }

    },
    directoryContextMenu(directory) {
      console.debug(directory);
      this.$contextmenu({
        items: [
          {
            label: "修改影片信息",
            divided: false,
            onClick: () => {
              this.$http.post("/tv/list", {
                childOfPath: this.filePath,
                libraryId: this.libraryId,
                pageSize: 999999,

              }).then(res => {
                console.debug(res);
                this.$store.dispatch("tvEdit/show", {tvIdList: res.data.data.map(v => v.id)})
              }).finally(() => {
                // this.saveLoading = false
              })


            }
          },

          {
            label: "获取信息",
            divided: false,
            onClick: () => {
              this.directoryFileInfoDialog = true
            }
          },
        ],
        event, // 鼠标事件信息
        customClass: "context-menu-container", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },


  }
}

</script>

<style lang="scss">


.directory-item {
  width: 100%;
  position: relative;
  margin: 0;
  box-sizing: border-box;

  .image-item {
    border-radius: 5px;
    overflow: hidden;
    cursor: pointer;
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
