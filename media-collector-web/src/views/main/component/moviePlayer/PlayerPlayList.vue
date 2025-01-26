<template>
  <div @click.stop="" class="playlist-extend-box extend-box">
    <div class="play-list-title">
      <div style="text-align: left;color: #fff;font-size: 16pt;font-weight: bold">按列表播放</div>
      <div style="text-align: left;color: #999;">{{ playList.length }}个项目</div>

    </div>

    <div style="flex-grow: 1;overflow: auto">
      <custom-virtual-scroller
          class="scroller"
          :items="playList"
          :remark="'影片播放列表'"
          :remark-line-amount="0"
          :grid-mode="false"
          :poster-rate="75"
          :viewRef="parentRef"
          :offsetItemHeight="50"
          item-key="title"
      >
        <template #mask="{status:{item,imgWidth,active,index}}">
          <div class="play-list-item" @click="play(item)">
            <div class="play-list-item-icon">
              <!--              {{item.movieFileId}}-{{movieFileId}}-->
              <i class="iconfont control-btn icon-a-zhengzaizhibozhengzaibofang" style="align-content: center" v-if="item.movieFileId===movieFileId"></i>
            </div>
            <!--            <div style="width: 75px;flex-grow: 0">-->
            <!--              <tv-episode-item-->
            <!--                  :tv-episode="item"-->
            <!--                  :lazy-distance="2000"-->
            <!--                  :poster-lazy="false"-->
            <!--                  :active="active"-->
            <!--                  :key="item.id"-->
            <!--                  :show-title="false"-->
            <!--                  :show-second-desc="false"-->
            <!--                  :show-play-btn="true"-->
            <!--                  :show-select-btn="false"-->
            <!--                  :show-edit-btn="false"-->
            <!--                  :cover-image-paint-handle-fun="paintFunHandle"-->
            <!--                  :height-rate="75"-->
            <!--                  :img-width="imgWidth"></tv-episode-item>-->
            <!--            </div>-->
            <div class="play-list-item-title">
              <div class="title-l1">{{ item.title }}</div>
              <!--                          <div class="title-l2">第{{ videoInfo?.tvSeasonInfo?.number }}季 · 第{{ item.number }}集 - -->
              <!--                            {{ item.title }}-->
              <!--                          </div>-->
            </div>
            <!--            <div class="play-list-runtime">{{ item.runtime }}分钟</div>-->
          </div>
        </template>
      </custom-virtual-scroller>
    </div>

  </div>
</template>

<script>


import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";

export default {
  name: 'PlayerPlayList',
  components: {CustomVirtualScroller},
  props: {
    playList: Array,
    movieFileId: Number,
    parentRef: HTMLDivElement,
  },
  data() {
    return {
      paintFunHandle: generateHandle(2, this.isDestroyed),
    }
  },

  computed: {
    SizeEnum() {
      return SizeEnum
    }
  },
  watch: {},
  mounted() {

  },
  beforeDestroy() {

  },
  created() {

  },
  methods: {
    async play(item) {
      // await this.refresh()
      // let res = (await this.$http.post('/tv/lastPlayInfo/tvEpisode/' + item.id)).data
      // console.debug(res);
      this.$playerEvent.$emit("play", {
        movieFileId: item.movieFileId,
        movieId: item.movieId,
        tvEpisodeId: item.tvEpisodeId,
        playList: this.playList
      })
      this.$emit("hide")
    },
  }
}
</script>

<style lang="scss">


</style>
