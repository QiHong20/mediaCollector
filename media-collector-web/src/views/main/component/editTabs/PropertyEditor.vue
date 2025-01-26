<template>
  <div v-loading="!inited">
    <div>{{ propertyName }}</div>
    <div>
      <el-tag
          :key="property"
          v-for="(property,index) in properties"
          closable
          :disable-transitions="false"
          @close="propertyDelete(index)">
        {{ property }}
      </el-tag>
      <el-autocomplete
          class="input-new-tag"
          v-if="propertyInputVisible"
          v-model="propertyInput"
          ref="savePropertyInput"
          :fetch-suggestions="queryProperty"
          size="small"
          @select="addProperty"
          @keyup.enter.native="addProperty"
      >
      </el-autocomplete>
      <el-button v-if="propertyInputVisible" class="button-new-tag" size="small" @click="addProperty">确认</el-button>
      <el-button v-if="propertyInputVisible" class="button-new-tag" size="small" @click="propertyInputVisible=false">
        取消
      </el-button>
      <el-button v-if="!propertyInputVisible" class="button-new-tag" size="small" @click="showPropertyInput">
        添加{{ this.propertyName }}
      </el-button>
    </div>
  </div>
</template>

<script>


import {debounce} from "throttle-debounce";

export default {
  name: 'PropertyEditor',
  components: {},
  props: {
    value: Array,
    propertyUrl: String,
    propertyName: String,
    propertyKey: String,
    queryExtraProperty: {
      type: Object,
      default: () => {
        return {};
      },

    },
  },
  data() {
    return {
      inited: false,
      saveLoading: false,
      properties: [].concat(this.value),
      tagOptions: [],
      propertyInput: null,
      propertyInputVisible: false,
      addProperty: debounce(10, () => {
        this.selectProperty();
      }, {atBegin: false}),
    };
  },

  watch: {
    value(val) {
      this.properties = val;
      // this.$emit("update:value", val);
    },
  },
  created() {
  },
  mounted() {
    this.init();
  },
  methods: {
    notifyPropertyChange() {
      console.debug("notifyPropertyChange", this.properties)
      this.$emit("update:value", this.properties);
      this.$emit("change", this.properties);
      console.debug("notifyPropertyChange22", this.properties)
    },
    async queryProperty(queryString, cb) {
      let data = {limit: 10};
      data[this.propertyKey] = queryString
      Object.assign(data, this.queryExtraProperty)
      let res = await this.$http.post(this.propertyUrl, data)
      if (res.data.data) {
        cb(res.data.data.map(v => {
          return {value: v.itemLabel}
        }));

      } else {
        cb(res.data.map(v => {
          return {value: v.itemLabel}
        }));

      }

    },

    showPropertyInput() {
      this.propertyInputVisible = true;
      this.$nextTick(() => {
        this.$refs.savePropertyInput.$refs.input.focus();
      });
    },
    propertyDelete(index) {
      this.properties.splice(index, 1)
      this.notifyPropertyChange()
    },
    selectProperty() {
      let inputValue = this.propertyInput;
      if (inputValue) {
        this.properties.push(inputValue);
      }
      this.propertyInputVisible = false;
      this.propertyInput = null;

      this.notifyPropertyChange()
    },

    async getPropertyOptions() {
      let result = await this.$http.post(this.propertyUrl, Object.assign({}, this.queryExtraProperty))
      if (result.data.length) {
        this.propertyOptions = result.data;
      } else if (result.data.data.length) {
        this.propertyOptions = result.data.data;
      }

    },
    async init() {
      this.inited = false
      this.inited = true;
    },
  }
}
</script>

<style lang="scss" scoped>

</style>
