import { HMRouterMgr } from '@hadss/hmrouter';
import { MD5, ToastUtil } from '@pura/harmony-utils';
import { LogConstants } from '../../common/LogConstants';
import { PageConstant } from '../../constant/PageConstant';
import { MoviePreviewItemVO } from '../../model/MovieData';
import { ResourceService } from '../../service/ResourceService';
import { UserFavoriteService } from '../../service/UserFavoriteService';
import { SheetDialogParam, SheetOperate } from '../../utils/dialog/Sheet';
import { DialogUtils } from '../../utils/DialogUtils';
import { FileUtils } from '../../utils/FileUtils';
import { HttpCancel } from '../../utils/HttpUtil';
import { logInfo } from '../../utils/LogUtils';
import { ShareUtils } from '../../utils/ShareUtils';
import { secondToTime } from '../../utils/TimeUtils';
import { PlayerParam } from '../../view/video/VideoPlayerPage';
import { CoverImage } from '../CoverImage';


@Component
export struct PreviewCard {
  @ObjectLink data: MoviePreviewItemVO
  @Prop showVideo: boolean = false;
  @Prop httpCancel: HttpCancel = new HttpCancel()
  onClickHandle?: (data: MoviePreviewItemVO) => void;
  onLongPressHandle?: (data: MoviePreviewItemVO) => void;

  aboutToDisappear(): void {
    this.httpCancel.cancel()
  }

  async aboutToAppear(): Promise<void> {
  }

  build() {
    Column({ space: 5 }) {
      // Text(this.data.showVideo+"").fontColor("#fff")
      Stack() {
        CoverImage({
          customDraggable: false,
          imageUrl: ResourceService.getInstance()
            .getPreviewUrl({
              id: this.data.id, width: 480
            }),
          videoUrl: ResourceService.getInstance()
            .getPreviewGifUrl({
              id: this.data.id
            }),
          showVideo: this.data.showVideo
        })
          .layoutWeight(1)
          .width("100%")
        Text(secondToTime(this.data.startTime))
          .fontSize(12)
          .fontColor("#fff")
          .padding(5)
          .backgroundColor("#80000000")
          .borderRadius(5)
      }.alignContent(Alignment.BottomEnd)

    }
    .onClick(() => {
      if (this.onClickHandle) {
        this.onClickHandle(this.data)
      }
    })

    .gesture(LongPressGesture({ repeat: false })
      .onAction((event: GestureEvent) => {
        if (this.onLongPressHandle) {
          this.onLongPressHandle(this.data);
        } else {
          let param: SheetDialogParam = new SheetDialogParam([{
            name: "跳转播放",
            handler: (operate: SheetOperate) => {
              let param: PlayerParam = {
                movieFileId: this.data.movieFileId,
                time: this.data.startTime,
                posterUrl:ResourceService.getInstance()
                  .getMovieFilePosterUrl({
                    id:  this.data.movieFileId,
                    width: 320,
                    version: this.data.id
                  }),
              }
              HMRouterMgr.push({
                pageUrl: PageConstant.VideoPlayerPage,
                param
              })
              operate.close()
            }
          }, {
            name: "分享gif",
            handler: async (operate: SheetOperate) => {
              operate.close();
              let downloadUrl = ResourceService.getInstance()
                .getPreviewGifUrl({
                  id: this.data.id
                })
              logInfo(LogConstants.component, `下载gif并分享:${downloadUrl}`)
              // 下载gif
              let data = await ResourceService.getInstance()
                .getResource(downloadUrl, { httpCancel: this.httpCancel })
              //保存临时位置
              // 保存gif
              let uri = await FileUtils.saveTempFile(getContext(this), MD5.digestSync(downloadUrl) + ".gif", data)
              //分享
              ShareUtils.shareImage(getContext(this), uri)
            }
          },{
            name: "下载gif",
            handler: async (operate: SheetOperate) => {
              operate.close();
              let downloadUrl = ResourceService.getInstance()
                .getPreviewGifUrl({
                  id: this.data.id
                })
              logInfo(LogConstants.component, `下载gif并分享:${downloadUrl}`)
              // 下载gif
              let data = await ResourceService.getInstance()
                .getResource(downloadUrl, { httpCancel: this.httpCancel })

              if(await FileUtils.saveFileToDownloadDirectory(this.getUIContext().getHostContext() as Context,data,undefined,MD5.digestSync(downloadUrl) + ".gif")){
                ToastUtil.showShort("下载成功")
              }else{
                ToastUtil.showShort("下载失败")
              }




            }
          }, {
            name: this.data.isFavorite === 1 ? "取消收藏" : "收藏",
            handler: async (operate) => {
              operate.close();
              if (this.data.isFavorite === 1) {
                let temp = this.data
                await UserFavoriteService.getInstance().cancelMoviePreview(temp.id)
                temp.isFavorite = 0;
              } else {
                let temp = this.data
                await UserFavoriteService.getInstance().addMoviePreview(temp.id)
                temp.isFavorite = 1;
              }
            }
          }])
          DialogUtils.openSheetDialog(this.getUIContext(), param)
        }
      }))

    .height('100%')
    .width('100%')

  }
}