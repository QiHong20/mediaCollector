<template>
  <el-dialog
      :append-to-body="true"
      :modal-append-to-body="true"
      :visible="visible"
      :close-on-click-modal="false"
      :title="'批量修改影片名称'"
      :width="isSmallScreen?'95%':'80%'"
      @update:visible="updateVisible"
  >
    <div v-loading="!inited" style="height: 400px;overflow-y: auto">
      <el-form ref="form" label-width="80px">
        <el-form-item>
          <el-button type="primary" size="mini" @click="addFilter(1)">简单替换</el-button>
          <el-button type="primary" size="mini" @click="addFilter(2)">正则替换</el-button>
          <el-button type="primary" size="mini" @click="addFilter(3)">添加前缀</el-button>
          <el-button type="primary" size="mini" @click="addFilter(4)">添加后缀</el-button>
          <el-button type="primary" size="mini">添加排序</el-button>
          <el-button type="primary" size="mini">添加高级排序</el-button>
        </el-form-item>
      </el-form>
      <template v-for="(filter,index) in filters">
        <div :key="index" v-if="filter.type===1||filter.type===2">
          <span v-if="filter.type===1">简单替换</span>
          <span v-if="filter.type===2">正则替换</span>

          <el-form :inline="true" :key="index">
            <el-form-item>
              <el-input size="mini" v-model="filter.from" placeholder=""></el-input>
            </el-form-item>
            <el-form-item label="替换为">
              <el-input v-model="filter.to" size="mini" placeholder=""></el-input>
            </el-form-item>
            <el-button type="primary" size="mini" @click="delFilter(index)">删除</el-button>
          </el-form>
        </div>
        <div :key="index" v-else-if="filter.type===3||filter.type===4">
          <span v-if="filter.type===3">添加前缀</span>
          <span v-if="filter.type===4">添加后缀</span>

          <el-form :inline="true" :key="index">
            <el-form-item label="添加">
              <el-input v-model="filter.add" size="mini"></el-input>
            </el-form-item>
            <el-button type="primary" size="mini" @click="delFilter(index)">删除</el-button>
          </el-form>
        </div>
      </template>
      <div>
        <div class="rename-box">

          <div class="source-box">
            <draggable
                class="list-group"
                v-model="dataList"
                v-bind="dragOptions"
                @start="drag = true"
                @end="drag = false">
              <transition-group type="transition" :name="!drag ? 'flip-list' : null">
                <li
                    class="list-group-item"
                    v-for="element in dataList"
                    :key="element.id"
                >
                  <div v-show="!element.edit" class="text title"> {{ element.title }}
                    <el-button size="mini" @click="element.edit=true" icon="el-icon-edit" circle></el-button>
                  </div>
                  <div v-show="element.edit" class="text title">
                    <el-input size="mini" v-model="element.title">
                      <el-button slot="append" icon="el-icon-check" @click="element.edit=false"></el-button>
                    </el-input>
                  </div>
                </li>
              </transition-group>
            </draggable>
          </div>
          <div class="dest-box">
            <li
                class="list-group-item"
                v-for="element in destList"
                :key="element.id"
            >
              <div v-show="!element.edit" class="text title" v-if="element.title"> {{ element.title }}
              </div>
              <div v-show="!element.edit" class="text title" v-else>文件名为空
              </div>

            </li>
          </div>
        </div>
      </div>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="updateVisible(false)">取消</el-button>
      <el-button type="primary" @click="save" :loading="saveLoading">保存修改</el-button>
    </span>
  </el-dialog>
</template>

<script>
import {DEFAULT_MOVIE_DETAIL} from "@/utils/FunUtils";
import draggable from 'vuedraggable'
import Vue from "vue";

