<template>
  <RecycleScroller
      class="scroller"
      :items="inited?items:[]"
      :gridItems="gridItem"
      :direction="direction"
      :skipHover="true"
      :style="{
        height: scrollerHeight,
      minHeight:viewSize?viewSize:'200px'}"
      :buffer="bufferHeight"
      ref="scroller"
      :key-field="itemKey"
      :item-size="itemSize"
      @visible="scrollerVisible"
      @hidden="scrollerHidden"
      :itemSecondarySize="secondarySize"
  >
    <template v-slot="{ item,index,active }">
      <div
          v-if="active"
          :class="{logClass:false,placeholder:!active}"
          style="height: 100%;"
          :style="{paddingLeft: gridMode?((gridWidth-posterWidth)/2+'px'):'0px',paddingRight: gridMode?((gridWidth-posterWidth)/2+'px'):'0px'}"
      >

        <slot name="mask" v-bind:status="{item:item,index,active,imgWidth:getImageWidth(posterWidth)}"></slot>
      </div>
    </template>
  </RecycleScroller>
</template>

<script>
import {RecycleScroller} from 'vue-virtual-scroller'
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import {computeRowItemBox, getImageWidth, SizeEnum, SizeProperty} from "@/utils/RenderUtils";
import {debounce} from "throttle-debounce";

