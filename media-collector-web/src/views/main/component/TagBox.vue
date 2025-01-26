<template>
  <el-tag :type="type" class="tag-box" :size="tagSize" @click="handleClick" :class="{'can-click':isNav||isOpenWindow}">
    {{ tag }}
  </el-tag>
</template>

<script>

export default {
  name: 'TagBox',
  components: {},
  props: {
    type: {
      type: String,
      default: "info"
    },
    tag: String | Number,
    url: String,
    isNav: {
      type: Boolean,
      default: false,
    },
    isOpenWindow: {
      type: Boolean,
      default: false,
    },
    queryValue: String | Number,
    queryName: String,
    queryType: String,
    queryPath: String,
  },
  data() {
    return {};
  },

  watch: {},
  computed: {
    currentLibrary() {
      return this.$store.state.app.currentLibrary;
    },
    tagSize() {
      return this.$store.state.screen.isTouchMode ? "mini" : "small"
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    handleClick() {
      if (this.isNav) {


        console.log(this.currentLibrary)

        this.$router.push({
          path: this.queryPath,
          query: {
            queryProperty2Value: this.queryValue,
            queryProperty2ValueName: this.queryName,
            queryProperty2: this.queryType,
            pageType: 2
          }
        });
      }
      if (this.isOpenWindow) {
        window.open(this.url)
      }
    },
  }
}
</script>

<style lang="scss">
.tag-box {
  &.can-click {
    cursor: pointer;

    &:hover {
      background: rgba(214, 214, 214, 0.47);
      color: #dbdbdb;
    }
  }
}
</style>