export default {
  name: 'BatchRename',
  components: {draggable},
  props: {
    // 弹窗是否打开
    visible: Boolean,
    libraryId: Number,
    type: Number,
    // 修改回显的数据
    entityList: Array,
  },
  data() {
    return {
      drag: false,
      inited: false,
      dataList: [],
      saveLoading: false,
      filters: [],
      movieInfo: Object.assign({}, DEFAULT_MOVIE_DETAIL),
    };
  },
  computed: {
    isSmallScreen() {
      return this.$store.state.screen.isSmallScreen;
    },
    dragOptions() {
      return {
        animation: 200,
        group: "description",
        disabled: this.dataList.filter(v => v.edit).length > 0,
        ghostClass: "ghost"
      };
    },
    destList() {
      return this.dataList.map(v => Object.assign({}, v)).map(v => {
        for (let filter of this.filters) {
          // console.log("filter", filter);
          v.title = filter.filter(v.title);
        }
        v.title = v.title.trim();
        return v;
      })
    },

  },
  watch: {
    entityList(val) {
      this.dataList.splice(0, 99999);
      val.forEach(v => {
        let vv = JSON.parse(JSON.stringify(v))
        Vue.set(vv, "edit", false);
        this.dataList.push(vv)
      });
    },
    visible() {
      if (this.visible) {
        this.init();
      }
    },
  },
  created() {
  },
  mounted() {

    this.dataList.splice(0, 99999);
    this.entityList.forEach(v => {
      let vv = JSON.parse(JSON.stringify(v))
      Vue.set(vv, "edit", false);
      this.dataList.push(vv)
    });
    this.init();
  },
  methods: {
    delFilter(index) {
      this.filters.splice(index, 1);
    },
    /**
     *
     *
     * @param type 过滤器类型
     */
    addFilter(type) {
      switch (type) {
        case 1: //简单替换
        case 2: //正则替换
          this.filters.push(Object.assign({type}, {
            from: "", to: "",
            filter(title) {
              if (this.type === 1) {//普通替换
                if (!this.from) {
                  return title;
                }
                return title.replaceAll(this.from, this.to);
              }
              if (this.type === 2) {//正则
                if (!this.from) {
                  return title;
                }
                try {
                  return title.replaceAll(new RegExp(this.from, 'g'), this.to);
                } catch (e) {
                  return title;
                }
              }
            },
          }))
          break;
        case 3://添加前缀
          this.filters.push(Object.assign({type}, {
            add: "",
            filter(title) {
              return this.add + title;
            },
          }))
          break;
        case 4://添加后缀

          this.filters.push(Object.assign({type}, {
            add: "",
            filter(title) {
              return title + this.add;
            },
          }))
          console.log("添加后缀", this.filters)
          break;
      }
    },
    findDuplicates(array) {
      let set = new Set();
      let duplicates = [];

      for (let i = 0; i < array.length; i++) {
        let item = array[i];

        if (set.has(item)) {
          duplicates.push(item);
        } else {
          set.add(item);
        }
      }

      return duplicates;
    },
    async save() {
      try {
        this.saveLoading = true
        //校验
        let findDuplicates = this.findDuplicates(this.destList.map(v => v.title));
        if (findDuplicates.length > 0) {
          this.$message.error("存在重复文件名:" + findDuplicates.join(","));
          return;
        }

        let res = await this.$http.post("/batch/rename", {
          libraryId: this.libraryId,
          type: this.type,
          data: this.destList.map(v => {
            return {
              id: v.id,
              title: v.title
            }
          }),
        })
        console.debug(res);
        this.$emit("done");
        this.updateVisible(false);
      } finally {
        this.saveLoading = false
      }


    },
    async init() {
      this.inited = false
      this.filters.splice(0, 99999);
      this.inited = true;
    },
    updateVisible(value) {
      this.$emit("update:visible", value);
    },


  }
}
</script>

<style lang="scss" scoped>

.rename-box {
  list-style-type: none;
  display: flex;
  flex-direction: row;

  .source-box {
    flex-grow: 1;
  }

  .dest-box {
    flex-grow: 1;
  }

  .title {
    height: 40px;
    line-height: 40px;
    border-bottom: 1px #fff dashed;
  }

}


.button {
  margin-top: 35px;
}

.flip-list-move {
  transition: transform 0.5s;
}

.no-move {
  transition: transform 0s;
}

.ghost {
  opacity: 0.5;
  background: #c8ebfb;
}

.list-group {
  min-height: 20px;

}

.list-group-item {
  position: relative;
  cursor: move;
}

.list-group-item i {
  cursor: pointer;
}


</style>
