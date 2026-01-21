<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :title="'选择文件'"
      :width="isSmallScreen?'95%':'70%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: scroll">
      <!-- 选择     -->
      <div style="display: flex;flex-direction: column">
        <el-row>
          <div style="display: flex;flex-direction: row;column-gap: 15px">
            <div style="padding: 15px;" class="download-icon">BT</div>
            <div style="display: flex;flex-direction: column;justify-content: space-between">
              <div style="font-size: 18pt">{{ downloadTaskInfo.name }}</div>
              <div style="color:#8a8a8a">{{ byteAmountToPretty(downloadTaskInfo.totalSize) }}</div>
            </div>
          </div>
        </el-row>
        <el-row style="margin-top: 15px">
          <el-tree
              :data="fileData"
              show-checkbox
              node-key="id"
              :default-checked-keys="defaultCheckedKeys"
              default-expand-all
              @check-change="checkChange"
              :props="defaultProps">
             <span class="custom-tree-node" style="width: 100%" slot-scope="{ node, data }">
               <div style="display: flex;flex-direction: row;justify-content: space-between">
                  <span>{{ data.path }}</span>
                  <span v-if="data.isFile">{{ byteAmountToPretty(data.fileSize) }}</span>
                </div>
              </span>
          </el-tree>
        </el-row>
      </div>

    </div>

    <span slot="footer" class="dialog-footer">
    <el-button @click="updateVisible(false)">取消</el-button>
    <el-button type="primary" @click="save">确定</el-button>
  </span>
  </el-dialog>
</template>

<script>

import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'FileSelect',
  components: {},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    fileData: Array,
    downloadTaskInfo: Object,
    defaultCheckedKeys: Array

  },
  data() {
    return {
      filePath: null,
      inited: false,
      checkedFile: [],
      parentFilePath: null,
      currRoot: null,
      defaultProps: {
        children: 'children',
        label: 'path'
      }
    }
  },

  watch: {
    visible() {
      if (this.visible) {
        this.checkedFile = this.defaultCheckedKeys.map(v => v)
        this.init();
      }
    },
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
  },
  created() {
  },
  mounted() {
  },
  methods: {
    byteAmountToPretty,
    save() {
      this.$emit("done", this.checkedFile);
      this.updateVisible(false);
    },
    checkChange(item, isChecked) {
      if (!item.isFile) {
        return;
      }
      if (isChecked) {
        let indexOf = this.checkedFile.indexOf(item.id)
        if (indexOf < 0) {
          this.checkedFile.push(item.id);
        }
      } else {
        let splice = this.checkedFile.indexOf(item.id)
        if (splice >= 0) {
          this.checkedFile.splice(splice, 1);
        }
      }
    },
    async init() {
      this.inited = false

      this.inited = true
    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },


  }
}
</script>

<style lang="scss" scoped>

@function dp($_dp) {
  @return (calc(72 / 160)) * $_dp + pt;
}

.directory {
  min-height: dp(40);
  padding: 5px;
  cursor: pointer;

  &:hover {
    background: #dedede;
  }

  &.active {
    background: #dedede;
  }
}

</style>
