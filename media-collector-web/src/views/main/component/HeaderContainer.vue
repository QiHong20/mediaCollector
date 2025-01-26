<template>
  <div class="header-container">
    <div class="path">{{ headName }}</div>
    <div class="content">
      <slot name="content" v-bind:status="{}"></slot>
    </div>
    <div class="operate">
      <slot name="operate" v-bind:status="{}"></slot>
    </div>
  </div>
</template>

<script>

export default {
  name: 'HeaderContainer',
  components: {},
  props: {},
  data() {
    return {};
  },

  watch: {},
  computed: {
    headName() {
      if (this.$route.path.indexOf("main/profile") >= 0) {
        return "个人资料"
      } else {
        return this.$store.state.app.currentLibrary.name
      }
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {}
}
</script>

<style lang="scss">

.header-container {
  display: flex;
  flex-direction: row;
  flex-wrap: nowrap;
  justify-content: space-between;
  flex-grow: 0;
  height: 50px;
  line-height: 50px;
  padding-left: 30px;
  padding-right: 20px;
  color: #d4d4d4;


  .path {
    pointer-events: none;
    font-size: 14pt;
  }

  .content {
    flex-grow: 1;
  }

}
</style>
