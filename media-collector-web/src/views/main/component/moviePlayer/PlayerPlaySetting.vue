<template>
  <div class="setting-extend-box extend-box" @click.stop="">
    <span class="setting-title">播放设置</span>
    <div class="setting-item">
      <div class="setting-item-title">字幕</div>
      <div class="setting-item-v">
        <el-select v-model="config.subtitleId" size="mini" placeholder="请选择" @change="subtitleChange" style="width: 100px"
                   popper-class="subtitle-select" :popper-append-to-body="false" clearable>
          <el-option
              v-for="item in videoInfo.subtitleList" :key="item.id"
              :label="item.name"
              :value="item.id">
          </el-option>
        </el-select>
      </div>
    </div>
    <div class="setting-item">
      <div class="setting-item-title">倍速</div>
      <div class="setting-item-v">
        <el-select v-model="config.playRate" size="mini" placeholder="请选择" @change="playRateChange" style="width: 100px"
                   popper-class="subtitle-select" :popper-append-to-body="false">
          <el-option
              label="1x"
              :value="1">
          </el-option>
          <el-option
              label="1.5x"
              :value="1.5">
          </el-option>
          <el-option
              label="2x"
              :value="2">
          </el-option>
          <el-option
              label="3x"
              :value="3.0">
          </el-option>

        </el-select>
      </div>
    </div>
  </div>
</template>

<script>


export default {
  name: 'PlayerPlaySetting',
  components: {},
  props: {
    videoInfo: Object,
    config: Object
  },
  data() {
    return {}
  },

  computed: {},
  watch: {},
  mounted() {

  },
  beforeDestroy() {

  },
  created() {

  },
  methods: {
    subtitleChange() {
      this.changeSetting()
      // this.$playerEvent.$emit("control", {a: 1, b: 2, c: 3})
      this.$playerEvent.$emit("selectSubtitle", {subtitleId: this.config.subtitleId});
    },
    playRateChange() {
      this.changeSetting()
      this.$playerEvent.$emit("selectPlayRate", {playRate: this.config.playRate});
    },

    changeSetting() {
      this.$emit('update:config', this.config);
    },
  }
}
</script>

<style lang="scss">


</style>
