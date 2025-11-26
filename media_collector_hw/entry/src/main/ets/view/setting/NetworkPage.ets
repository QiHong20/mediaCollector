import { HMRouter } from '@hadss/hmrouter';
import { BaseDetailPage } from '../../components/BaseDetailPage';
import { SubmitButton } from '../../components/SubmitButton';
import { SettingPageConstant } from '../../constant/SettingPageConstant';
import { BroadcastMessage, NetworkManagerViewModel } from '../../viewmodel/NetworkManagerViewModel';


@Component
@HMRouter({ pageUrl: SettingPageConstant.NetworkPage, singleton: true })
export struct NetworkPage {
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  @State networkManagerViewModel: NetworkManagerViewModel = new NetworkManagerViewModel()

  async aboutToAppear(): Promise<void> {
    this.networkManagerViewModel.init()
  }
  async aboutToDisappear() {
    this.networkManagerViewModel.destory()
  }

  @Builder
  contentBuilder() {
    Column() {
      Scroll() {
        Column({ space: 10 }) {
          Text("服务器地址")
            .fontColor($r("app.color.text_color1"))
            .fontSize(14)
            .width("100%")
            .textAlign(TextAlign.Start)
          TextInput({ placeholder: "请输入服务器地址", text: this.networkManagerViewModel.serverAddress })
            .backgroundColor($r("app.color.background_color1"))
            .borderRadius(10)// .height("100%")
            .fontColor("#fff")
            .padding(0)
            .placeholderFont({ size: 14 })
            .fontSize(14)
            .onChange(v => {
              this.networkManagerViewModel.serverAddress = v
            })
            .placeholderColor($r("app.color.text_color_unselected"))
          List({space:5}){
            ForEach(this.networkManagerViewModel.suggestList, (item:BroadcastMessage, index) => {
              ListItem(){
                Text(`http://${item.ip}:${item.port}/api`)
                  .fontColor($r("app.color.text_color1"))
                  .fontSize(14)
                  .width("100%")
                  .textAlign(TextAlign.Start)
                  .onClick(()=>{
                    this.networkManagerViewModel.serverAddress=`http://${item.ip}:${item.port}/api`
                  })
              }

            }, (item:BroadcastMessage) => JSON.stringify(item))
          }.height("100%")
          .width("100%")


        }
        // .backgroundColor("#ff0000")
        .align(Alignment.TopStart)
        .width("100%")
        // .layoutWeight(1)
        .height("100%")
      }
      .width("100%")
      .layoutWeight(1)
      .padding({ bottom: 15 })

      // .align(Alignment.TopStart)

      SubmitButton({ title: "保存"/*, loading: this.entityEditViewModel.saveLoading*/ })
        .width("100%")
        .onClick(() => {
          this.networkManagerViewModel.save()
        })
    }
    .padding(10)

  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.networkManagerViewModel.loading) {
          LoadingProgress()
            .height(50)
            .width(50).color($r("app.color.point_color"))
            .alignRules(
              {
                center: { anchor: "__container__", align: VerticalAlign.Center },
                middle: { anchor: "__container__", align: HorizontalAlign.Center }
              })
        }
      }.height("100%")
      .width("100%").hitTestBehavior(HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  build() {
    BaseDetailPage({
      title: "网络管理",
      // backgroundImageUrl: ResourceService.getInstance()
      //   .getMovieBackgroundUrl({
      //     id: this.movieDetailViewModel.movieId,
      //     version: this.movieDetailViewModel.data.backgroundVersion
      //   }),
      paddingHeader: true,
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")
  }
}
