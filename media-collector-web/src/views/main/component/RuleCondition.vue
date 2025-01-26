<template>
  <div class="rule-condition">
    <template v-if="collectionRule.type===1">
      <el-select v-model="collectionRule.operator" @change="change" style="margin-right: 10px">
        <el-option
            v-for="item in operatorOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-button icon="el-icon-plus" circle @click="addCondition(2)"></el-button>
      <!--    {{ collectionRule.id }}{{ collectionRule.operator }}-->

      <el-button icon="el-icon-setting" @click="addCondition(1)">添加规则组</el-button>
      <el-button icon="el-icon-setting" @click="deleteCondition">删除规则组</el-button>
      <!--{{collectionRule.child}}-->
      <template v-for="(childRule,index) in collectionRule.child">
        <rule-condition :conditionOptions="conditionOptions"
                        :key="index"
                        :library-id="libraryId"
                        :value="childRule"
                        @del="removeCondition(index)"
                        @change="changeChild"/>
      </template>
    </template>
    <template v-else>

      <el-form :inline="true">
        <!--        字段-->
        <el-form-item>
          <el-select size="mini" v-model="collectionRule.condition.field" @change="changeField">
            <el-option
                v-for="item in conditionOptions"
                :key="item.field"
                :label="item.fieldName"
                :value="item.field">
            </el-option>
          </el-select>
        </el-form-item>
        <!--        运算-->
        <el-form-item>
          <el-select size="mini" v-model="collectionRule.condition.operator" @change="change">
            <el-option
                v-for="item in conditionOperatorOption"
                :key="item.value"
                :label="item.name"
                :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <!--        value-->
        <el-form-item>
          <el-date-picker
              v-model="collectionRule.condition.showValue"
              v-if="isDatePicker"
              type="daterange"
              size="mini"
              @change="changeTimeBetween"
              value-format="yyyy-MM-dd"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期">
          </el-date-picker>
          <template v-else-if="isFileSizeInput">

            <el-input size="mini"
                      v-model="fileSizeInput.value"
                      @input="changeFileSize"
                      style="width: 150px"
                      autocomplete="off">
              <template slot="append">
                <div style="width: 30px"></div>
                <el-select size="mini"
                           v-model="fileSizeInput.unit" @change="changeFileSize">
                  <el-option :key="'KB'" :label="'KB'" :value="'KB'"></el-option>
                  <el-option :key="'MB'" :label="'MB'" :value="'MB'"></el-option>
                  <el-option :key="'GB'" :label="'GB'" :value="'GB'"></el-option>
                </el-select>
              </template>

            </el-input>

          </template>

          <el-select v-else-if="isSelect"
                     size="mini"
                     v-model="collectionRule.condition.value" @change="change" placeholder="">
            <el-option
                v-for="item in selectOptions"
                :key="item.itemId"
                :label="item.itemLabel"
                :value="item.itemId">
            </el-option>
          </el-select>
          <el-input size="mini" v-else-if="isInput"
                    v-model="collectionRule.condition.value"
                    @change="change"
                    @input="change"
                    autocomplete="off"></el-input>
          <el-select v-model="collectionRule.condition.value"
                     placeholder="请选择"
                     v-else-if="isSelectBoolean">
            <el-option
                v-for="item in booleanOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
          <el-autocomplete
              v-else-if="isAutoComplete"
              v-model="collectionRule.condition.value"
              ref="savePropertyInput"
              @change="change"
              @input="change"
              :fetch-suggestions="queryProperty"
              size="small"
          />
        </el-form-item>
        <el-button icon="el-icon-minus" type="text" @click="deleteCondition"></el-button>
      </el-form>

    </template>

  </div>
</template>

<script>

