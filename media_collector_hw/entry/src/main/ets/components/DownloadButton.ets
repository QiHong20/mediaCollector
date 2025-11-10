import { DialogUtils } from '../utils/DialogUtils';

@Component
export struct DownloadButton {
  @Prop title: string = ''
  /**
   * -1 待下载 0 暂停下载 1 正在下载 2 下载完成 3 下载失败
   */
  @Prop downloadStatus: number = -1;
  /**
   * 下载进度
   */
  @Prop downloadProgress: number = -1;
  download: Function = () => {
  };
  pause: Function = () => {
  };
  resume: Function = () => {
  };

  build() {
    Stack() {
      //待下载
      if (this.downloadStatus === -1) {
        Image($r("app.media.download"))
          .fillColor("#ffababab")
          .padding(5)
          .width(28)
          .height(28)
      }
      //暂停下载
      else if (this.downloadStatus === 0) {
        Progress({ value: this.downloadProgress, total: 100, type: ProgressType.Ring })
          .style({ strokeWidth: 3, enableScanEffect: false })
          .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
          .height("100%")
          .width("100%")
        Image($r("app.media.download"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
      }
      //正在下载
      else if (this.downloadStatus === 1) {
        Progress({
          value: this.downloadProgress,
          total: 100,
          type: ProgressType.Ring
        }).style({ strokeWidth: 3, enableScanEffect: true })
          .color($r("app.color.point_color"))// .color({ colors:[[$r("app.color.point_color"),2],[$r("app.color.point_color"),2]] })
          .height("100%")
          .width("100%")
        Image($r("app.media.download_pause"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
      }

      //下载完成
      else if (this.downloadStatus === 2) {
        Image($r("app.media.download"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
      }
      //下载失败
      else {


      }

    }
    .width(28)
    .height(28)
    .onClick(async () => {
      if (this.downloadStatus === -1) {
        //下载文件
        DialogUtils.openConfirmDialog(this.getUIContext(), {
          title: `是否下载至本地`,
          onConfirm: async () => {
            if (this.downloadStatus === -1) {
              this.download()
            }
          },
          onCancel() {
          }
        })

      } else if (this.downloadStatus === 0) {
        DialogUtils.openConfirmDialog(this.getUIContext(), {
          title: `是否继续下载`,
          onConfirm: async () => {
            if (this.downloadStatus === -1) {
              this.resume()

            }
          },
          onCancel() {
          }
        })
      } else if (this.downloadStatus === 1) {

        DialogUtils.openConfirmDialog(this.getUIContext(), {
          title: `是否暂停下载`,
          onConfirm: async () => {
            if (this.downloadStatus === -1) {
              this.pause()
            }
          },
          onCancel() {
          }
        })
      }
    })
  }
}