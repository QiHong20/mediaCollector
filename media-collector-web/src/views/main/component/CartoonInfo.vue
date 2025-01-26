<template>
  <div class="info-p-box">
    <el-col :xs="isSmallScreen?24:12" :sm="8" :md="6" :lg="4" :xl="4">
      <div style="width: 100%" v-if="cartoonDetail.id" v-loading="!inited">
        <cartoon-item :show-edit-btn="false"
                      :show-select-btn="false"
                      :cartoon="cartoonDetail"
                      :key="cartoonDetail.id"
                      :show-play-btn="!isTouchMode"
                      :img-width="isSmallScreen?480:360"
                      :resize-cover-image-width="600"
                      :show-title="false"
                      ref="cartoon"></cartoon-item>

      </div>
    </el-col>
    <div class="info-box" :class="{isSmallScreen:isSmallScreen}">
      <div class="title-line">
        <div class="info-column title">{{ cartoonDetail.title }}</div>
      </div>

      <div class="info-column info-operate-box">
        <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="播放" placement="bottom"
                    v-if="showPlayBtn">
          <el-button :size="tagSize" @click.stop="play">播放</el-button>
        </el-tooltip>
        <template v-if="cartoonDetail.viewed===1">
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为未观看"
                      placement="bottom">

            <el-button :size="tagSize" icon="el-icon-success" @click.stop="unViewedCartoon"></el-button>

          </el-tooltip>
        </template>
        <template v-else>
          <el-tooltip :disabled="isTouchMode" popper-class="tooltip-box" effect="dark" content="标记为已观看"
                      placement="bottom">
            <el-button :size="tagSize" icon="el-icon-circle-check" @click.stop="viewedCartoon"></el-button>
          </el-tooltip>
        </template>
        <el-tooltip v-if="!isTouchMode" popper-class="tooltip-box" effect="dark" content="编辑" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-edit" @click.stop="edit"></el-button>
        </el-tooltip>
        <el-tooltip v-if="!isTouchMode" popper-class="tooltip-box" effect="dark" content="更多" placement="bottom">
          <el-button :size="tagSize" icon="el-icon-more" @click.stop="more"></el-button>
        </el-tooltip>
        <div @click.stop="" class="user-rate-box">
          <el-rate v-model="cartoonDetail.userRate" :allow-half="true" @change="userRateHandle"></el-rate>
        </div>
      </div>
      <div class="info-column">收录时间:
        <el-tag type="info" :size="tagSize">{{ cartoonDetail.createTime }}</el-tag>
      </div>
      <div class="info-column" v-if="cartoonDetail.lastViewTime">上一次观看:
        <el-tag type="info" :size="tagSize">{{ cartoonDetail.lastViewTime }}</el-tag>
      </div>


      <div class="info-column" v-if="cartoonDetail.jmttId">JmttId:
        <el-tag type="info" :size="tagSize">{{ cartoonDetail.jmttId }}</el-tag>
      </div>
      <div class="info-column" v-if="cartoonDetail.nHentaiId">nHentaiId:
        <el-tag type="info" :size="tagSize"> {{ cartoonDetail.nHentaiId }}</el-tag>
      </div>

      <div class="info-column" v-if="cartoonDetail.authorList&&cartoonDetail.authorList.length>0">作者:
        <template v-for="item in cartoonDetail.authorList">
          <tag-box type="warning" query-path="/main/cartoon" :query-value="item.authorId" :query-name="item.name" query-type="author" :key="item.name" :tag="item.name" :is-nav="true"></tag-box>
        </template>
      </div>
      <div class="info-column" v-if="cartoonDetail.tagList&&cartoonDetail.tagList.length>0">标签:
        <template v-for="item in cartoonDetail.tagList">
          <tag-box query-path="/main/cartoon" :query-value="item.tagId" :query-name="item.tag" query-type="tag" :key="item.tag" :tag="item.tag" :is-nav="true"></tag-box>
        </template>
      </div>
      <div class="info-column" v-if="cartoonDetail.collections&&cartoonDetail.collections.length>0">合集:
        <template v-for="item in cartoonDetail.collections">
          <tag-box :type="'primary'" query-path="/main/cartoon" :query-value="item.collectionId" :query-name="item.name" query-type="collection" :key="item.name" :tag="item.name" :is-nav="true"></tag-box>
        </template>
      </div>
      <div class="info-column">文件目录:
        <span class="file-path">   {{ cartoonDetail.parentFilePath }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import CartoonItem from "../cartoon/CartoonItem"
import {DEFAULT_CARTOON_DETAIL} from "@/utils/FunUtils";
import TagBox from "@/views/main/component/TagBox.vue";

export default {
  name: 'CartoonInfo',
  components: {TagBox, CartoonItem},
  props: {
    data: Object,
    showPlayBtn: {
      type: Boolean,
      default: true
    }

  },
  data() {
    return {
      cartoonDetail: Object.assign({}, DEFAULT_CARTOON_DETAIL),
      inited: false,
    };
  },

  watch: {},
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen
    },
    isTouchMode() {
      return this.$store.state.screen.isTouchMode
    },
    tagSize() {
      return this.$store.state.screen.isTouchMode ? "mini" : "small"
    },
  },
  created() {
  },
  mounted() {
    this.cartoonDetail = Object.assign({}, DEFAULT_CARTOON_DETAIL, this.data)
    this.inited = true
  },
  methods: {
    isDestroyed() {
      return this._isDestroyed;
    },
    userRateHandle() {
      this.$http.post('/user/entity/rate', {
        libraryId: this.cartoonDetail.libraryId,
        entityId: this.cartoonDetail.id,
        rate: this.cartoonDetail.userRate
      })
    },
    play() {
      console.debug("playBtn pressed")
      this.$refs.cartoon.viewCartoon();
    },
    showCartoon(cartoonPage) {
      this.$refs.cartoon.viewCartoon(this.cartoonId, cartoonPage.uuid);
    },
    showChildCartoon(cartoon) {
      console.debug("showChildCartoon");
      this.$refs.cartoon.viewCartoon(cartoon.id);
    },
    viewedCartoon() {
      // 上报该漫画已看消息
      this.$refs.cartoon.viewedCartoon();
    },
    unViewedCartoon() {
      // 上报该漫画未看消息
      this.$refs.cartoon.unViewedCartoon();
    },
    edit() {
      this.$refs.cartoon.editCartoon();
    },
    more() {
      this.$refs.cartoon.contextMenu(this.cartoonDetail);
    },
  }
}
</script>

<style lang="scss" scoped>

</style>
