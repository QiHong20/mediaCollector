<template>
  <div class="progress-box" ref="slider" @mousedown.stop="mouseDown"
       @mousemove="mouseMove"
       :class="{'touch-moving':isIndicating}"
       @touchstart.stop.prevent="progressTouchStart"
       @touchmove.stop.prevent="progressTouchMove"
       @touchend.stop.prevent="progressTouchEnd"
  >

    <div class="progress-total">
      <div class="progress-text" :style="{width:getCurrProgress()*100+'%'}">
        <!--  指示器文字-->
        <div class="indicator" v-if="showText">
          {{ progressText }}
        </div>

      </div>
      <div class="progress" :style="{width:progress*100+'%'}">
        <!-- 指示器小圆点-->
        <div class="indicator"></div>
      </div>
    </div>


  </div>
</template>

<script>

export default {
  name: 'customer-slider',
  components: {},
  props: {
    progress: {
      type: Number,
      default: 0
    },
    progressText: {
      type: String,
      default: "进度条"
    },
    showText: {
      type: Boolean,
      default: true
    }

  },

  data() {
    return {
      //是否正在调整进度
      isIndicating: false,
      //是否触摸进度条
      isTouchProgress: false,
      //调整进度时的X坐标
      indicatorClientX: 0,
      mouseClientX: 0,
      //触摸开始移动时的x
      touchStartClientX: null,
    }
  },
  computed: {},
  watch: {},
  mounted() {

  },
  methods: {
    /**
     * 进度条触摸事件开始
     */
    progressTouchStart(event) {
      this.indicatorClientX = event.changedTouches[0].clientX
      this.touchStartClientX = event.changedTouches[0].clientX;
      this.isIndicating = true;
      this.isTouchProgress = true;
      this.$emit("change", this.getProgress())
    },
    /**
     * 进度条触摸事件结束
     */
    progressTouchEnd(event) {

      if (this.isThumb) return;
      if (!this.isTouchProgress) return;
      console.debug("touchEnd", event);
      this.isTouchProgress = false;
      this.isIndicating = false;
      this.$emit("change", this.getProgress())

    },
    progressTouchMove(event) {
      if (!this.isTouchProgress) return;
      this.indicatorClientX = event.changedTouches[0].clientX
      this.isIndicating = true;
      this.$emit("change", this.getProgress())

    },
    getProgressOffset() {
      if (!this.$refs.slider) {
        return 0;
      }
      return this.$refs.slider.getBoundingClientRect().left;
    },
    getProgressWidth() {
      if (!this.$refs.slider) {
        return 0;
      }
      return this.$refs.slider.clientWidth;
    },
    getProgress() {
      return (this.indicatorClientX - this.getProgressOffset()) / this.getProgressWidth();
    },
    getCurrProgress() {
      if (this.isTouchProgress) {
        let number = (this.indicatorClientX - this.getProgressOffset()) / this.getProgressWidth();
        number = number > 1 ? 1 : number
        number = number < 0 ? 0 : number
        console.debug("getCurrProgress", number);
        return number;
      } else {
        let number = (this.mouseClientX - this.getProgressOffset()) / this.getProgressWidth();
        number = number > 1 ? 1 : number
        number = number < 0 ? 0 : number
        console.debug("getCurrProgress", number);
        return number;
      }

    },

    /**
     * 进度条触摸移动事件
     */

    mouseDown(event) {
      console.debug(event)
      event.stopPropagation();
      console.debug(this.getProgressOffset());
      this.indicatorClientX = event.clientX
      this.isIndicating = true;
      this.$emit("change", this.getProgress())
      document.addEventListener("mousemove", this.mouseMove)
      document.addEventListener("mouseup", this.mouseUp);
    },

    mouseMove(event) {
      console.debug(event)
      this.mouseClientX = event.clientX
      if (this.isIndicating) {
        this.indicatorClientX = event.clientX
        this.$emit("change", this.getProgress())
      } else {
        this.$emit("curr", this.getCurrProgress())
      }

    },
    mouseUp(event) {
      console.debug(event)
      if (!this.isIndicating) {
        return;
      }
      this.isIndicating = false;
      console.debug("mouseUp and set progress", event)
      this.indicatorClientX = event.clientX
      this.$emit("change", this.getProgress())
      document.removeEventListener("mousemove", this.mouseMove)
      document.removeEventListener("mouseup", this.mouseUp);
    },


  }

}
</script>
<style lang="scss" scoped>
@import '@/styles/CustomerSlider';

</style>
