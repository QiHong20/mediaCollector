<template>
  <div @click.stop="" class="preview-extend-box extend-box">
    <custom-virtual-scroller
        class="scroller"
        :items="videoInfo.previewList[0].list"
        :poster-rate="videoInfo.previewList[0].width&&videoInfo.previewList[0].height?(Math.floor(videoInfo.previewList[0].height/videoInfo.previewList[0].width*100)):66"
        :direction="'horizontal'"
        remark="预览"
        :viewRef="parentRef"
        :size-property="SizeEnum.previewLine"
        item-key="id"
    >
      <template #mask="{status:{item,imgWidth,active}}">
        <div style="width: 100%" :key="item.id" v-if="active" class="preview-item">
          <cover-image
              v-if="item.id"
              :src="`/api/resource/preview/${item.id}/thumb/byte?width=${imgWidth}`"
              :float-image-src="`/api/resource/preview/${item.id}/webm/byte`"
              :height-rate="item.width&&item.height?(Math.floor(item.height/item.width*100)):66"
              :use-real-scale="true"
              :show-border="true"
              @click.native="playPreview(item)"
              :paint-fun-handle="paintFfmpegFunHandle">
            <template v-slot:mask="">
              <div class="preview-time">
                {{ secondToTime(item.startTime) }}
              </div>
            </template>
          </cover-image>
          <div style="width: 99999px;height: 0"></div>
        </div>
      </template>

    </custom-virtual-scroller>

  </div>
</template>

<script>


import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CoverImage from "@/views/main/component/CoverImage.vue";
import {secondToTime} from "../../../../utils/FunUtils";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";

export default {
  name: 'PlayerPreview',
  components: {CoverImage, CustomVirtualScroller},
  props: {
    videoInfo: Object,
    parentRef: HTMLDivElement,
    movieFileId: Number
  },
  data() {
    return {
      paintFfmpegFunHandle: generateHandle(1, this.isDestroyed),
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
    secondToTime,
    playPreview(preview) {
      console.debug(preview)
      // this.setCurrentTime(preview.startTime)

      this.$playerEvent.$emit("play", {movieFileId: this.movieFileId, time: preview.startTime})

    },
  }
}
</script>

<style lang="scss">
.preview-item {
  cursor: pointer;
}

</style>
