<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:8" :sm="7" :md="8" :lg="8" :xl="8">
      <div style="width: 100%" v-if="collectionDetail.id">

        <collection-item v-loading="!inited"
                         :key="collectionDetail.id"
                         :collection="collectionDetail"
                         :show-title="false"
                         :show-edit-btn="false"
                         :use-real-scale="true"
                         :height-rate="heightRate"
                         ref="collection"
                         :img-width="isSmallScreen?480:360"
                         :show-select-btn="false"></collection-item>
      </div>
    </el-col>
    <div class="info-box">
      <div style="display: flex;flex-wrap:wrap;justify-content: space-between;max-width: 900px">
        <div>
          <div class="info-column title" style="">
            {{ collectionDetail.name }}
          </div>
          <div class="info-column" v-if="collectionDetail.premiered">
            {{ collectionDetail.year ? collectionDetail.year : collectionDetail.premiered }}
            {{ minutesToTime(collectionDetail.runtime) }}
          </div>
        </div>
      </div>


      <div class="info-column" style="margin-top: 20px">
        <!--        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">
                  <el-button :size="tagSize" @click.stop="play">播放</el-button>
                </el-tooltip>-->
        <!--        <template v-if="collectionDetail.viewed===1">
                  <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为未观看" placement="bottom">
                    <el-button :size="tagSize" icon="el-icon-success" @click.stop="unViewedMovie"></el-button>
                  </el-tooltip>
                </template>-->
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">
          <el-button :size="tagSize" @click.stop="play">播放</el-button>
        </el-tooltip>
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>
        </el-tooltip>
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>
        </el-tooltip>

        <div @click.stop="" class="user-rate-box" style="margin-left: 20px">
          <el-rate v-model="collectionDetail.userRate" @change="userRateHandle" :allow-half="true"></el-rate>
        </div>
      </div>


      <div class="info-column desc" :style="{'max-height':showDesc?'none':'200px'}" style="max-width: 900px;margin-top: 20px;max-height: 200px;overflow-y: hidden;cursor: pointer" @click="descToggle" v-if="collectionDetail.plot||collectionDetail.outline">
        <span v-if="collectionDetail.plot" v-html="collectionDetail.plot.trim()">&nbsp;</span>
        <span v-else-if="collectionDetail.outline" v-html="collectionDetail.outline.trim()"></span>
      </div>
      <div class="info-column" style="max-width: 900px;margin-top: 20px">
        <el-col :span="12" v-if="collectionDetail.createTime">
          创建时间:
          <el-tag type="info" :size="tagSize">{{ collectionDetail.createTime }}</el-tag>
        </el-col>
        <el-col :span="12" v-if="collectionDetail.lastViewTime">
          上一次观看:
          <el-tag type="info" :size="tagSize">{{ collectionDetail.lastViewTime }}</el-tag>
        </el-col>
        <el-col :span="12" v-if="collectionDetail.genres&&collectionDetail.genres.length>0">类别:
          <template v-for="item in collectionDetail.genres">
            <el-tag type="warning" :key="item.genre" :size="tagSize">{{ item.genre }}</el-tag>
          </template>
        </el-col>
        <el-col :span="24" v-if="collectionDetail.tags&&collectionDetail.tags.length>0">标签:
          <template v-for="item in collectionDetail.tags">
            <el-tag :key="item.tag" :size="tagSize">{{ item.tag }}</el-tag>
          </template>
        </el-col>

        <el-col :span="24" v-if="collectionDetail.studio&&collectionDetail.studio.length>0">发行商:
          <template v-for="item in collectionDetail.studio">
            <el-tag :key="item.studio" type="warning" :size="tagSize">{{ item.studio }}</el-tag>
          </template>
        </el-col>
        <el-col :span="24" v-if="collectionDetail.parentFilePath">文件目录:
          <span class="file-path">  {{ collectionDetail.parentFilePath }}</span>
        </el-col>
      </div>


    </div>
  </div>
</template>

<script>

import {DEFAULT_MOVIE_DETAIL, minutesToTime} from "@/utils/FunUtils";
import CollectionItem from "@/views/main/collection/CollectionItem.vue";

export default {
  name: 'CollectionInfo',
  components: {CollectionItem,},
  props: {
    data: Object,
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
    //是否禁用图片点击事件
    preventClickEvent: {
      type: Boolean,
      default: false
    },
  },
  data() {
    return {
      collectionDetail: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      inited: false,
      showDesc: false,
    };
  },

  watch: {},
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    tagSize() {
      return this.$store.state.screen.isTouchMode ? "mini" : "small"
    },
  },
  created() {
  },
  mounted() {
    this.collectionDetail = Object.assign({}, DEFAULT_MOVIE_DETAIL, this.data)
    console.log("this.collectionDetail is ", this.data)
    this.inited = true
  },
  methods: {
    play() {
      this.$emit("play")
    },
    descToggle() {
      this.showDesc = !this.showDesc;
    },
    minutesToTime,
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.collectionDetail.libraryId,
        entityId: this.collectionDetail.id,
        type: 8,
        rate: this.collectionDetail.userRate
      })
    },
    edit() {
      this.$refs.collection.editCollection();
    },
    more() {
      this.$refs.collection.collectionContextMenu(this.collectionDetail);
    },
  }
}
</script>

<style lang="scss" scoped>


</style>
