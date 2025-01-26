<template>
  <div ref="optionalQueryBox" class="optional-query-box">
    <div class="rule-box">
      <rule-condition :value.sync="collectionRule"
                      :library-id="libraryId"
                      @change="change"
                      :conditionOptions="conditionOptions"/>
    </div>
    <div class="rule-operate-box">
      <slot name="operator" v-bind:status="{libraryId}"></slot>
    </div>
    <div>

    </div>
  </div>
</template>

<script>


import RuleCondition from "@/views/main/component/RuleCondition.vue";

export default {
  name: 'OptionalComplexQuery',
  components: {RuleCondition},
  props: {
    libraryId: Number,
    collectionId: Number,
    data: Object
  },
  data() {
    return {
      refreshLoading: false,
      conditionOptions: [],
      collectionRule: Object.assign({
        type: 1,
        operator: "and",
        child: [
          {
            type: 2,
            condition: {
              field: "title",
              operator: "contain",
              value: ""
            }
          }
        ]
      }, this.data),
    }
  },

  watch: {
    data(val) {
      this.collectionRule = Object.assign(this.collectionRule, JSON.parse(JSON.stringify(val)));
    },
  },
  created() {

  },
  destroyed() {

  },
  mounted() {
    console.log("this.data", this.data);
    this.init();
  },
  methods: {


    change(val) {
      Object.assign(this.collectionRule, JSON.parse(JSON.stringify(val)));
      this.$emit("change", this.collectionRule)
    },
    init() {
      this.$http.post('/library/optionalQuery/options/list/' + this.libraryId).then(res => {
        console.info(res);
        this.conditionOptions = res.data
      })
    },
  }
}
</script>

<style lang="scss" scoped>
.optional-query-box {
  display: flex;
  flex-direction: column;
}

.rule-box {
  max-height: 250px;
  overflow-y: auto;
}

.rule-operate-box {

}
</style>
