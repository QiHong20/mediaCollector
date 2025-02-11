<template>
  <div @click.stop="" class="preview-extend-box extend-box" style="width: 100%;overflow: auto;background: #00000099;">
    <custom-virtual-scroller
        class="scroller"
        :items="pageList"
        remark="漫画图片预览"
        :poster-rate="75"
        :direction="'horizontal'"
        :viewRef="parentRef"
        ref="thumbList"
        item-key="id"
    >
      <template #mask="{status:{item,imgWidth,active,index}}">
        <div style="width: 100%;" class="preview-item">
          <cover-image
              v-if="active"
              :src="`/api/resource/cartoon/${item.cartoonId}/${item.uuid}/byte?width=360`"
              :paint-fun-handle="thumbPaintFunHandle"
              :use-real-scale="false"
              :padding="0"
              :height-rate="75"
              :key="item.uuid"
              @click.native.stop="scrollToUuidPage(item.uuid)">
            <template v-slot:mask="">
              <div class="preview-page-index" v-show="inited">
                {{ index }}
              </div>
            </template>
          </cover-image>
        </div>
      </template>
    </custom-virtual-scroller>

  </div>
</template>

<script>


import CustomVirtualScroller from "@/views/main/component/CustomVirtualScroller.vue";
import CoverImage from "@/views/main/component/CoverImage.vue";
import {SizeEnum} from "@/utils/RenderUtils";
import generateHandle from "@/utils/ImagePaint";

export default {
  name: 'CartoonPreview',
  components: {CoverImage, CustomVirtualScroller},
  props: {
    pageList: Array,
    parentRef: HTMLDivElement,
    cartoonId: Number,
    currIndex: Number
  },
  data() {
    return {
      inited: false,
      thumbPaintFunHandle: generateHandle(2, this.isDestroyed),
    }
  },

  computed: {
    SizeEnum() {
      return SizeEnum
    }
  },
  watch: {
    currIndex() {
      setTimeout(() => {
        console.log("currIndex 发生变化", this.currIndex)
        this.$refs.thumbList.scrollToItem(this.currIndex);
      }, 500)

    },
  },
  mounted() {
    setTimeout(() => {
      console.log("mounted preview", this.$refs.thumbList, this.currIndex)
      this.$refs.thumbList.scrollToItem(this.currIndex);
      this.inited = true;
    }, 500)
  },
  beforeDestroy() {

  },
  created() {

  },
  methods: {
    scrollToUuidPage(uuid) {
      this.$viewerEvent.$emit("play", {
        cartoonId: this.cartoonId,
        viewerUuid: uuid
      })
    },
  }
}
</script>

<style lang="scss">
.preview-item {
  cursor: pointer;
}

</style>
