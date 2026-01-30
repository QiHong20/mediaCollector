<template>
  <vxe-table
      border
      :loading="peersLoading"
      show-overflow
      show-header-overflow
      :row-style="rowStyle"
      show-footer-overflow
      height="600"
      :scroll-y="{ enabled: true, gt: 200 }"
      :virtual-y-config="{enabled: true, gt: 200}"
      :cell-style="cellStyle"
      :column-config="{resizable: true}"
      :data="peersList">
    <vxe-column title="节点IP" field="ip" width="70" sortable></vxe-column>
    <vxe-column title="端口" field="port" width="70" sortable></vxe-column>
    <vxe-column title="客户端" field="name" width="70" sortable></vxe-column>
    <vxe-column title="来源" field="source" width="70" sortable
                :filters="sourceOptions"
                :filter-multiple="true"></vxe-column>
    <vxe-column field="state" title="状态" width="70" sortable></vxe-column>
    <vxe-column field="role" title="角色" width="70"
                sortable
                :filters="roleOptions"
                :filter-multiple="true"
    ></vxe-column>
    <vxe-column field="progress" title="进度" :formatter="formatterProgress" width="70" sortable></vxe-column>
    <vxe-column field="connectionMode" title="连接模式" :formatter="formatterConnectMode"
                width="70"></vxe-column>
    <vxe-column field="connectionMode" title="Peer状态" :formatter="formatterPeerState"
                width="220">
      <template #default="scope">
        <template v-if="scope.row.peerSessionStatus">
          <el-tag v-if="scope.row.peerSessionStatus.isChoked" type="success">choked</el-tag>
          <el-tag v-else type="warn">unchoke</el-tag>
          <el-tag v-if="scope.row.peerSessionStatus.isInterested" type="success">interested</el-tag>
          <el-tag v-else type="warn">not interested</el-tag>
        </template>
      </template>
    </vxe-column>
    <vxe-column field="localState" title="本地状态" :formatter="formatterLocalState"
                width="220">
      <template #default="scope">
        <template v-if="scope.row.mySessionStatus">
          <el-tag v-if="scope.row.mySessionStatus.isChoked" type="success">choked</el-tag>
          <el-tag v-else type="warn">unchoke</el-tag>
          <el-tag v-if="scope.row.mySessionStatus.isInterested" type="success">interested</el-tag>
          <el-tag v-else type="warn">not interested</el-tag>
        </template>

      </template>
    </vxe-column>
    <vxe-column field="chokedCondition" sortable title="阻塞原因" width="100">
      <template #default="scope">
        <template v-if="scope.row.mySessionStatus&&scope.row.mySessionStatus.isChoked">
          <template v-if="scope.row.mySessionStatus.chokeCondition==='CHOKED_FINISHED'">对方已完成</template>
          <template v-if="scope.row.mySessionStatus.chokeCondition==='CHOKED_NOT_READY'">阻塞（未准备好）</template>
          <template v-if="scope.row.mySessionStatus.chokeCondition==='CHOKED_LEECH1'">进度不更新</template>
          <template v-if="scope.row.mySessionStatus.chokeCondition==='CHOKED_LEECH2'">分享率过低</template>
        </template>
      </template>
    </vxe-column>
    <vxe-column field="requestingPieceCount" sortable title="请求中数量" width="70"></vxe-column>
    <vxe-column field="peerShareRatio" sortable title="分享率" width="70"></vxe-column>
    <vxe-column title="已下载" field="download" width="100" sortable>
      <template #default="scope">
        {{ byteAmountToPretty(scope.row.download) }}
      </template>
    </vxe-column>
    <vxe-column title="已上传" field="upload" width="100" sortable>
      <template #default="scope">
        {{ byteAmountToPretty(scope.row.upload) }}
      </template>
    </vxe-column>
    <vxe-column title="下载速度" field="downloadSpeed" width="100" sortable>
      <template #default="scope">
        {{ byteAmountToPretty(scope.row.downloadSpeed) + '/s' }}
      </template>
    </vxe-column>
    <vxe-column title="上传速度" field="uploadSpeed" width="100" sortable>
      <template #default="scope">
        {{ byteAmountToPretty(scope.row.uploadSpeed) + '/s' }}
      </template>
    </vxe-column>
    <vxe-column title="操作" fixed="right" width="100">
      <template #default="scope">
        <vxe-button mode="text" style="color:#fff" @click="showInteractionLog(scope.row)">交互记录
        </vxe-button>
      </template>
    </vxe-column>
  </vxe-table>
</template>

<script>
import {byteAmountToPretty} from "@/utils/FunUtils";

export default {
  name: 'PeerTable',
  props: {
    downloadTaskId: {
      type: Number,
    },
    peersLoading: {
      type: Boolean,
      required: true
    },
    peersList: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      sourceOptions: [
        {label: 'PEX', value: 'PEX'},
        {label: 'DHT', value: 'DHT'},
        {label: 'LSD', value: 'LSD'},
        {label: 'INCOME', value: 'INCOME'},
        {label: 'LOCAL_CACHE', value: 'LOCAL_CACHE'},
        {label: 'TRACKER', value: 'TRACKER'},
      ],
      roleOptions: [
        {label: 'CLIENT', value: 'CLIENT'},
        {label: 'SERVER', value: 'SERVER'},
      ],
      rowStyle: {
        backgroundColor: '#6e6e6e',
        color: '#ffffff'
      },
      cellStyle: {
        backgroundColor: '#6e6e6e',
      },

    };
  },
  mounted() {
  },
  beforeDestroy() {
  },
  methods: {
    async showInteractionLog(item) {
      this.$store.dispatch("downloadTaskPeerDetail/show", {
        downloadTaskId: this.downloadTaskId,
        ip: item.ip, port:
        item.port
      })
    },
    byteAmountToPretty,
    formatterProgress(item) {
      return (item.row.progress * 100).toFixed(2) + "%";
    },
    formatterPeerState() {

    },
    formatterLocalState() {

    },
    formatterConnectMode(item) {
      let str = ""
      // return JSON.stringify(item.row)
      if (item.row.connectionMode === 'UTP') {
        str += "UTP"
      }
      if (item.row.connectionMode === 'TCP') {
        str += "TCP"
      }
      if (item.row.encrypted) {
        str += " E"
      }
      return str;
    },

  },
  watch: {}
};
</script>

<style scoped>
.piece-display {
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