const DEFAULT_COLLECTION_RULE = {
  type: 1,
  condition: {
    field: null,
    value: null,
    showValue: null,
    operator: null,
    operatorType: null,
    queryUrl: null,
    queryKey: null,
    selectUrl: null,
    selectKey: null,
  },
  operator: "and",
  child: []
}
export default {
  name: 'RuleCondition',
  components: {
    RuleCondition: this
  },
  props: {
    libraryId: Number,
    conditionOptions: Array,
    value: {
      type: Object,
      default: () => {
        return {
          operator: "and"
        }
      }
    }
  },
  data() {
    return {
      conditionOperatorOption: [],
      booleanOptions: [
        {value: 1, label: "是"}, {value: 1, label: "否"}
      ],
      currCondition: {
        field: null,
        value: null,
        operator: null,
        operatorType: null,
        queryKey: null,
        queryUrl: null,
        selectUrl: null,
        selectKey: null,
      },
      //当前规则
      collectionRule: Object.assign({}, JSON.parse(JSON.stringify(DEFAULT_COLLECTION_RULE)), JSON.parse(JSON.stringify(this.value))),
      operatorOptions: [{label: "符合以下所有条件", value: "and"}, {label: "符合以下任一条件", value: "or"}],
      selectOptions: [],
      fileSizeInput: {unit: "GB", value: ""}
    };
  },
  computed: {
    isDatePicker() {
      return this.collectionRule.condition.operator === 'between' && this.isShowValue(this.collectionRule.condition.operator)
    },
    isSelect() {
      return this.currCondition.selectUrl && this.isShowValue(this.collectionRule.condition.operator)
    },
    isInput() {
      return !this.currCondition.queryUrl && this.isShowValue(this.collectionRule.condition.operator)
    },
    isFileSizeInput() {
      return this.currCondition.operatorType === 'FileSize'
    },
    isSelectBoolean() {
      return this.currCondition.operatorType === 'Boolean'
    },
    isAutoComplete() {
      return this.currCondition.queryUrl && this.isShowValue(this.collectionRule.condition.operator)
    },
  },
  watch: {
    value(val) {
      this.collectionRule = Object.assign(this.collectionRule, JSON.parse(JSON.stringify(DEFAULT_COLLECTION_RULE)), val)
      console.log("this.collectionRule.condition instanceof String", this.collectionRule.condition instanceof String,);
      if (this.collectionRule.condition && (this.collectionRule.condition.value instanceof String) && this.collectionRule.condition.value.indexOf("||||") >= 0) {
        this.collectionRule.condition.showValue = this.collectionRule.condition.value.split("||||");
      }
    },
  },
  created() {

  },
  destroyed() {

  },
  mounted() {

    setTimeout(() => this.changeField(), 100)


  },
  methods: {
    initFieldValue() {
      if (
          this.collectionRule?.condition?.value
          && this.collectionRule?.condition?.operator === 'between'
          && (typeof (this.collectionRule?.condition?.value) === 'string')
          && this.collectionRule?.condition?.value.indexOf("||||") >= 0) {
        this.collectionRule.condition.showValue = this.collectionRule.condition.value.split("||||");
      }

      if (
          this.collectionRule?.condition?.value
          && this.collectionRule?.condition?.operatorType === 'FileSize'
          && (typeof (this.collectionRule?.condition?.value) === 'string')
      ) {
        this.fileSizeInput.value = this.collectionRule.condition.value.match(/\d+/g)[0]
        this.fileSizeInput.unit = this.collectionRule.condition.value.match(/\D+/g)[0]
        console.log("this.fileSizeInput", this.fileSizeInput);
      }
    },
    async init() {
      console.log("this.currCondition", this.currCondition);
      if (this.currCondition.selectUrl && !this.currCondition.selectKey) {
        let res = await this.$http.post(this.currCondition.selectUrl, {});
        console.log("res,", res.data);
        this.selectOptions = res.data;
      }
      this.initFieldValue();

    },
    isShowValue(operate) {
      if (operate === 'is_null') {
        return false;
      }
      if (operate === 'not_null') {

      }
      return true;
    },
    async queryProperty(queryString, cb) {
      let data = {limit: 10};
      data[this.currCondition.queryKey] = queryString
      Object.assign(data, {libraryId: this.libraryId})
      let res = await this.$http.post(this.currCondition.queryUrl, data)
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
    /**
     * 添加一个条件
     */
    addCondition(type) {
      this.collectionRule.child.push(Object.assign({},
          JSON.parse(JSON.stringify(DEFAULT_COLLECTION_RULE)),
          {
            type,
            // id: this.guid()
            id: new Date().getTime(),
          },
          type === 1 ? {
            child: [{
              // id: this.guid(),
              id: new Date().getTime(),
              type: 2,
              condition: {
                field: "title",
                operator: "equal",
                value: "",
                operatorType: "String",
              }
            }]
          } : {}
      ))
      console.log(DEFAULT_COLLECTION_RULE)
    },
    deleteCondition() {
      this.$emit("del")
    },
    removeCondition(index) {
      this.collectionRule.child.splice(index, 1)
      this.change()
    },
    changeField() {
      for (let option of this.conditionOptions) {
        if (option.field === this.collectionRule.condition.field) {
          this.conditionOperatorOption = option.operator;
          this.currCondition = option;
          console.log("currOption", option)
          this.collectionRule.condition.operatorType = option.operatorType
        }
      }

      this.init();
      this.change()
    },
    change() {
      console.log("this.collectionRule", this.collectionRule)
      console.log(" this.conditionOperatorOption", this.conditionOperatorOption)
      console.log(" this.currCondition", this.currCondition)

      // this.$emit("update:value", this.collectionRule);
      this.$emit("change", this.collectionRule);
    },
    changeFileSize() {
      this.collectionRule.condition.value = this.fileSizeInput.value + this.fileSizeInput.unit;
      this.$emit("change", this.collectionRule);
    },
    changeTimeBetween() {
      console.log(this.collectionRule)
      this.collectionRule.condition.value = this.collectionRule.condition.showValue.join("||||");
      // this.$emit("update:value", this.collectionRule);
      this.$emit("change", this.collectionRule);
    },
    changeChild(childItem) {
      for (let item of this.collectionRule.child) {
        if (childItem.id === item.id) {
          Object.assign(item, JSON.parse(JSON.stringify(childItem)));
        }
      }
      this.$emit("change", this.collectionRule);
    },
  }
}
</script>

<style lang="scss" scoped>
.rule-condition {
  position: relative;
  left: 20px;

}
</style>

<style lang="scss">
.rule-condition {
  .el-form-item__content .el-input-group {
    vertical-align: middle !important;
  }
}
</style>
