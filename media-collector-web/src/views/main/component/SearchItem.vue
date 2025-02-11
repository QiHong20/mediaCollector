<template>
  <div class="search-item" @click="handleSearchItemClick(item)" @contextmenu.prevent="contextMenu" :class="{selected:isSelected}">
    <div class="select-box">
      <i class="el-icon-circle-check select" :class="{selected:isSelected}" @click.stop="selectItem" v-if="showSelectIcon"></i>
    </div>

    <div class="search-item-cover">
      <template v-if="item.type===3">
        <movie-item :height-rate="150"
                    ref="item"
                    :key="item.id"
                    :movie="item"
                    :show-title="false"
                    :show-edit-btn="false"
                    :show-play-btn="false"
                    :poster-lazy="false"
                    :use-real-scale="false"
                    :show-second-desc="false"
                    :prevent-click-event="true"
                    :img-width="isSmallScreen?480:360"
                    :show-select-btn="false"
        />

      </template>
      <template v-else-if="item.type===4">
        <tv-item :tv="item"
                 :key="item.id"
                 ref="item"
                 :poster-lazy="false"
                 :height-rate="150"
                 :show-title="false"
                 :use-real-scale="false"
                 :show-second-desc="false"
                 :show-play-btn="false"
                 :show-select-btn="false"
                 :show-edit-btn="false"
        />
      </template>
      <template v-else-if="item.type===6">
        <cartoon-item :cartoon="item"
                      :key="item.id"
                      ref="item"
                      :use-real-scale="false"
                      :height-rate="150"
                      :show-title="false"
                      :show-play-btn="false"
                      :show-select-btn="false"
                      :show-edit-btn="false"
        />
      </template>
      <template v-else>
        <cover-image
            :src="getCoverSrc(item)"
            class="poster"
            :height-rate="150"
            :text-placeholder-font-size="14"
            :text-placeholder="getItemTitlePlaceholder(item.title)"
        >

        </cover-image>
      </template>

    </div>
    <div class="search-item-content">
      <div class="search-item-title-box">
        <div class="search-item-title">{{ item.title }}
          <span v-if="item.sourceList.length>1"
                style="color: #ffa500">+{{
              item.sourceList.length
            }}</span>
        </div>
        <div class="search-item-remark">{{ item.remark }}</div>
      </div>
      <div class="search-item-operate-box" v-if="item.type===3||item.type===4||item.type===5||item.type===6">
        <!--中间区域播放按钮-->
        <i class="el-icon-video-play play operate-icon"></i>
        <!--        右边编辑按钮-->
        <!--        <i class="el-icon-setting setting operate-icon"  ></i>-->
      </div>
    </div>
    <el-dialog
        title="选择来源"
        class="search-select-source-box"
        :visible.sync="selectSourceDialog"
        :append-to-body="true"
        :modal-append-to-body="true"
        :width="isSmallScreen?'95%':'30%'">
      <div class="source-title-box source-item">
        <div class="source-item-cover">
          <cover-image
              :text-placeholder-font-size="12"
              :text-placeholder="getItemTitlePlaceholder(currentItem.title,1)"
              border-radius="5px"
              :heightRate="100"
          >

          </cover-image>
        </div>
        <div class="source-item-content">
          <div class="source-item-title">{{ currentItem.title }}</div>
          <div class="source-item-remark">{{ currentItem.remark }}</div>
        </div>
      </div>
      <div v-for="(source,index) in currentItem.sourceList"
           :key="index"
           class="source-item"
           @click="handleSearchItemClick(currentItem,index)">
        <!--            :src="`/api/resource/movie/${8075}/poster/byte?width=${320}${movieData.posterVersion!==1?'&version='+movieData.posterVersion:''}`"-->
        <div class="source-item-cover">
          <cover-image
              :src="getCoverSrc(source)"
              :text-placeholder-font-size="12"
              :text-placeholder="getItemTitlePlaceholder(source.libraryName,1)"
              border-radius="50%"
              :heightRate="100"
          >

          </cover-image>
        </div>
        <div class="source-item-content">
          <div class="source-item-title">{{ source.libraryName }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>

import CoverImage from "@/views/main/component/CoverImage.vue";
import MovieItem from "@/views/main/movie/MovieItem.vue";
import TvItem from "@/views/main/tv/TvItem.vue";
import CartoonItem from "@/views/main/cartoon/CartoonItem.vue";

export default {
  name: 'SearchItem',
  components: {CartoonItem, TvItem, MovieItem, CoverImage},
  props: {
    item: Object
  },
  data() {
    return {
      selectSourceDialog: false,
      currentItem: {
        sourceList: [],
        title: null,
        type: null,
        remark: null,
        remark2: null,
        posterVersion: null,
        queryProperty2Value: null,
        queryProperty2ValueName: null,
        queryProperty2: null
      },
    };
  },

  watch: {},
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    /**
     * 当前多选框类型
     */
    currMultipleType() {
      return this.$store.state.multipleSelectHeader.type;
    },
    showSelectIcon() {
      return (this.item.type === 3 || this.item.type === 6) && (!this.currMultipleType || this.item.libraryType === this.currMultipleType)
    },

    /**
     * 当前是否呗选中
     */
    isSelected() {
      return this.$store.state.multipleSelectHeader.type === this.item.libraryType && this.$store.state.multipleSelectHeader.selectedIdList.indexOf(this.item.id) >= 0;
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {

    contextMenu(e) {
      console.log("contextMenu", this.item)
      this.$refs.item.contextMenu(e)
    },
    selectItem() {
      console.log("this.selectItem")
      this.$refs.item.selectItem()
    },
    getItemTitlePlaceholder(title, min = 2) {
      if (!title) {
        return "";
      }
      if (title.length <= min) {
        return title;
      }
      return title.substr(0, min)
    },
    getCoverSrc(item) {
      if (item.type === 2) {
        return `/api/resource/collection/${item.id}/poster/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`
      } else if (item.type === 3) {
        return `/api/resource/movie/${item.id}/poster/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`
      }
      //电视剧
      else if (item.type === 4) {
        return `/api/resource/tv/${item.id}/poster/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`;
      }
      //电视剧集
      else if (item.type === 5) {
        return `/api/resource/tvEpisode/${item.id}/poster/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`;
      }
      //漫画
      else if (item.type === 6) {
        return `/api/resource/cartoon/${item.id}/cover/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`;
      }
      //演员
      else if (item.type === 9) {
        return `/api/resource/actor/${item.id}/thumb/byte?width=240${item.posterVersion !== 1 ? '&version=' + item.posterVersion : ''}`;

      }
      return ''
    },
    async handleSearchItemClick(item, index = -1) {
      console.log("handleSearchItemClick", item)
      if (this.currMultipleType) {
        this.selectItem()
        return;
      }
      if (item.sourceList.length > 1 && index === -1) {
        this.selectSourceDialog = true;
        this.currentItem = item;
        this.$emit("doneHide");
        // this.$refs.searchDropdown.hide();
        return;
      }
      if (index === -1) {
        index = 0;
      }
      await this.$store.dispatch('app/selectLibrary',
          {
            libraryId: item.sourceList[index].libraryId,
            autoNav: false
          });

      this.selectSourceDialog = false;
      if (item.type === 2) {

        this.$router.push({
          path: "/main/collectionDetail",
          query: {
            collectionId: item.id
          }
        });
      } else if (item.type === 3) {
        this.$router.push({
          path: "/main/movieDetail",
          query: {
            movieId: item.id
          }
        });
      }
      //电视剧
      else if (item.type === 4) {
        this.$router.push({
          path: "/main/tvDetail",
          query: {
            tvId: item.id
          }
        });
      }
      //电视剧集
      else if (item.type === 5) {
        this.$router.push({
          path: "/main/tvEpisodeDetail",
          query: {
            tvEpisodeId: item.id
          }
        });
      }
      //漫画
      else if (item.type === 6) {
        this.$router.push({
          path: "/main/cartoonDetail",
          query: {
            cartoonId: item.id
          }
        });
      } else if (item.type === 9 || item.type === 1 || item.type === 7 || item.type === 8) {
        let path;
        switch (item.sourceList[index].type) {
          case 1:
            path = "/main/index";
            break;
          case 3:
            path = "/main/tv";
            break;
          case 2:
            path = "/main/cartoon";
            break;
        }
        this.$router.push({
          path,
          query: {
            queryProperty2Value: item.queryProperty2Value,
            queryProperty2ValueName: item.queryProperty2ValueName,
            queryProperty2: item.queryProperty2,
            pageType: 2
          }
        });

      }
      this.$emit("doneHide")
    },
  }
}
</script>

<style lang="scss">

</style>
