<template>
  <el-container style="" class="application" ref="container">
    <app-header></app-header>

    <el-container class="application-content" :class="{'is-small-screen':isSmallScreen}">
      <app-drawer></app-drawer>

      <el-container>
        <el-main id="main" :class="{'is-small-screen':isSmallScreen}" style="padding: 0;overflow: hidden">
          <keep-alive>
            <router-view v-if="$route.meta.keepAlive"></router-view>
          </keep-alive>
          <router-view v-if="!$route.meta.keepAlive"></router-view>
        </el-main>
      </el-container>
    </el-container>

    <login :visible="loginVisible"></login>
    <library-edit :visible.sync="libraryEditVisible" @done="libraryRefresh"></library-edit>

  </el-container>

</template>

<script>

import LibraryMenuItem from './library/LibraryMenuItem'
import LibraryEdit from './library/LibraryEdit'
import Login from './Login'

import {debounce} from 'throttle-debounce';
import AppHeader from "@/views/main/AppHeader.vue";
import AppDrawer from "@/views/main/AppDrawer.vue";

export default {
  name: 'landing-page',
  components: {AppDrawer, LibraryEdit, AppHeader, LibraryMenuItem, Login},
  data() {
    return {
      isCollapse: false,
      libraryEditVisible: false,
      onResizeListener: debounce(300, () => {
        this.updateScreen();
      }, {atBegin: false})
    }
  },
  beforeDestroy() {
    console.debug("卸载监听")
    this.$pageEvent.$off("refreshList", this.refreshListFun);
  },
  mounted() {
    console.debug("index mounted===================================")
    this.$pageEvent.$on("refreshList", this.refreshListFun)
    this.initLibraryList()
  },
  created() {
    window.addEventListener('resize', this.onResizeListener);
    document.onkeydown = (e) => {
      this.$playerEvent.$emit("keydown", e);
      this.$viewerEvent.$emit("keydown", e);
    };
    document.onwheel = (e) => {
      console.debug("wheel", this.$playerEvent, e)
      this.$playerEvent.$emit("wheel", e);
      this.$viewerEvent.$emit("wheel", e);
    };

    // 阻止整个页面的默认拖放行为
    document.ondragover = (e) => {
      console.debug("dragover", this.$playerEvent, e)
      this.$playerEvent.$emit("dragover", e);
      e.preventDefault();

    };

    document.ondrop = (e) => {
      console.debug("drop", this.$playerEvent, e)
      this.$playerEvent.$emit("drop", e);
      e.preventDefault();
    };
  },


  watch: {
    loginVisible() {
      if (!this.loginVisible) {
        this.initLibraryList()
      }
    },
  },
  computed: {
    loginVisible() {
      return !this.$store.state.user.token;
    },
    libraryList() {
      return this.$store.state.app.libraryList;
    },
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  methods: {
    libraryRefresh() {
      this.initLibraryList()
    },
    refreshListFun(item) {
      if (item.subEvent !== 'library') {
        return;
      }

      this.initLibraryList();
    },


    updateScreen() {
      this.$store.dispatch('screen/updateScreen');
    },

    async initLibraryList() {
      if (this.loginVisible) {
        return;
      }
      await this.$store.dispatch("app/init")
      // console.log("111111111111111111111111111111122", this.libraryList, this.libraryList.length);
      if (this.libraryList.length <= 0) {
        this.libraryEditVisible = true;
      }
      this.$store.commit("appSearch/clear");

      this.updateScreen();
    },
  }
}
</script>
<style lang="scss" scoped>


</style>

