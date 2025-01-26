<template>
  <div class="virtual-line-box" :class="{vertical:direction==='vertical',horizontal:direction!=='vertical'}">
    <div :style="{width:( posterWidth-20)+'px'}" class="no-caret" v-for="item in source" :key="item.id">
      <div v-show="renderStatus===0&&!active" :style="{display:'block',paddingTop:posterRate+'%',width:'100%'}" class="default-box">
      </div>
      <el-tooltip v-show="renderStatus===0&&!active" popper-class="tooltip-box" effect="dark" :content="item.title" placement="top" :hide-after="0">
        <div class="one-line">
          <div class="land"></div>
          <span class="text">{{ item.title }}</span>
        </div>
      </el-tooltip>
      <template v-if="active&&renderStatus===1">
        <slot name="mask" v-bind:status="{item}"></slot>
      </template>
    </div>
  </div>
</template>

<script>

export default {
  name: 'item-tab-item',
  components: {},
  props: {
    index: { // index of current item
      type: Number
    },
    source: Array,
    posterHeight: Number,
    posterWidth: Number,
    posterWidthRate: Number,
    posterLineAmount: Number,
    direction: {
      type: String,
      default: "vertical"
    },
    posterRate: Number,
    active: Boolean,
  },
  data() {
    return {
      renderStatus: 0
    }
  },

  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  watch: {
  },
  beforeDestroy() {
    console.debug("beforeDestroy", this.source)
  },
  mounted() {
    console.debug("mounted", this.source, this.libraryId)
    setTimeout(() => {
      if (!this._isDestroyed) {
        this.renderStatus = 1;
      }
    }, 200)
  },
  methods: {}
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

</style>
