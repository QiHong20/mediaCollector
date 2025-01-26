<template>
  <div class="library-item" @contextmenu.prevent="libraryContextMenu(library)">
    <div class="library-item-title-box">
      <span class="library-name">{{ library.name }}</span>
    </div>
    <div class="library-item-setting-box">
      <i class="el-icon-more " @click.stop="libraryContextMenu"></i>
    </div>
    <library-edit :visible.sync="libraryEditDialog" :library-id="library.id"></library-edit>
  </div>
</template>

<script>

import LibraryEdit from './LibraryEdit'

export default {
  name: 'library-menu-item',
  components: {LibraryEdit},
  props: {
    library: Object
  },
  data() {
    return {
      libraryEditDialog: false,
    }
  },

  mounted() {
  },
  methods: {
    libraryContextMenu() {
      this.$contextmenu({
        items: [
          {
            label: "扫描库",
            divided: false,
            onClick: () => {
              this.$http.post("/library/scan/" + this.library.id);
            }
          },

          {
            label: "管理库",
            divided: false,
            children: [
              {
                label: "编辑",
                onClick: () => {
                  this.libraryEditDialog = true
                }
              },
              {
                label: "清理重复影片",
                onClick: () => {

                  this.$router.push({
                    path: "/main/clearRepeatMovie",
                    query: {
                      libraryId: this.library.id
                    }
                  })
                }
              },
              {
                label: "刷新元数据",
                onClick: () => {
// TODO
                }
              },
              {
                label: "删除",
                onClick: () => {
// TODO
                }
              },
            ]
          },
          {
            label: "获取信息",
            divided: false,
            onClick: () => {
              this.movieFileInfoDialog = true
            }
          },
        ],
        event, // 鼠标事件信息
        customClass: "library-menu-contextmenu", // 自定义菜单 class
        zIndex: 3, // 菜单样式 z-index
        minWidth: 20 // 主菜单最小宽度
      });
      return false;
    },

  }
}

</script>

<style lang="scss">

</style>