export default {
  name: 'custom-virtual-scroller',
  components: {RecycleScroller},
  props: {
    items: Array,
    /**
     * 总的区域宽度
     */
    directViewWidth: Number,

    isFull: {
      type: Boolean,
      default: true
    },
    viewSize: {
      type: String,
      default: '50%'
    },
    gridMode: {
      type: Boolean,
      default: true
    },
    /**
     * 图片下面的行数，一行对应18px，
     */
    remarkLineAmount: {
      type: Number,
      default: 1
    },
    /**
     * 保持缓存的长度
     */
    bufferHeight: {
      type: Number,
      default: 1000
    },
    /**
     * 修正高度
     */
    offsetItemHeight: {
      type: Number,
      default: 0
    },
    sizeProperty: {
      type: SizeProperty,
      default: () => SizeEnum.movieLine
    },
    space: {
      type: Number,
      default: 10
    },
    /**
     * 高宽比
     */
    posterRate: Number,
    /**
     * 不等于0时直接使用该值作为高度
     */
    directLineHeight: {
      type: Number,
      default: 0
    },
    itemKey: String,
    remark: String,
    viewRef: HTMLDivElement,
    direction: {
      type: String,
      default: "vertical"
    },
  },
  data() {
    return {
      renderStatus: 0,
      posterHeight: 150,
      posterWidth: 100,
      lineHeight: 150,
      inited: false,
      viewWidth: 0,
      posterWidthRate: 20,
      gridWidth: 20,
      posterLineAmount: 10,
      initItemBox: debounce(1, (index) => {
        this._initItemBox(index);
      }, {atBegin: false}),
    };
  },
  created() {
    this.refreshViewWidth()
  },
  computed: {

    secondarySize() {
      if (this.direction === 'vertical') {
        if (this.gridMode) {
          return this.gridWidth;
        } else {
          console.log("this.viewWidth==========", this.viewWidth, this.lineHeight)
          return this.viewWidth
        }
      }
      return this.lineHeight
    },
    scrollerHeight() {
      return this.direction === 'vertical' ? (this.isFull ? '100%' : this.viewSize) : (this.lineHeight) + 'px';
    },
    logClass() {
      let data = {}
      data[`bufferHeight${this.bufferHeight}`] = true;
      data[`lineHeight${this.lineHeight}`] = true
      data[`itemSize${this.itemSize}`] = true
      data[`gridWidth${this.gridWidth}`] = true
      data[`scrollerHeight${this.scrollerHeight}`] = true
      return data;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    itemSize() {
      return this.direction === 'vertical' ? this.lineHeight + this.space : this.posterWidth + this.space
    },
    gridItem() {
      if (!this.gridMode) {
        return 1
      }
      return this.direction === 'vertical' ? this.posterLineAmount : 1;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    isCollapse() {
      return this.$store.state.app.isCollapse;
    },
  },
  watch: {
    innerWidth() {
      setTimeout(() => this.initItemBox(1), 500)
    },
    items() {
      this.initItemBox(2);
    },
    posterRate() {
      this.initItemBox(3);
    },
    isCollapse() {
      console.debug("isCollapse,", this.isCollapse)
      if (!this.isSmallScreen) {
        setTimeout(() => this.initItemBox("isCollapse"), 600);
      }
    },
  },
  beforeDestroy() {
    console.debug("beforeDestroy", this.source)
  },
  mounted() {
    this.initItemBox(4);
  },
  methods: {
    refreshViewWidth() {
      let viewWidth;
      if (this.viewRef) {
        if (this.viewRef.clientWidth <= 0) {
        } else {

          viewWidth = this.viewRef.clientWidth;
        }
      } else {
        if (this.directViewWidth <= 0) {
        } else {
          viewWidth = this.directViewWidth;
        }
      }
      this.viewWidth = viewWidth;
    },
    getImageWidth,
    scrollToItem(index) {
      console.log("customVirtual scrollToItem", this.$refs.scroller, index)
      this.$refs.scroller.scrollToItem(index)
    },
    scrollerHidden() {
      console.debug("scrollerHidden")
    },
    scrollerVisible() {
      console.debug("scrollerVisible")
      if (!this.inited)
        this.initItemBox(11);
    },
    _initItemBox(index) {
      this.inited = false;
      console.debug("initItemBox", index, this.remark);
      this.refreshViewWidth()
      if (!this.viewWidth) {
        return;
      }
      if ((this.direction === 'vertical' && this.gridMode) || (this.direction === 'horizontal')) {
        let {
          posterLineAmount,
          posterWidth,
          posterWidthRate,
          posterHeight,
          gridWidth,
          lineHeight
        } = computeRowItemBox(this.viewWidth, this.posterRate, this.sizeProperty, this.isSmallScreen ? 10 : 40);
        this.posterLineAmount = posterLineAmount
        this.posterWidth = posterWidth
        this.posterWidthRate = posterWidthRate
        this.gridWidth = this.gridMode ? gridWidth : this.viewWidth
        this.posterHeight = posterHeight;

        console.info(`计算box大小-1,this.remark=${this.remark},this.lineHeight=${lineHeight},this.offsetItemHeight=${this.offsetItemHeight},this.remarkLineAmount=${this.remarkLineAmount}`)
        this.lineHeight = lineHeight + this.offsetItemHeight + this.remarkLineAmount * 28
        if (this.directLineHeight > 0) {
          this.lineHeight = this.directLineHeight;
        }
        console.info(`计算box大小,viewWidth=${this.viewWidth},this.remark=${this.remark},this.posterWidth=${this.posterWidth},this.posterRate=${this.posterRate},this.posterHeight=${this.posterHeight}, this.posterHeight=${this.posterHeight}, this.remark=${this.remark},this.gridWidth=${this.gridWidth},this.lineHeight=${this.lineHeight}`);
      } else {
        //垂直布局并且不是表格
        this.lineHeight = this.offsetItemHeight
        console.debug(`计算box大小,viewWidth=${this.viewWidth},this.remark=${this.remark},this.posterWidth=${this.posterWidth},this.posterRate=${this.posterRate},this.posterHeight=${this.posterHeight}, this.posterHeight=${this.posterHeight}, this.remark=${this.remark},this.gridWidth=${this.gridWidth},this.lineHeight=${this.lineHeight}`);
      }
      this.inited = true;

    },
  }
}

</script>

<style lang="scss">
@import '@/styles/Var.scss';

.default-box {
  border-radius: 5px;
  background: $background-img-default;
  //filter: blur(5px);
  filter: brightness(60%);

}

.placeholder {
  //background: #000;
  border: #000 solid 1px;
  display: block;
  width: 100%;
  height: 100%;
  padding: 10px;
}
</style>
