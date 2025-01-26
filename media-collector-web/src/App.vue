<template>
  <div id="app">
    <!--    <keep-alive>-->
    <!--      <router-view v-if="$route.meta.keepAlive"></router-view>-->
    <!--    </keep-alive>-->
    <!--    <router-view v-if="!$route.meta.keepAlive"></router-view>-->

    <div class="background" :class="{
      active:backgroundRendered,
    inactive:!backgroundRendered,
    brown:background==='brown',
    default:background==='default'}">
      <div class="background-img" style="width: 100%;height: 100%">
        <cover-image
            style="height: 100%;"
            :src="backgroundSrcTemp?`${backgroundSrcTemp}${backgroundSrcTemp.indexOf('?')>=0?'&':'?'}width=1080&quality=0.1`:null"
            :fullMode="true"
            :lazy="false"
            @rendered="backgroundRendered=true"></cover-image>
      </div>
      <!--      <div class="background-mask" ></div>-->
    </div>

    <router-view/>
    <movie-player/>
    <cartoon-viewer/>
    <movie-match/>
    <tv-match/>
    <movie-edit/>
    <actor-edit/>
    <tv-episode-edit/>
    <entity-bind-collection/>
    <movie-file-info/>
    <cartoon-edit/>
    <cartoon-file-info/>
    <tv-edit/>
    <collection-edit/>
  </div>
</template>

<script>

import CartoonViewer from "@/views/main/component/cartoonViewer/CartoonViewer";
import CoverImage from "@/views/main/component/CoverImage";
import MoviePlayer from "@/views/main/component/moviePlayer/MoviePlayer";
import MovieMatch from "@/views/main/movie/MovieMatch.vue";
import MovieEdit from "@/views/main/movie/MovieEdit.vue";
import ActorEdit from "@/views/main/movie/ActorEdit.vue";
import MovieFileInfo from "@/views/main/movie/MovieFileInfo.vue";
import CartoonEdit from "@/views/main/cartoon/CartoonEdit.vue";
import CartoonFileInfo from "@/views/main/cartoon/CartoonFileInfo.vue";
import TvEdit from "@/views/main/tv/TvEdit.vue";
import CollectionEdit from "@/views/main/collection/CollectionEdit.vue";
import TvMatch from "@/views/main/tv/TvMatch.vue";
import EntityBindCollection from "@/views/main/component/EntityBindCollection.vue";
import TvEpisodeEdit from "@/views/main/movie/TvEpisodeEdit.vue";

export default {
  name: 'App',
  components: {
    TvEpisodeEdit,
    EntityBindCollection,
    TvMatch,
    CollectionEdit,
    TvEdit,
    CartoonFileInfo,
    CartoonEdit,
    MovieFileInfo, MovieEdit, MovieMatch,
    CartoonViewer,
    ActorEdit,
    CoverImage,
    MoviePlayer
  },
  data() {
    return {
      backgroundRendered: false,
      backgroundSrcTemp: null,
    }
  },
  computed: {
    backgroundSrc() {
      console.debug("修改背景", this.$store.state.background.backgroundSrc)
      return this.$store.state.background.backgroundSrc;
    },
    screenWidth() {
      return this.$store.state.screen.screenWidth;
    },
    screenHeight() {
      return this.$store.state.screen.screenHeight;
    },
    background() {
      return this.$store.state.style.background;
    },
  },
  watch: {
    $route() {
      if (this.$route.path === '/main/index'
          || this.$route.path === '/main/cartoon'
          || this.$route.path === '/main/tv'
          || this.$route.path === '/main/profile'
          || this.$route.path === '/main/search') {
        this.$store.dispatch("background/changeBackground");
      }
    },
    backgroundSrc() {
      if (!this.backgroundSrc) {
        this.backgroundRendered = false
        this.backgroundSrcTemp = "";
      } else if (!this.backgroundSrcTemp) {
        this.backgroundSrcTemp = this.backgroundSrc;
      } else {
        this.backgroundRendered = false
        setTimeout(() => {
          if ((this.$route.path === '/main/index' || this.$route.path === '/main/cartoon' || this.$route.path === '/main/tv')) {
            return
          }
          this.backgroundSrcTemp = this.backgroundSrc;
        }, 600)
      }
    },
  },

}
</script>
<style lang="scss">
@import '@/styles/Var.scss';

.background {
  position: absolute;
  top: 0;
  bottom: 0;
  right: 0;
  left: 0;
  pointer-events: none;
  //background: rgb(52, 52, 52);
  &.default {
    background: $background-img-default;
  }

  &.brown {
    background: $background-img-brown;
  }

  z-index: -99;

  .background-img {
    transition: opacity 0.3s ease-in-out 0.3s;
  }


  &.active {
    .background-img {
      opacity: 0.15;
    }
  }

  &.inactive {
    .background-img {
      opacity: 0.0;
    }

  }
}

</style>
