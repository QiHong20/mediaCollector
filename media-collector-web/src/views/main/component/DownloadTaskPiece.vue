<template>
  <div class="piece-display">
    <canvas ref="canvas" :width="canvasWidth" :height="canvasHeight" style="width: 100%"></canvas>
  </div>
</template>

<script>
export default {
  name: 'DownloadTaskPiece',
  props: {
    infoHash: {
      type: String,
      required: true
    },
    pieceCount: {
      type: Number,
      required: true
    },
    downloadDonePieces: {
      type: Array,
      default: () => []
    },
    downloadingPieces: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      canvasWidth: 1200, // 根据实际情况调整宽度
      canvasHeight: 500, // 根据实际情况调整高度
      newDownloadDonePieces: [],
      newDownloadingPieces: [],
      blockSize: 10 // 每个piece的大小

    };
  },
  mounted() {
    this.$pageEvent.$on("downloadTask", this.downloadTaskPieceDoneUpdate)
    this.drawPieces();
  },
  beforeDestroy() {
    this.$pageEvent.$off("downloadTask", this.downloadTaskPieceDoneUpdate);
  },
  methods: {
    downloadTaskPieceDoneUpdate(item) {
      if (item.subEvent !== 'piece') {
        return;
      }
      let payload = item.payload;
      if (payload.infoHash !== this.infoHash) {
        return;
      }
      console.log("downloadTaskPieceStatusUpdate is ", item)
      if (payload.type === "done") {
        // eslint-disable-next-line vue/no-mutating-props
        this.newDownloadDonePieces.push(payload.pieceIndex);
        this.drawPieces()
        console.log("newDownloadDonePieces is ", this.newDownloadDonePieces)
      } else if (payload.type === "downloading") {
        // eslint-disable-next-line vue/no-mutating-props
        this.newDownloadingPieces.push(payload.pieceIndex);
        this.drawPieces()
        console.log("newDownloadingPieces is ", this.newDownloadingPieces)
      }


    },
    drawPieces() {
      //获取canvas 宽度和高度
      console.log("===========================pieceCount is ", this.pieceCount, this.$refs.canvas.width, this.$refs.canvas.height)
      const canvas = this.$refs.canvas;
      const ctx = canvas.getContext('2d');
      ctx.clearRect(0, 0, canvas.width, canvas.height); // 清除画布

      for (let i = 0; i < this.pieceCount; i++) {
        const x = (i % (this.canvasWidth / this.blockSize)) * this.blockSize;
        const y = Math.floor(i / (this.canvasWidth / this.blockSize)) * this.blockSize;

        // 设置piece颜色，这里假设已完成的piece为绿色，未完成为灰色
        ctx.fillStyle = this.isPieceCompleted(i) ? 'green' : this.isPieceDownloading(i) ? '#a9ffa3' : 'grey';
        ctx.fillRect(x, y, this.blockSize, this.blockSize);

        // 可选：添加边框
        ctx.strokeStyle = "black";
        ctx.strokeRect(x, y, this.blockSize, this.blockSize);
      }
    },
    isPieceCompleted(index) {
      return this.downloadDonePieces.includes(index) || this.newDownloadDonePieces.includes(index);
    },
    isPieceDownloading(index) {
      return this.downloadingPieces.includes(index) || this.newDownloadingPieces.includes(index);
    }

  },
  watch: {
    pieceCount() {
      this.drawPieces();
    }
  }
};
</script>

<style scoped>
.piece-display {
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
