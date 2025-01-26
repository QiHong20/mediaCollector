<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:8" :sm="7" :md="7" :lg="5" :xl="5">
      <!--      <el-collapse-transition>-->
      <div style="width: 100%" v-if="movieDetail.id">
        <movie-item
            :key="movieDetail.id"
            :movie="movieDetail"
            :show-title="false"
            :show-edit-btn="false"
            :show-play-btn="showPlayBtn"
            :poster-lazy="false"
            :use-real-scale="true"
            :height-rate="heightRate"
            :show-second-desc="false"
            :prevent-click-event="preventClickEvent"
            :img-width="isSmallScreen?480:360"
            ref="movie"
            :show-select-btn="false"></movie-item>
      </div>
      <!--      </el-collapse-transition>-->
    </el-col>
    <div class="info-box">
      <div class="title-line">
        <div>
          <div class="info-column title">
            {{ movieDetail.title }}
          </div>
          <div class="info-column" v-if="movieDetail.year || movieDetail.premiered">
            {{ movieDetail.year ? movieDetail.year : movieDetail.premiered }} {{ minutesToTime(movieDetail.runtime) }}
          </div>
        </div>
        <other-rate :key="movieDetail.id" :entity-detail="movieDetail"></other-rate>
      </div>


      <div class="info-column info-operate-box">
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom">
          <el-button :size="tagSize" @click.stop="play">播放</el-button>
        </el-tooltip>
        <template v-if="movieDetail.viewed===1">
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为未观看"
                      placement="bottom">

            <el-button :size="tagSize" icon="el-icon-success" @click.stop="unViewedMovie"></el-button>

          </el-tooltip>
        </template>
        <template v-else>
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为已观看"
                      placement="bottom">
            <el-button :size="tagSize" icon="el-icon-circle-check" @click.stop="viewedMovie"></el-button>
          </el-tooltip>
        </template>
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>
        </el-tooltip>

        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>
        </el-tooltip>

        <div @click.stop="" class="user-rate-box" style="margin-left: 20px">
          <el-rate v-model="movieDetail.userRate" @change="userRateHandle" :allow-half="true"></el-rate>
        </div>
      </div>


      <div class="info-column desc" :style="{'max-height':showDesc?'none':'200px'}"
           @click="descToggle" v-if="movieDetail.plot||movieDetail.outline">
        <span v-if="movieDetail.plot" v-html="movieDetail.plot.trim()"/>
        <span v-else-if="movieDetail.outline" v-html="movieDetail.outline.trim()"></span>
      </div>
      <div class="info-column" style="max-width: 900px;margin-top: 20px">
        <el-row>
          <el-col :span="12" v-if="movieDetail.createTime">
            收录时间:
            <el-tag type="info" :size="tagSize">{{ movieDetail.createTime }}</el-tag>
          </el-col>
          <el-col :span="12" v-if="movieDetail.premiered">
            发行时间:
            <el-tag type="info" :size="tagSize">{{ movieDetail.premiered }}</el-tag>
          </el-col>
          <el-col :span="12" v-if="movieDetail.lastViewTime">
            上一次观看:
            <el-tag type="info" :size="tagSize">{{ movieDetail.lastViewTime }}</el-tag>
          </el-col>


          <el-col :span="12" v-if="movieDetail.gechuId">gechuId:

            <tag-box type="info" :size="tagSize"> {{ movieDetail.gechuId }}</tag-box>
          </el-col>
          <el-col :span="12" v-if="movieDetail.dmmId">DMM:
            <el-tag type="info" :size="tagSize"> {{ movieDetail.dmmId }}</el-tag>
          </el-col>
          <el-col :span="12" v-if="movieDetail.genres&&movieDetail.genres.length>0">类别:
            <template v-for="item in movieDetail.genres">
              <tag-box query-path="/main/index" :query-value="item.genreId" :query-name="item.genre" query-type="genre" type="warning" :key="item.genre" :is-nav="true" :tag="item.genre"></tag-box>
            </template>
          </el-col>
          <el-col :span="12" v-if="movieDetail.originalLanguageName">原始语言:
            <tag-box query-path="/main/index" :query-value="movieDetail.originalLanguage" :query-name="movieDetail.originalLanguageName" query-type="country" type="info" :is-nav="true" :tag="movieDetail.originalLanguageName"></tag-box>
          </el-col>
          <el-col :span="24" v-if="movieDetail.tags&&movieDetail.tags.length>0">标签:
            <template v-for="item in movieDetail.tags">
              <tag-box query-path="/main/index" :query-value="item.tagId" :query-name="item.tag" query-type="tag" :key="item.tag" :tag="item.tag" :is-nav="true"></tag-box>
            </template>
          </el-col>
          <el-col :span="24" v-if="movieDetail.collections&&movieDetail.collections.length>0">合集:
            <template v-for="item in movieDetail.collections">
              <tag-box :type="'primary'" query-path="/main/index" :query-value="item.collectionId" :query-name="item.name" query-type="collection" :key="item.name" :tag="item.name" :is-nav="true"></tag-box>
            </template>
          </el-col>

          <el-col :span="24" v-if="movieDetail.studio&&movieDetail.studio.length>0">发行商:
            <template v-for="item in movieDetail.studio">
              <tag-box query-path="/main/index" :query-value="item.studioId" :query-name="item.studio" query-type="studio" :key="item.studio" type="warning" :tag="item.studio" :is-nav="true"></tag-box>
            </template>
          </el-col>
          <el-col :span="24" v-if="movieDetail.parentFilePath">文件目录:
            <span class="file-path">  {{ movieDetail.parentFilePath }}</span>
          </el-col>
        </el-row>
      </div>


    </div>
  </div>
</template>

<script>
import MovieItem from "../movie/MovieItem"
import OtherRate from "./OtherRate"

import {DEFAULT_MOVIE_DETAIL, minutesToTime} from "@/utils/FunUtils";
import TagBox from "@/views/main/component/TagBox.vue";

export default {
  name: 'MovieInfo',
  components: {TagBox, MovieItem, OtherRate},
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
      movieDetail: Object.assign({}, DEFAULT_MOVIE_DETAIL),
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
    this.movieDetail = Object.assign({}, DEFAULT_MOVIE_DETAIL, this.data)
    console.debug("this.movieDetail is ", this.data)
    this.inited = true
  },
  methods: {

    descToggle() {
      this.showDesc = !this.showDesc;
    },
    minutesToTime,
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.movieDetail.libraryId,
        entityId: this.movieDetail.id,
        rate: this.movieDetail.userRate
      })
    },
    play() {
      console.debug("playBtn pressed")
      this.$refs.movie.play();
    },
    unViewedMovie() {
      // 上报该漫画已看消息
      this.$refs.movie.unViewedMovie();
    },
    viewedMovie() {
      // 上报该漫画未看消息
      this.$refs.movie.viewedMovie();
    },
    edit() {
      this.$refs.movie.editMovie();
    },
    more(event) {
      this.$refs.movie.contextMenu(event);
    },
  }
}
</script>

<style lang="scss" scoped>


</style>
