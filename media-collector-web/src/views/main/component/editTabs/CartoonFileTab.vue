<template>

  <div v-loading="!inited" style="height: 400px;overflow-y: auto">
    <div style="font-size: 15pt">文件</div>
    <div v-for="item in fileList" :key="item.id">
      <div class="type-name">
        {{ item.typeName }}:
      </div>
      <div class="file-box">
        <div class="file-title"> {{ item.fileName }}</div>
      </div>
    </div>
    <el-dialog
        :visible.sync="previewImageVisible"
        :show-close="true"
        :width="isSmallScreen?'95%':'70%'">
      <cover-image :key="current.id"
                   :src="current.url"
                   :lazy="false"/>
    </el-dialog>
  </div>
</template>

<script>

import CoverImage from "../CoverImage"

export default {
  name: 'CartoonFileTab',
  components: {CoverImage},
  props: {
    cartoonId: Number,
    fileList: Array,
  },
  data() {
    return {
      inited: true,
      current: {},
      previewImageVisible: false

    };
  },

  watch: {},
  created() {
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  mounted() {
  },
  methods: {
    previewImage(file) {
      this.current = Object.assign(this.current, file);
      this.previewImageVisible = true;
    },
  }
}
</script>

<style lang="scss" scoped>
.type-name {

}

.file-box {
  display: flex;

  .file-title {
    flex: 1;
  }
}

</style>
