<template>
  <div class="actor-detail">
    <el-row :gutter="isSmallScreen?2:5">
      <!--          <el-col :xs="isSmallScreen?24:24" :sm="24" :md="8" :lg="8" :xl="8">-->
      <!--            <cover-image-->
      <!--                v-if="showDetail"-->
      <!--                :lazy="false"-->
      <!--                :src="actor.thumbUrl?(actor.thumbUrl+'?width='+400):null">-->
      <!--            </cover-image>-->
      <!--          </el-col>-->
      <el-col :xs="isSmallScreen?24:24" :sm="24" :md="24" :lg="24" :xl="24">
        <div>
          姓名：{{ actor.name }}
        </div>
        <div v-if="showAlias(actor.alias)">
          别名：{{ showAlias(actor.alias) }}
        </div>
        <div v-if="actor.birthday">
          出生日期：{{ actor.birthday }}
        </div>

        <div v-if="actor.deathday">
          死亡日期：{{ actor.deathday }}
        </div>
        <div v-if="actor.placeOfBirth">
          出生地：{{ actor.placeOfBirth }}
        </div>
        <div v-if="actor.height">
          身高：{{ actor.height }}cm
        </div>
        <div v-if="actor.cup">
          罩杯：{{ actor.cup }}
        </div>
        <div v-if="actor.bust">
          胸围：{{ actor.bust }}cm
        </div>
        <div v-if="actor.waist">
          腰围：{{ actor.waist }}cm
        </div>
        <div v-if="actor.hips">
          臀围：{{ actor.hips }}cm
        </div>
        <div v-if="actor.hobby">
          爱好：{{ actor.hobby }}
        </div>
        <div v-if="actor.plot">
          介绍：{{ actor.plot }}
        </div>

      </el-col>
    </el-row>

  </div>
</template>

<script>
import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";

export default {
  name: 'actorDetail',
  props: {
    actor: Object,
  },
  data() {
    return {};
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

    this.movieDetail = Object.assign({}, DEFAULT_MOVIE_DETAIL, this.data)
    this.inited = true
  },
  methods: {
    showAlias(alias) {
      if (!alias) {
        return null;
      }
      let aliasArr = JSON.parse(alias);
      return aliasArr.join(",");
    },
    isDestroyed() {
      return this._isDestroyed;
    },

  }
}
</script>

<style lang="scss" scoped>
.actor-detail {
  max-height: 600px;
  overflow-y: scroll;
}
</style>
