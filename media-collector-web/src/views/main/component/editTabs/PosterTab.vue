<template>

  <div v-loading="!inited">
    <div style="font-size: 15pt">文件</div>
    <div v-for="item in fileList.filter(v=>v.filePath)" :key="item.id">
      <template v-if="item.typeName">
        {{ item.typeName }}:
      </template>
      <el-tag type="info" size="mini"> {{ item.filePath }}</el-tag>
    </div>
  </div>
</template>

<script>


export default {
  name: 'MovieEditFileTab',
  components: {},
  props: {
    fileList: Array,

  },
  data() {
    return {
      inited: false,
    };
  },

  watch: {},
  created() {
  },
  mounted() {
    this.inited = true
  },
  methods: {}
}
</script>

<style lang="scss" scoped>

</style>
