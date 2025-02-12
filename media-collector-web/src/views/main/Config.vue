<template>
  <el-container class="application" ref="container">
    <div :class="{'is-small-screen':isSmallScreen}" class="application-header">
      <el-button size="medium" type="text" icon="el-icon-s-fold" @click="isCollapse=!isCollapse"
                 style="font-size: 18pt">
      </el-button>
      <el-button icon="el-icon-house" style="background: #33333300;border: none; margin-left: auto" @click="showIndexPage"
                 circle></el-button>

    </div>
    <el-container class="application-content" :class="{'is-small-screen':isSmallScreen}">
      <el-drawer
          :visible.sync="drawerShow"
          direction="ltr"
          size="50%"
          :show-close="false"
          :before-close="closeDrawer"
      >
        <div style="height: 100%;overflow-x: hidden" class="media-collector-drawer">
          <el-menu id="config-list"
                   class="el-menu-vertical"
                   @select="selectSection"
                   v-model="configSection"
                   :collapse="isCollapse">
            <el-menu-item :index="item" :key="item" v-for="item in sectionOption">
              <template slot="title">
                <span class="title">{{ item }}</span>
              </template>
            </el-menu-item>
          </el-menu>
        </div>
      </el-drawer>
      <div class="main-drawer" v-show="!isSmallScreen">
        <el-menu id="config-list" class="el-menu-vertical" @select="selectSection" v-model="configSection"
                 style="overflow-y: auto;height:100%"
                 :collapse="isCollapse">
          <el-menu-item :index="item" :key="item" v-for="item in sectionOption">
            <div v-show="isCollapse" class="title">{{ item }}</div>
            <template slot="title">
              <span class="title">{{ item }}</span>
            </template>
          </el-menu-item>
        </el-menu>
      </div>

      <el-container>
        <el-main id="main" :class="{'is-small-screen':isSmallScreen}">
          <keep-alive>
            <router-view v-if="$route.meta.keepAlive"></router-view>
          </keep-alive>
          <router-view v-if="!$route.meta.keepAlive"></router-view>
        </el-main>
      </el-container>
    </el-container>
    <login :visible="loginVisible"></login>
  </el-container>

</template>

<script>

import Login from './Login'

import {debounce} from 'throttle-debounce';
import LibraryMenuItem from "@/views/main/library/LibraryMenuItem.vue";

export default {
  name: 'landing-page',
  components: {LibraryMenuItem, Login,},
  data() {
    return {
      libraryList: [],
      libraryId: null,
      configSection: null,
      isCollapse: false,
      matchMovieDialog: false,
      matchMovieId: null,
      matchMovieList: [],
      matchMovieTitle: null,
      matchMovieScraperType: null,
      sectionOption: [
        "常规",
        "库管理",
        "监控",
        "代理",
        "刮削",
        "备份",
        "共享",
        "域名解析",
        // "测试"
      ],
      onResizeListener: debounce(300, () => {
        this.updateScreen();
      }, {atBegin: false})
    }
  },

  mounted() {
    this.init()
  },
  created() {
    window.addEventListener('resize', this.onResizeListener);
  },
  beforeDestroy() {
  },
  watch: {
    loginVisible() {
      if (!this.loginVisible) {
        this.init()
      }
    },

  },
  computed: {
    innerWidth() {
      return this.$store.state.screen.innerWidth;
    },
    innerHeight() {
      return this.$store.state.screen.innerHeight;
    },
    screenWidth() {
      return this.$store.state.screen.screenWidth;
    },

    realWidth() {
      return this.$store.state.screen.realWidth;
    },

    realHeight() {
      return this.$store.state.screen.realHeight;
    },

    loginVisible() {
      return !this.$store.state.user.token;
    },


    drawerShow() {
      return !this.isCollapse && this.isSmallScreen;
    },
    isSmallScreen() {
      return this.$store.state.screen.innerWidth < 768;
    },

    // 当前登录用户信息
    taskStatus() {
      return this.$store.state.websocket.taskStatus
    },


  },
  methods: {
    showIndexPage() {
      // this.$router.push({
      //   path: "/main",
      // });

      this.$router.back();
    },
    closeDrawer() {
      this.isCollapse = true
    },
    updateScreen() {
      this.$store.dispatch('screen/updateScreen');
    },
    formatProgress() {
      return "";
    },
    selectSection(configSection) {
      console.debug("selectSection", configSection)
      if (!configSection) {
        return;
      }
      this.configSection = configSection
      if (configSection === "常规") {
        this.$router.replace({
          path: "/config/index",
        });
      }
      if (configSection === "库管理") {
        this.$router.replace({
          path: "/config/library",
        });
      }
      if (configSection === "代理") {
        this.$router.replace({
          path: "/config/proxy",
        });
      }
      if (configSection === "监控") {
        this.$router.replace({
          path: "/config/report",
        });
      }
      if (configSection === "刮削") {
        this.$router.replace({
          path: "/config/scraper",
        });
      }
      if (configSection === "测试") {
        this.$router.replace({
          path: "/config/test",
        });
      }

      if (configSection === "备份") {
        this.$router.replace({
          path: "/config/baidu",
        });
      }
      if (configSection === "共享") {
        this.$router.replace({
          path: "/config/share",
        });
      }
      if (configSection === "域名解析") {
        this.$router.replace({
          path: "/config/ddns",
        });
      }


    },
    init() {
      if (this.loginVisible) {
        return;
      }
      // this.selectSection("常规");
      this.updateScreen();
    },
  }
}
</script>
