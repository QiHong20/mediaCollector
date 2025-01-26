<template>
  <div class="entity-jump-container">
    <div class="jump-item" :class="{disabled:index===0}" @click="previous">
      <i class="el-icon-arrow-left"></i>
    </div>
    <div class="jump-item">

      <el-dropdown trigger="click" class="jump-dropdown" placement="bottom-start">
      <span class="el-dropdown-link">
        <i class="el-icon-menu"></i>
      </span>
        <el-dropdown-menu slot="dropdown">
          <template v-for="(item,itemIndex) in jumpList">
            <el-dropdown-item class="jump-item-box" :key="item.title" @click.native="item.clickHandle">
              <div class="jump-entity-box" :class="{selected:index===itemIndex}">
                <div class="jump-entity-title">{{ item.title }}</div>
                <div class="jump-entity-select-icon" v-if="index===itemIndex"><i class="el-icon-check"></i>
                </div>
              </div>
            </el-dropdown-item>
          </template>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
    <div class="jump-item" :class="{disabled:index===jumpList.length-1}" @click="next">
      <i class="el-icon-arrow-right"></i>
    </div>
  </div>
</template>

<script>

import CoverImage from "@/views/main/component/CoverImage.vue";

export default {
  name: 'EntityJump',
  components: {CoverImage},
  props: {
    /**
     * 跳转列表[{title,clickHandle}]
     */
    jumpList: Array,
    index: Number
  },
  data() {
    return {};
  },

  watch: {},
  computed: {},
  created() {
  },
  mounted() {
  },
  methods: {
    previous() {
      if (this.index === 0) {
        return;
      }
      console.log(this.jumpList[this.index - 1]);
      this.jumpList[this.index - 1].clickHandle()
    },
    next() {
      if (this.index === this.jumpList.length - 1) {
        return;
      }
      console.log(this.jumpList[this.index - 1]);
      this.jumpList[this.index + 1].clickHandle()
    },
  }
}
</script>

<style lang="scss">
.entity-jump-container {
  display: flex;
  flex-direction: row;

  .jump-item {
    padding-right: 5px;
    padding-left: 5px;
    cursor: pointer;

    &.disabled {
      pointer-events: none;
      cursor: none;
      color: #a2a2a2;
    }
  }

}

.jump-item-box {
  padding: 0;

  .jump-entity-box {
    display: flex;
    width: 150px;
    flex-direction: row;
    padding: 0 20px;

    &:hover, &.selected {
      background: #595959;
      color: #fffdef;
    }

    .jump-entity-title {
      flex-grow: 1;
      flex-shrink: 0;
    }

    .jump-entity-select-icon {
      flex-grow: 0;
      flex-shrink: 0;
    }
  }
}

</style>
