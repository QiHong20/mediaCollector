<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:8" :sm="7" :md="7" :lg="5" :xl="5">
      <el-collapse-transition>
        <div style="width: 100%" v-if="tvEpisodeDetail.id">
          <tv-episode-item
              :key="tvEpisodeDetail.id"
              :tv-episode="tvEpisodeDetail"
              :show-title="false"
              :show-edit-btn="false"
              :context-disabled="true"
              :poster-lazy="false"
              :show-play-btn="showPlayBtn"
              :img-width="isSmallScreen?480:360"
              ref="tvEpisode"
              :show-select-btn="false"></tv-episode-item>
        </div>
      </el-collapse-transition>
    </el-col>
    <div class="info-box">
      <div class="info-column title">{{ tvEpisodeDetail.title }}</div>

      <div class="info-column" v-if="tvEpisodeDetail.premiered">
        {{
          tvEpisodeDetail.year && tvEpisodeDetail.year.length > 0 && tvEpisodeDetail.year > 0 ? tvEpisodeDetail.year : tvEpisodeDetail.premiered ? tvEpisodeDetail.premiered.substring(0, 4) : ""
        }}
      </div>
      <div class="info-column">
        第{{ tvEpisodeDetail?.tvSeasonInfo?.number }}季 · 第{{ tvEpisodeDetail.number }}集
      </div>

      <div class="info-column info-operate-box" v-if="showOperateBtn">
        <!--        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">-->
        <el-button :size="tagSize" @click.stop="play">播放</el-button>
        <!--        </el-tooltip>-->
        <template v-if="tvEpisodeDetail.viewed===1">
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为未观看" placement="bottom">

            <el-button :size="tagSize" icon="el-icon-success"></el-button>

          </el-tooltip>
        </template>
        <template v-else>
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为已观看" placement="bottom">
            <el-button :size="tagSize" icon="el-icon-circle-check"></el-button>
          </el-tooltip>
        </template>
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>
        </el-tooltip>

        <!--        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">-->
        <!--          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>-->
        <!--        </el-tooltip>-->
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>
        </el-tooltip>
        <div @click.stop="" class="user-rate-box">
          <el-rate v-model="tvEpisodeDetail.userRate" :allow-half="true" @change="userRateHandle"></el-rate>
        </div>
      </div>

      <div class="info-column">收录时间:
        <el-tag type="info" :size="tagSize">{{ tvEpisodeDetail.createTime }}</el-tag>
      </div>
      <div class="info-column" v-if="tvEpisodeDetail.lastViewTime">上一次观看:
        <el-tag type="info" :size="tagSize">{{ tvEpisodeDetail.lastViewTime }}</el-tag>
      </div>

      <div class="info-column" v-if="tvEpisodeDetail.runtime">片长:
        <el-tag type="info" :size="tagSize">{{ tvEpisodeDetail.runtime }}分钟</el-tag>
      </div>

      <div class="info-column" v-if="tvEpisodeDetail.parentFilePath">文件目录:
        <span class="file-path">  {{ tvEpisodeDetail.parentFilePath }}</span>
      </div>

      <div class="info-column desc" v-if="tvEpisodeDetail.plot">
        <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ tvEpisodeDetail.plot.trim() }}</span>
      </div>

      <div class="info-column desc" v-if="!tvEpisodeDetail.plot&&tvEpisodeDetail.outline">
        <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ tvEpisodeDetail.outline.trim() }}</span>
      </div>

    </div>
  </div>
</template>

<script>
import TvEpisodeItem from "../tv/TvEpisodeItem"

import {DEFAULT_TV_EPISODE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'TvInfo',
  components: {TvEpisodeItem},
  props: {
    data: Object,
    showPlayBtn: {
      type: Boolean,
      default: false
    },
    showOperateBtn: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      tvEpisodeDetail: Object.assign({}, DEFAULT_TV_EPISODE_DETAIL),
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
    this.tvEpisodeDetail = Object.assign({}, DEFAULT_TV_EPISODE_DETAIL, this.data)
    this.inited = true
  },
  methods: {
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.tvEpisodeDetail.libraryId,
        entityId: this.tvEpisodeDetail.id,
        type: 5,
        rate: this.tvEpisodeDetail.userRate
      })
    },
    play() {
      console.debug("playBtn pressed")
      this.$refs.tvEpisode.play();
    },
    edit() {
      this.$refs.tvEpisode.editTvEpisode();
    },
    more(event) {
      console.log(event, "123123")
      this.$refs.tvEpisode.tvEpisodeContextMenu(event);
    },
  }
}
</script>

<style lang="scss" scoped>


</style>
