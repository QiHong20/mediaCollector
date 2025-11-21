import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../constant/PageConstant';
import { BaseDetailPage } from '../../components/BaseDetailPage';

import { displaySync } from '@kit.ArkGraphics2D';
import { EntityEditViewModel, TagSelectItem } from '../../viewmodel/EntityEditlViewModel';
import { EditAreaValueModifier, EditLabelModifier, EditValueModifier } from '../../style/EditStyle';
import { SubmitButton } from '../../components/SubmitButton';
import { logInfo } from '../../utils/LogUtils';
import { LogConstants } from '../../common/LogConstants';
import { LengthMetrics } from '@kit.ArkUI';
import { DialogController, DialogUtils } from '../../utils/DialogUtils';
import { CustomDrawerDialogParam, DrawerDirection } from '../../utils/dialog/Drawer';
import { DetailValueRandomColorModifier } from '../../style/DetailStyle';

export interface EntityEditPageParam {
  idList?: Array<number>;
  id?: number;
  title?: string;
  type: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.ENTITY_EDIT })
export struct EntityEditPage {
  @State entityEditViewModel: EntityEditViewModel = new EntityEditViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0
  private tagSelectDialog?: DialogController;

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as EntityEditPageParam
    await this.entityEditViewModel.init(param)
    this.displaySync = displaySync.create()
    // 设置期望帧率
    const range: ExpectedFrameRateRange = {
      expected: 120,
      min: 60,
      max: 120
    };
    this.displaySync.setExpectedFrameRateRange(range);
    // 添加帧回调
    this.displaySync.on('frame', () => {
      this.frame += 1;

      if (this.frame > 120) {
        this.displaySync?.stop();
      }
    });
    // 开启帧回调监听
    this.displaySync.start();
  }

  aboutToDisappear(): void {
    this.entityEditViewModel.destroy()
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.entityEditViewModel.loading) {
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
      .width("100%").hitTestBehavior(this.entityEditViewModel.loading ? HitTestMode.Default : HitTestMode.None)

    }
    .alignContent(Alignment.TopStart)
    .width("100%")
  }

  @Builder
  tagSelectBoxBuilder() {
    Column({ space: 10 }) {
      Flex({
        wrap: FlexWrap.Wrap,
        direction: FlexDirection.Row,
        space: { main: LengthMetrics.vp(10), cross: LengthMetrics.vp(10) }
      }) {
        ForEach(this.entityEditViewModel.tagSelectedList, (item: TagSelectItem, index: number) => {
          Text(item.name)
          // .fontColor("#FFF")
            .attributeModifier(new DetailValueRandomColorModifier(item.name))
            .fontSize(14)
            .padding(10)
            .backgroundColor($r("app.color.background_color3"))
            .borderRadius(15)
            .onClick(() => {
              // 删除
              this.entityEditViewModel.toggleTagSelect(item)
            })
        }, (item: TagSelectItem) => JSON.stringify(item))
      }


      Column({ space: 10 }) {
        Row({ space: 10 }) {
          TextInput()
            .backgroundColor("#fff")
            .fontSize(14)
            .fontColor("#000")
            .padding({ top: 2, bottom: 2 })
            .layoutWeight(1)
            .height(25)
            .onChange((value) => {
              this.entityEditViewModel.searchTag(value)
            })

          Image($r("app.media.back"))
            .fillColor($r("app.color.point_color"))
            .width(20)
            .height(20)
            .rotate({
              x: 0,
              y: 0,
              z: 1,
              angle: -90
            })
            .onClick(() => {
              // 关闭
              this.getUIContext().getFocusController().clearFocus();
              this.tagSelectDialog?.close()
            })
        }
        .alignItems(VerticalAlign.Center)

        Scroll() {
          Flex({
            wrap: FlexWrap.Wrap,
            direction: FlexDirection.Row,
            space: { main: LengthMetrics.vp(10), cross: LengthMetrics.vp(10) }
          }) {
            ForEach(this.entityEditViewModel.tagSelectList, (item: TagSelectItem, index: number) => {
              Text(item.name)// .fontColor(this.movieEditViewModel.tagSelectedList.indexOf(item) >= 0 ? $r("app.color.point_color") :
              //   "#FFF")
                .attributeModifier(new DetailValueRandomColorModifier(item.name))
                .fontSize(14)
                .padding(10)
                .backgroundColor(item.selected ?
                  $r("app.color.point_color") :
                  $r("app.color.background_color3"))
                .borderRadius(15)
                .onClick(() => {
                  this.entityEditViewModel.toggleTagSelect(item)
                })
            }, (item: TagSelectItem) => JSON.stringify(item))
          }
        }.layoutWeight(1)
        .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
        .align(Alignment.TopStart)
      }.layoutWeight(1)
      .backgroundColor($r("app.color.background_color1"))
    }
    .height("50%")
    .width("100%")
    .padding(10)

  }

  @Builder
  editInfo() {
    GridRow({
      columns: 12,
      gutter: { x: 15, y: 10 },
      breakpoints: {
        value: ["400vp", "600vp", "800vp"],
        reference: BreakpointsReference.WindowSize
      },
      direction: GridRowDirection.Row
    }) {

      if (this.entityEditViewModel.entityId) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },

        }) {
          Column({ space: 10 }) {
            Text(this.entityEditViewModel.type === 'movie' ? "影片名称" :
              this.entityEditViewModel.type === 'tv' ? "电视剧名称" :
                this.entityEditViewModel.type === 'cartoon' ? "漫画名称" : "名称")
              .attributeModifier(new EditLabelModifier())
            TextInput({ text: this.entityEditViewModel.title })
              .attributeModifier(new EditValueModifier())
              .onChange((value) => {
                this.entityEditViewModel.title = value
              })
          }
        }
      }
      if (this.entityEditViewModel.type !== 'cartoon' && this.entityEditViewModel.entityId) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
        }) {
          Column({ space: 10 }) {
            Text("影片原始名称")
              .attributeModifier(new EditLabelModifier())
            TextInput({ text: this.entityEditViewModel.originalTitle })
              .attributeModifier(new EditValueModifier())
              .onChange((value) => {
                this.entityEditViewModel.originalTitle = value
              })
          }
        }
      }

      if (this.entityEditViewModel.entityId) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 0,
            lg: 0
          }
        }) {
          if (this.currentBreakpoint === 'xs' || this.currentBreakpoint === 'sm') {
            Column({ space: 10 }) {
              Text("总览")
                .attributeModifier(new EditLabelModifier())
              TextArea({ text: this.entityEditViewModel.outline })
                .attributeModifier(new EditAreaValueModifier())
                .onChange((value) => {
                  this.entityEditViewModel.outline = value
                })
                .height(150)
            }
          }
        }

      }
      if (this.entityEditViewModel.type !== 'cartoon') {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },

        }) {
          Column({ space: 10 }) {
            this.tagShowBuilder("类型", "genre")

          }
        }
      }
      if (this.entityEditViewModel.type === 'cartoon') {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },

        }) {
          Column({ space: 10 }) {
            this.tagShowBuilder("作者", "author")
          }
        }
      }
      if (this.entityEditViewModel.type !== 'cartoon') {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },

        }) {
          Column({ space: 10 }) {
            this.tagShowBuilder("制片公司", "studio")

          }
        }
      }
      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 12,
          lg: 12
        },

      }) {
        Column({ space: 10 }) {
          this.tagShowBuilder("标签", "tag")

        }
      }

      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 12,
          lg: 12
        },

      }) {
        Column({ space: 10 }) {
          this.tagShowBuilder("合集", "collection")

        }
      }

    }.width("100%")
    .onAreaChange((old, newValue) => {
      logInfo(LogConstants.component, `newValue is ${newValue.height}`)
      this.entityEditViewModel.areaHeight = (newValue.height as number) - 25
      // this.movieEditViewModel.areaHeight = 200
    })
  }

  getData(type: string): Array<string> {
    return type === 'genre' ? this.entityEditViewModel.genres :
      type === 'tag' ? this.entityEditViewModel.tags :
        type === 'studio' ? this.entityEditViewModel.studio :
        type === 'author' ? this.entityEditViewModel.authors :
          type === 'collection' ? this.entityEditViewModel.collections : [];
  }

  @Builder
  tagShowBuilder(typeName: string, type: string) {
    Text(typeName)
      .attributeModifier(new EditLabelModifier())

    Flex({
      wrap: FlexWrap.Wrap,
      direction: FlexDirection.Row,
      space: { main: LengthMetrics.vp(10), cross: LengthMetrics.vp(10) }
    }) {
      ForEach(this.getData(type), (item: string) => {
        Text(item)
        // .fontColor("#FFF")
          .attributeModifier(new DetailValueRandomColorModifier(item))
          .fontSize(14)
      }, (item: string) => item)

      Text(`+`).fontColor($r("app.color.point_color"))
        .padding({ left: 5, right: 5 })
        .onClick(() => {
          let param: CustomDrawerDialogParam = new CustomDrawerDialogParam();
          // param.backgroundColor = "#00000000"
          param.backgroundColor = $r("app.color.background_color1")
          param.needPan = false
          param.direction = DrawerDirection.bottomToTop
          param.onClose = () => {
            logInfo(LogConstants.component, `onclose ${JSON.stringify(this.entityEditViewModel.tagSelectedList)}`)
            switch (type) {
              case "tag":
                this.entityEditViewModel.tags = this.entityEditViewModel.tagSelectedList.map(v => v.name)
                break;
              case "genre":
                this.entityEditViewModel.genres = this.entityEditViewModel.tagSelectedList.map(v => v.name)
                break;
              case "studio":
                this.entityEditViewModel.studio = this.entityEditViewModel.tagSelectedList.map(v => v.name)
                break;
              case "collection":
                this.entityEditViewModel.collections = this.entityEditViewModel.tagSelectedList.map(v => v.name)
                break;
              case "author":
                this.entityEditViewModel.authors = this.entityEditViewModel.tagSelectedList.map(v => v.name)
                break;

            }

          }
          this.entityEditViewModel.tagSelectList = []
          this.entityEditViewModel.tagSelectType = type
          this.entityEditViewModel.tagSelectedList =
            this.getData(type).map(v => {
              let item: TagSelectItem = new TagSelectItem()
              item.name = v;
              item.selected = true;
              return item;
            })

          this.tagSelectDialog = DialogUtils.openCustomDrawerDialog(this.getUIContext(), () => {
            this.tagSelectBoxBuilder()
          }, param)
        })

    }
    .borderRadius(15)
    .backgroundColor($r("app.color.background_color1"))
    .padding(12)
  }

  @Builder
  outlineArea() {
    Column({ space: 10 }) {
      Text("总览")
        .attributeModifier(new EditLabelModifier())
      TextArea({ text: this.entityEditViewModel.outline })
        .attributeModifier(new EditAreaValueModifier())
        .onChange((value) => {
          this.entityEditViewModel.outline = value
        })
        .height(this.entityEditViewModel.areaHeight)
    }
  }

  @Builder
  contentBuilder() {

    Column() {
      Scroll() {
        GridRow({
          columns: 12,
          gutter: { x: 5, y: 10 },
          breakpoints: {
            value: ["400vp", "600vp", "800vp"],
            reference: BreakpointsReference.WindowSize
          },
          direction: GridRowDirection.Row
        }) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: this.entityEditViewModel.entityId ? 6 : 12,
              lg: this.entityEditViewModel.entityId ? 6 : 12,
            },

          }) {
            this.editInfo();
          }


          if (this.entityEditViewModel.entityId) {
            GridCol({
              span: {
                xs: 0,
                sm: 0,
                md: 6,
                lg: 6
              },
            }) {
              this.outlineArea();
            }
          }

        }
        .width("100%")
      }
      .width("100%")
      .layoutWeight(1)
      .padding({ bottom: 15 })

      // .align(Alignment.TopStart)

      SubmitButton({ title: "保存", loading: this.entityEditViewModel.saveLoading })
        .width("100%")
        .onClick(() => {
          this.entityEditViewModel.save()
        })
    }
    .padding(10)

  }

  build() {

    BaseDetailPage({
      title: this.entityEditViewModel.title,
      customBackgroundColor: $r("app.color.background_color3"),
      paddingHeader: true,
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}


