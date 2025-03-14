import { HMNavigation, HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../constant/PageConstant';
import { AttributeUpdater } from '@kit.ArkUI';
import { SettingPageConstant } from '../../constant/SettingPageConstant';
import { BaseDetailPage } from '../../components/BaseDetailPage';

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.SettingIndexPage })
export struct SettingIndexPage {
  modifier: MyNavModifier = new MyNavModifier();

  build() {
    Column() {

      HMNavigation({
        navigationId: SettingPageConstant.navigationId, /* homePageUrl :SettingPageConstant.MonitorPage,*/ options: {
          modifier: this.modifier
        }
      }) {
        SettingIndexMenuPage()
      }
    }.width('100%').height('100%').backgroundColor($r("app.color.background_color1"))
  }
}

class MyNavModifier extends AttributeUpdater<NavigationAttribute> {
  initializeModifier(instance: NavigationAttribute): void {
    instance.mode(NavigationMode.Auto)
    // instance.onNavigationModeChange((mode: NavigationMode)=>{
    //   LogUtil.info(`mode is ${mode}`)
    // })

  }
}

@Component
export struct SettingIndexMenuPage {
  @State isLogined: boolean = false;

  aboutToAppear(): void {

    let token = AppStorage.get("token") as string
    if (token) {
      this.isLogined = true;
    }
  }

  @Builder
  settingMenu() {
    Column() {
      List() {
        ListItem() {
          Text("网络")
            .fontColor("#fff")
            .fontSize(16)
            .width("100%")
            .textAlign(TextAlign.Start)
            .onClick(() => {
              // HMRouterMgr.push({ navigationId: SettingPageConstant.navigationId,pageUrl:PageConstant.Search})

              HMRouterMgr.push({
                navigationId: SettingPageConstant.navigationId,
                pageUrl: SettingPageConstant.NetworkPage
              })
            })
        }
        .width("100%")
        .borderWidth({ bottom: 1 })
        .borderColor("#ff676767")
        .padding(10)
        .onClick(() => {
        })


        if (this.isLogined) {
          ListItem() {
            Text("账号")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
              .fontSize(16)
          }
          .width("100%")
          .borderWidth({ bottom: 1 })
          .borderColor("#ff676767")
          .padding(10)
          .onClick(() => {
          })

          ListItem() {
            Text("库管理")
              .fontColor("#fff")
              .fontSize(16)
              .width("100%")
              .textAlign(TextAlign.Start)
              .onClick(() => {
                // HMRouterMgr.push({ navigationId: SettingPageConstant.navigationId,pageUrl:PageConstant.Search})

                HMRouterMgr.push({
                  navigationId: SettingPageConstant.navigationId,
                  pageUrl: SettingPageConstant.LibraryPage
                })
              })
          }
          .width("100%")
          .borderWidth({ bottom: 1 })
          .borderColor("#ff676767")
          .padding(10)
          .onClick(() => {
          })

          ListItem() {
            Text("监控")
              .fontColor("#fff")
              .fontSize(16)
              .width("100%")
              .textAlign(TextAlign.Start)
          }
          .borderWidth({ bottom: 1 })
          .borderColor("#ff676767")
          .padding(10)
          .width("100%")
          .onClick(() => {
            // HMRouterMgr.push({ navigationId: SettingPageConstant.navigationId,pageUrl:PageConstant.Search})

            HMRouterMgr.push({
              navigationId: SettingPageConstant.navigationId,
              pageUrl: SettingPageConstant.MonitorPage
            })
          })

          ListItem() {
            Text("代理")
              .fontColor("#fff")
              .fontSize(16)
              .width("100%")
              .textAlign(TextAlign.Start)
          }
          .borderWidth({ bottom: 1 })
          .borderColor("#ff676767")
          .padding(10)
          .width("100%")
          .onClick(() => {
          })

          ListItem() {
            Text("刮削")
              .fontColor("#fff")
              .fontSize(16)
              .width("100%")
              .textAlign(TextAlign.Start)
          }
          .width("100%")
          .borderWidth({ bottom: 1 })
          .borderColor("#ff676767")
          .padding(10)
          .onClick(() => {
          })
        }


      }.height("100%")
      .width("100%")

    }
    .padding({ top: 60, left: 10 })
    .height("100%")
    .width("100%")
  }

  build() {
    BaseDetailPage({
      detailBuilder: () => {
        this.settingMenu();
      },
      customBackgroundColor: $r("app.color.background_color1"),
      backClick: () => {
        HMRouterMgr.pop({ navigationId: PageConstant.navigationId })

      }
    })
      .width("100%")
      .height("100%")


  }
}


