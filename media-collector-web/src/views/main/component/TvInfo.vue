<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:8" :sm="7" :md="7" :lg="5" :xl="5">
      <div style="width: 100%" v-if="tvDetail.id">
        <tv-item
            :key="tvDetail.id"
            :tv="tvDetail"
            :show-title="false"
            :show-edit-btn="false"
            :poster-lazy="false"
            :img-width="isSmallScreen?480:360"
            ref="tv"
            :show-select-btn="false"></tv-item>
      </div>
    </el-col>
    <div class="info-box" style="">
      <div class="title-line">
        <div>
          <div class="info-column title">{{ tvDetail.title }}</div>
          <div class="info-column" v-if="tvDetail.premiered">
            {{
              tvDetail.year && tvDetail.year.length > 0 && tvDetail.year > 0 ? tvDetail.year : tvDetail.premiered ? tvDetail.premiered.substring(0, 4) : ""
            }}
          </div>
        </div>
        <other-rate
            :key="tvDetail.id"
            :entity-detail="tvDetail"
        ></other-rate>

      </div>


      <div class="info-column info-operate-box">
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">
          <el-button :size="tagSize" @click.stop="play">播放</el-button>
        </el-tooltip>
        <template v-if="tvDetail.viewed===1">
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
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>
        </el-tooltip>
        <div @click.stop="" class="user-rate-box">
          <el-rate v-model="tvDetail.userRate" :allow-half="true" @change="userRateHandle"></el-rate>
        </div>
      </div>


      <div class="info-column desc" v-if="tvDetail.plot||tvDetail.outline">
        <span v-if="tvDetail.plot">{{ tvDetail.plot.trim() }}</span>
        <span v-else-if="tvDetail.outline">{{ tvDetail.outline.trim() }}</span>
      </div>

      <div class="info-column" style="max-width: 900px;margin-top: 20px">
        <el-col :span="12">收录时间:
          <el-tag type="info" :size="tagSize">{{ tvDetail.createTime }}</el-tag>
        </el-col>
        <el-col :span="12" v-if="tvDetail.lastViewTime">上一次观看:
          <el-tag type="info" :size="tagSize">{{ tvDetail.lastViewTime }}</el-tag>
        </el-col>

        <el-col :span="12" v-if="tvDetail.runtime">片长:
          <el-tag type="info" :size="tagSize">{{ tvDetail.runtime }}分钟</el-tag>
        </el-col>
        <!--        <el-col :span="12" v-if="tvDetail.tmdbId">tmdbId:-->
        <!--          <tag-box type="info" :url="`https://www.themoviedb.org/tv/${tvDetail.tmdbId}`" :tag="tvDetail.tmdbId" :is-open-window="true"></tag-box>-->
        <!--        </el-col>-->
        <!--        <el-col :span="12" v-if="tvDetail.imdbId">imdbId:-->
        <!--          <tag-box type="info" :url="`https://imdb.com/title/${tvDetail.imdbId}/`" :tag="tvDetail.imdbId" :is-open-window="true"></tag-box>-->
        <!--        </el-col>-->
        <!--        <el-col :span="12" v-if="tvDetail.doubanId">-->
        <!--          豆瓣:-->
        <!--          <tag-box type="info" :url="`https://movie.douban.com/subject/${tvDetail.doubanId}/`" :tag="tvDetail.doubanId" :is-open-window="true"></tag-box>-->
        <!--        </el-col>-->
        <el-col :span="12" v-if="tvDetail.genres&&tvDetail.genres.length>0">类别:
          <template v-for="item in tvDetail.genres">
            <tag-box query-path="/main/tv" :query-value="item.genreId" :query-name="item.genre" query-type="genre" type="warning" :key="item.genre" :is-nav="true" :tag="item.genre"></tag-box>
          </template>
        </el-col>
        <el-col :span="12" v-if="tvDetail.originalLanguageName">原始语言:
          <tag-box query-path="/main/tv" :query-value="tvDetail.originalLanguage" :query-name="tvDetail.originalLanguageName" query-type="country" type="info" :is-nav="true" :tag="tvDetail.originalLanguageName"></tag-box>
        </el-col>
        <el-col :span="24" v-if="tvDetail.tags&&tvDetail.tags.length>0">标签:
          <template v-for="item in tvDetail.tags">
            <tag-box query-path="/main/tv" :query-value="item.tagId" :query-name="item.tag" query-type="tag" :key="item.tag" :tag="item.tag" :is-nav="true"></tag-box>

          </template>
        </el-col>
        <el-col :span="24" v-if="tvDetail.studio&&tvDetail.studio.length>0">发行商:
          <template v-for="item in tvDetail.studio">
            <tag-box query-path="/main/tv" :query-value="item.studioId" :query-name="item.studio" query-type="studio" :key="item.studio" type="warning" :tag="item.studio" :is-nav="true"></tag-box>
          </template>
        </el-col>
        <el-col :span="24" v-if="tvDetail.filePath">文件目录:
          <span class="file-path">  {{ tvDetail.filePath }}</span>
        </el-col>
      </div>

    </div>
  </div>
</template>

<script>
import TvItem from "../tv/TvItem"
import OtherRate from "./OtherRate"


import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";
import TagBox from "@/views/main/component/TagBox.vue";

export default {
  name: 'TvInfo',
  components: {TagBox, TvItem, OtherRate},
  props: {
    data: Object,
  },
  data() {
    return {
      tvDetail: Object.assign({}, DEFAULT_MOVIE_DETAIL),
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
    this.tvDetail = Object.assign({}, DEFAULT_MOVIE_DETAIL, this.data)
    this.inited = true
  },
  methods: {
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.tvDetail.libraryId,
        entityId: this.tvDetail.id,
        type: 3,
        rate: this.tvDetail.userRate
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
      this.$refs.tv.contextMenu(this.tvDetail);
    },
  }
}
</script>

<style lang="scss" scoped>


</style>
