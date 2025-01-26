<template>
  <div @click.stop="" class="next-extend-box extend-box">
    <div class="play-next-title">
      <div style="text-align: left;color: #fff;font-size: 16pt;font-weight: bold">播放下一个</div>
    </div>
    <div style="flex-grow: 1;overflow: auto">
      <tv-episode-info :data="videoInfo"
                       :show-play-btn="true"
                       :show-operate-btn="false"
                       :key="videoInfo.id"></tv-episode-info>
    </div>

  </div>
</template>

<script>


import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CoverImage from "@/views/main/component/CoverImage.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";
import MovieItem from "@/views/main/movie/MovieItem.vue";
import TvEpisodeItem from "@/views/main/tv/TvEpisodeItem.vue";
import TvEpisodeInfo from "@/views/main/component/TvEpisodeInfo.vue";

export default {
  name: 'PlayerNext',
  components: {TvEpisodeInfo, TvEpisodeItem, MovieItem, CoverImage, CustomVirtualScroller},
  props: {
    videoInfo: Object,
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
      let res = (await this.$http.post('/tv/lastPlayInfo/tvEpisode/' + item.id)).data
      console.debug(res);
      this.$playerEvent.$emit("play", {movieFileId: res.movieFileId, time: res.time})
      this.$emit("hide")
    },
  }
}
</script>

<style lang="scss">


</style>
