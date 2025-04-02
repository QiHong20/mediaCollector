<template>

  <div class="main-drawer" :isSmallScreen="isSmallScreen+''" :innerWidth="innerWidth">
    <el-drawer
        :visible.sync="drawerShow"
        direction="ltr"
        v-if="isSmallScreen"
        :show-close="false"
        size="50%"
        :before-close="closeDrawer"
    >
      <div style="height: 100%;overflow-x: hidden" class="media-collector-drawer">
        <el-menu id="library-list"
                 class="el-menu-vertical"
                 @select="selectLibrary"
                 :default-active="libraryId+''"
                 :collapse="false">
          <el-menu-item :index="library.id+''" v-for="library in libraryList" :key="library.id">
            <i class="icon-dianying iconfont library-icon" v-if="library.type===1" style="margin-right: 5px"></i>
            <i class="icon-album iconfont library-icon" v-if="library.type===2" style="margin-right: 5px"></i>
            <i class="icon-vip- iconfont library-icon" v-if="library.type===3" style="margin-right: 5px"></i>
            <template #title>
              <library-menu-item :library="library"></library-menu-item>
            </template>
          </el-menu-item>
        </el-menu>
      </div>
    </el-drawer>

    <el-menu id="library-list"
             v-if="!isSmallScreen"
             class="el-menu-vertical"
             @select="selectLibrary"
             :default-active="libraryId+''"
             style="overflow-y: auto;height:100%"
             :collapse="isCollapse">
      <el-menu-item :index="library.id+''" v-for="library in libraryList" :key="library.id">
        <i class="icon-dianying iconfont library-icon" v-if="library.type===1" style="margin-right: 5px"></i>
        <i class="icon-album iconfont library-icon" v-if="library.type===2" style="margin-right: 5px"></i>
        <i class="icon-vip- iconfont library-icon" v-if="library.type===3" style="margin-right: 5px"></i>
        <template #title>
          <library-menu-item :library="library"></library-menu-item>
        </template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script>

import LibraryMenuItem from './library/LibraryMenuItem'

export default {
  name: 'AppDrawer',
  components: {LibraryMenuItem},
  data() {
    return {}
  },
  beforeDestroy() {
  },
  mounted() {

  },
  created() {

  },


  watch: {},
  computed: {
    isCollapse: {
      get() {
        return this.$store.state.app.isCollapse;
      },
      set(v) {
        console.debug("AppDrawer isCollapse==========drawerToggle", v)
        this.$store.commit("app/drawerToggle");
      }
    },
    drawerShow() {
      return !this.isCollapse;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },

    libraryId() {
      return this.$store.state.app.libraryId;
    },
    libraryList() {
      return this.$store.state.app.libraryList
    },

  },
  methods: {

    closeDrawer() {
      this.isCollapse = true
    },
    selectLibrary(libraryId) {
      console.log("from Index", libraryId)
      this.$store.dispatch('app/selectLibrary', {libraryId: parseInt(libraryId)});
      if (this.isSmallScreen) {
        this.closeDrawer();
      }
    },

  }
}
</script>
<style lang="scss" scoped>


</style>

