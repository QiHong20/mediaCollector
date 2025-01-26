<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:8" :sm="6" :md="6" :lg="4" :xl="4">
      <el-collapse-transition>
        <div style="width: 100%" v-if="tvSeasonDetail.id">
          <tv-season-item
              :key="tvSeasonDetail.id"
              :tv-season="tvSeasonDetail"
              :context-disabled="true"
              :show-title="false"
              :show-second-desc="false"
              :show-edit-btn="false"
              :img-width="isSmallScreen?480:360"
              :poster-lazy="false"
              ref="tv"
              :show-select-btn="false"></tv-season-item>
        </div>
      </el-collapse-transition>
    </el-col>
    <div class="info-box">
      <div class="info-column title" style="">{{ tvSeasonDetail.tvTitle }}</div>
      <div class="info-column">{{ tvSeasonDetail.title }} (第{{ tvSeasonDetail.number }}季)</div>
      <div class="info-column" v-if="tvSeasonDetail.premiered">
        {{
          tvSeasonDetail.year && tvSeasonDetail.year.length > 0 && tvSeasonDetail.year > 0 ? tvSeasonDetail.year : tvSeasonDetail.premiered ? tvSeasonDetail.premiered.substring(0, 4) : ""
        }}
      </div>
      <div class="info-column info-operate-box">
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">
          <el-button :size="tagSize" @click.stop="play">播放</el-button>
        </el-tooltip>
        <template v-if="tvSeasonDetail.viewed===1">
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为未观看" placement="bottom">

            <el-button :size="tagSize" icon="el-icon-success"></el-button>

          </el-tooltip>
        </template>
        <template v-else>
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为已观看" placement="bottom">
            <el-button :size="tagSize" icon="el-icon-circle-check"></el-button>
          </el-tooltip>
        </template>
        <!--        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">-->
        <!--          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>-->
        <!--        </el-tooltip>-->
        <!--        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">-->
        <!--          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>-->
        <!--        </el-tooltip>-->
        <div @click.stop="" class="user-rate-box">
          <el-rate v-model="tvSeasonDetail.userRate" :allow-half="true" @change="userRateHandle"></el-rate>
        </div>
      </div>


      <div class="info-column">收录时间:
        <el-tag type="info" :size="tagSize">{{ tvSeasonDetail.createTime }}</el-tag>
      </div>
      <div class="info-column" v-if="tvSeasonDetail.lastViewTime">上一次观看:
        <el-tag type="info" :size="tagSize">{{ tvSeasonDetail.lastViewTime }}</el-tag>
      </div>

      <div class="info-column" v-if="tvSeasonDetail.runtime">片长:
        <el-tag type="info" :size="tagSize">{{ tvSeasonDetail.runtime }}分钟</el-tag>
      </div>

      <div class="info-column" v-if="tvSeasonDetail.filePath">文件目录:
        <span class="file-path">  {{ tvSeasonDetail.filePath }}</span>
      </div>

      <div class="info-column desc" v-if="tvSeasonDetail.plot">
        <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ tvSeasonDetail.plot.trim() }}</span>
      </div>

      <div class="info-column desc" v-if="!tvSeasonDetail.plot&&tvSeasonDetail.outline">
        <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ tvSeasonDetail.outline.trim() }}</span>
      </div>

    </div>
  </div>
</template>

<script>
import TvSeasonItem from "../tv/TvSeasonItem"

import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'TvInfo',
  components: {TvSeasonItem},
  props: {
    data: Object,
  },
  data() {
    return {
      tvSeasonDetail: Object.assign({}, DEFAULT_MOVIE_DETAIL),
      inited: false,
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
    this.tvSeasonDetail = Object.assign({}, DEFAULT_MOVIE_DETAIL, this.data)
    this.inited = true
  },
  methods: {
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.tvSeasonDetail.libraryId,
        entityId: this.tvSeasonDetail.id,
        type: 4,
        rate: this.tvSeasonDetail.userRate
      })
    },
    play() {
      console.debug("playBtn pressed")
      this.$refs.tv.play();
    },
    viewedCartoon() {
      // 上报该漫画已看消息
      this.$refs.cartoon.viewedCartoon();
    },
    unViewedCartoon() {
      // 上报该漫画未看消息
      this.$refs.cartoon.unViewedCartoon();
    },
    edit() {
      this.$refs.tv.editTv();
    },
    more() {
      this.$refs.tv.contextMenu(this.tvSeasonDetail);
    },
  }
}
</script>

<style lang="scss" scoped>


</style>
