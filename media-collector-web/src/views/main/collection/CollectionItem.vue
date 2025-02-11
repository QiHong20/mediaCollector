<template>
  <div class="collection-item" @contextmenu.prevent="collectionContextMenu(collectionData)">

    <cover-image
        v-if="active&&collectionData.id"
        :delay-init="posterDelayInit"
        :src="`/api/resource/collection/${collectionData.id}/poster/byte?width=${imgWidth}${collectionData.posterVersion!==1?'&version='+collectionData.posterVersion:''}`"
        class="poster"
        :height-rate="heightRate"
        :lazy="posterLazy"
        :use-real-scale="useRealScale"
        :paint-fun-handle="coverImagePaintHandleFun?coverImagePaintHandleFun:undefined">
      <template #mask="{status:{isHover}}">
        <div class="movie-amount">{{ collectionData.movieAmount }}</div>
        <template v-if="active">
          <template v-if="isHover">
            <div class="mask" @click="collectionDetail(collectionData)">
              <!--左上角多选按钮-->
              <!--              <i v-show="showSelectBtn" class="el-icon-circle-check select" :class="{selected:isSelected}"-->
              <!--                 @click.stop="selectItem"></i>-->
              <!--编辑按钮-->
              <i v-show="showEditBtn" class="el-icon-edit edit" @click.stop="editCollection"
              ></i>
              <!--右下角设置按钮-->
              <i v-show="showEditBtn" class="el-icon-setting setting"
                 @click.stop="collectionContextMenu(collectionData)"
              ></i>
              <!--中间区域播放按钮-->
              <!--              <i v-show="showPlayBtn" class="el-icon-video-play play" @click.stop="play" v-if="!isSelectMode"></i>-->
            </div>
          </template>
        </template>
      </template>

    </cover-image>
    <el-tooltip popper-class="tooltip-box" effect="dark" :content="collectionData.name" placement="top" :hide-after="0">
      <div class="one-line main-desc" v-show="showTitle">
        <div class="land"></div>
        <span class="text">{{ collectionData.name }}</span>
      </div>

    </el-tooltip>
    <div class="one-line second-desc" v-show="showSecondDesc">
      <div class="land"></div>
      <span v-if="secondDescProperty.indexOf('userRate')>=0">
        <user-rate-label :type="8" :library-id="collectionData.libraryId" :rate="collectionData.userRate" :entity-id="collectionData.id" v-if="secondDescProperty==='userRate'"></user-rate-label>
      </span>
      <span class="text " v-else-if="secondDescProperty!=='title'">
      {{ collectionData.extendProperty }}
      </span>
    </div>
  </div>
</template>

<script>
import CoverImage from "../component/CoverImage"
import '@/styles/CollectionItem.scss'
import UserRateLabel from "@/views/main/component/UserRateLabel.vue";
import RateLabel from "@/views/main/component/RateLabel.vue";

export default {
  name: 'collection-item',
  components: {RateLabel, UserRateLabel, CoverImage},
  props: {
    collection: Object,
    coverImagePaintHandleFun: Function,
    showTitle: {
      type: Boolean,
      default: true
    },
    useRealScale: {
      type: Boolean,
      default: false,
    },
    imgWidth: {
      type: Number,
      default: 360
    },
    /**
     * 是否延迟加载封面
     */
    posterLazy: {
      type: Boolean,
      default: true
    },
    posterDelayInit: {
      type: Number,
      default: 0
    },
    showSecondDesc: {
      type: Boolean,
      default: false
    },
    secondDescProperty: {
      type: String,
      default: 'name'
    },
    /**
     * 是否活跃（是否需要渲染）
     */
    active: {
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
    /**
     * 高宽比 * 100
     */
    heightRate: {
      type: Number,
      default: 150,
    },
  },
  data() {
    return {
      movieList: [],
      libraryId: null,
      matchMovieDialog: false,
      movieFileInfoDialog: false,
      collectionData: {
        id: null,
        posterVersion: null,
        movieAmount: null,
        name: null,
        extendProperty: null,
      }

    }
  },

  mounted() {
    this.$pageEvent.$on("refreshInfo", this.refreshEventFun)
    this.collectionData = Object.assign(this.collectionData, this.collection)
  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshInfo", this.refreshEventFun);
  },
  computed: {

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
      return this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.movie.id) >= 0;
    },
  },
  methods: {
    editCollection() {
      this.$store.dispatch("collectionEdit/show", {collectionId: this.collectionData.id})
    },
    refreshEventFun(item) {
      if (item.subEvent !== 'collection') {
        return;
      }
      if (item.payload !== this.collection.id) {
        return;
      }
      console.debug("refreshInfo On ", item);
      this.refresh();
    },
    /**
     * 刷新数据
     */
    async refresh() {
      this.loading = true;
      let result = await this.$http.get('/collection/info/' + this.collection.id, {})
      if (result.data) {
        this.collectionData = Object.assign(this.collectionData, result.data);
        this.$emit("update:collection",result.data)
      }
      this.loading = false;
    },
    collectionDetail() {
      if (this.isSelectMode) {
        return;
      }
      this.$router.push({
        path: "/main/collectionDetail",
        query: {
          collectionId: this.collectionData.id
        }
      });
    },
    collectionContextMenu() {

      this.$contextmenu({
        items: [
          {
            label: "编辑",
            divided: false,
            onClick: () => {
              this.editCollection()
            }
          },
          {
            label: "刷新略缩图",
            divided: false,
            onClick: () => {
              this.$http.post("/collection/refreshThumb/" + this.collection.id);
            }
          },
          {
            label: "智能收录刷新",
            divided: false,
            onClick: () => {
              this.$http.post(`/collection/${this.collection.id}/rule/entity/refresh`).then(res => {
                this.refreshLoading = false
                console.info(res);
              })
            }
          },
          {
            label: "删除",
            divided: false,
            onClick: () => {
              this.$confirm('是否确认删除合集, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
              }).then(async () => {
                await this.$http.post("/collection/delete/" + this.collection.id);
                this.$emit("del");
              }).catch(() => {

              });
            }
          },
          // {
          //   label: "获取信息",
          //   divided: false,
          //   onClick: () => {
          //     this.movieFileInfoDialog = true
          //   }
          // },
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


.mask {
  background: rgba(0, 0, 0, 0.5);
  opacity: 0;
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  bottom: 0;
  color: #b8fab0;
  cursor: pointer;
  border: 1px #ffffff solid;

  &:hover {
    opacity: 1;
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
</style>
