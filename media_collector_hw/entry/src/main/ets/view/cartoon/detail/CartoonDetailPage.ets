import { HMRouter, HMRouterMgr } from '@hadss/hmrouter';
import { PageConstant } from '../../../constant/PageConstant';
import {
  CartoonAuthor,
  CartoonListResponseVO,
  CartoonPageShowVO,
  CartoonTag,
  EntityCollection
} from '../../../model/CartoonData';
import { ResourceService } from '../../../service/ResourceService';
import { CoverImage } from '../../../components/CoverImage';
import { BaseDetailPage } from '../../../components/BaseDetailPage';
import { BaseDatasource } from '../../../utils/BaseDatasource';
import { BaseEntityData } from '../../../model/BaseData';
import { LengthMetrics } from '@kit.ArkUI';
import { CartoonDetailViewModel } from '../../../viewmodel/CartoonDetailViewModel';
import { CartoonCard } from '../../../components/card/CartoonCard';
import { CartoonPageCard } from '../../../components/card/CartoonPageCard';
import { CartoonViewVO } from '../../cartoonViewer/CartoonViewerPage';
import { displaySync } from '@kit.ArkGraphics2D';
import { DetailLabelModifier, DetailValueModifier, DetailValueRandomColorModifier } from '../../../style/DetailStyle';
import { TypeDetailPageParam } from '../../typeList/TypeListPage';
import { RateSelect } from '../../../components/RateSelectComponent';
import { EntityEditPageParam } from '../../movie/edit/MovieEditPage';
import { SheetDialogParam } from '../../../utils/dialog/Sheet';
import { LogConstants } from '../../../common/LogConstants';
import { logInfo } from '../../../utils/LogUtils';
import { ViewLogPageParam } from '../../viewLog/ViewLogPage';
import { DialogUtils } from '../../../utils/DialogUtils';
import { FileUtils } from '../../../utils/FileUtils';
import { ShareUtils } from '../../../utils/ShareUtils';
import { WindowUtils } from '../../../utils/WindowUtils';
import { MD5, ToastUtil } from '@pura/harmony-utils';
import { UserFavoriteService } from '../../../service/UserFavoriteService';
import { fileUri, fileIo as fs, picker } from '@kit.CoreFileKit';


export interface CartoonDetailPageParam {
  id: number;
  title?: string;
}

@Component
@Preview
@HMRouter({ pageUrl: PageConstant.CARTOON_DETAIL })
export struct CartoonDetailPage {
  @State cartoonDetailViewModel: CartoonDetailViewModel = new CartoonDetailViewModel()
  @StorageProp('currentBreakpoint') currentBreakpoint: string = 'sm';
  private displaySync: displaySync.DisplaySync | undefined = undefined;
  @State frame: number = 0
  @State title: string = ''

  async aboutToAppear(): Promise<void> {
    let param = HMRouterMgr.getCurrentParam() as CartoonDetailPageParam
    this.cartoonDetailViewModel.cartoonId = param.id;
    if (param.title) {
      this.title = param.title
    }
    await this.cartoonDetailViewModel.init(this.getUIContext())
    this.title = this.cartoonDetailViewModel.data.title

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
    this.cartoonDetailViewModel.destroy()
    this.displaySync?.stop();
  }

  @Builder
  baseInfo() {

    Column({ space: 10 }) {
      Text(this.cartoonDetailViewModel.data.title ? this.cartoonDetailViewModel.data.title : this.title)
        .fontColor($r("app.color.text_color1"))
        .fontSize(20)
      Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
        Image($r("app.media.toplay"))
          .fillColor($r("app.color.point_color"))
          .padding(5)
          .width(28)
          .height(28)
          .onClick(async () => {
            let param: CartoonViewVO = {
              title: this.cartoonDetailViewModel.data.title,
              cartoonId: this.cartoonDetailViewModel.data.id,
              pageId: this.cartoonDetailViewModel.data.lastViewPageId
            }
            HMRouterMgr.push({ pageUrl: PageConstant.CartoonViewerPage, param })
          })
        if (!this.cartoonDetailViewModel.loading) {
          Image($r("app.media.played"))
            .fillColor(this.cartoonDetailViewModel.viewed === 1 ? $r("app.color.point_color") : "#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              this.cartoonDetailViewModel.toggleViewed()
            })
          Image($r("app.media.edit"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {
              let param: EntityEditPageParam = {
                id: this.cartoonDetailViewModel.cartoonId,
                title: this.cartoonDetailViewModel.data.title,
                type: "cartoon"
              }
              HMRouterMgr.push({ pageUrl: PageConstant.ENTITY_EDIT, param: param })
            })
          Image($r("app.media.more"))
            .fillColor("#ffababab")
            .padding(5)
            .width(28)
            .height(28)
            .onClick(async () => {

              let param: SheetDialogParam = new SheetDialogParam([{
                name: "文件详情", handler: (operate) => {
                  logInfo(LogConstants.component, `点击了 `)
                  operate.close()
                }
              }, {
                name: "观看记录", handler: (operate) => {
                  logInfo(LogConstants.component, `点击了 `)
                  let param: ViewLogPageParam = {
                    cartoonId: this.cartoonDetailViewModel.cartoonId,
                    title: this.cartoonDetailViewModel.data.title
                  }
                  HMRouterMgr.push({ pageUrl: PageConstant.ViewLogPage, param: param })
                  operate.close()
                }
              }]);
              DialogUtils.openSheetDialog(this.getUIContext(), param)
            })

          Row() {
            RateSelect({
              rating: this.cartoonDetailViewModel.data.userRate,
              ratingIndicator: true,
              ratingStepSize: 0.5,
              onChange: (value: number) => {
                this.cartoonDetailViewModel.rate(value)
              }
            })
          }.height(28)
          .alignItems(VerticalAlign.Center)
        }
      }

      GridRow({
        columns: 12,
        gutter: { x: 5, y: 10 },
        breakpoints: {
          value: ["400vp", "600vp", "800vp"],
          reference: BreakpointsReference.WindowSize
        },
        direction: GridRowDirection.Row
      }) {
        if (this.cartoonDetailViewModel.data.createTime) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 6,
              lg: 6
            },
            offset: 0,
            order: 0
          }) {
            Row({ space: 10 }) {
              Text("收录时间")
                .attributeModifier(new DetailLabelModifier())
              Flex() {
                Text(this.cartoonDetailViewModel.data.createTime)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .alignItems(VerticalAlign.Top)
            .width("100%")

          }
        }
        if (this.cartoonDetailViewModel.data.lastViewTime) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 6,
              lg: 6
            },
            offset: 0,
            order: 0
          }) {

            Row({ space: 10 }) {
              Text("上一次观看").attributeModifier(new DetailLabelModifier())
              Flex() {
                Text(this.cartoonDetailViewModel.data.lastViewTime)
                  .attributeModifier(new DetailValueModifier())

              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }

        if (this.cartoonDetailViewModel.data.authorList.length > 0) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 6,
              lg: 6
            },
            offset: 0,
            order: 0
          }) {
            Row({ space: 10 }) {
              Text("作者").attributeModifier(new DetailLabelModifier())
              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.cartoonDetailViewModel.data.authorList, (item: CartoonAuthor) => {
                  Text(item.name)
                    .attributeModifier(new DetailValueRandomColorModifier(item.authorId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '作者',
                        property: "author",
                        propertyValue: item.authorId,
                        libraryId: this.cartoonDetailViewModel.data.libraryId,
                        libraryType: 2,
                        title: item.name,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })
                    })

                }, (item: CartoonAuthor) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.cartoonDetailViewModel.data.tagList.length > 0) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 6,
              lg: 6
            },
            offset: 0,
            order: 0
          }) {
            Row({ space: 10 }) {
              Text("标签").attributeModifier(new DetailLabelModifier())
              Flex({ wrap: FlexWrap.Wrap, space: { main: LengthMetrics.vp(5), cross: LengthMetrics.vp(5) } }) {
                ForEach(this.cartoonDetailViewModel.data.tagList, (item: CartoonTag) => {
                  Text(item.tag)
                    .attributeModifier(new DetailValueRandomColorModifier(item.tagId))
                    .onClick(() => {
                      let param: TypeDetailPageParam = {
                        propertyName: '标签',
                        property: "tag",
                        propertyValue: item.tagId,
                        libraryId: this.cartoonDetailViewModel.data.libraryId,
                        libraryType: 2,
                        title: item.tag,
                      }
                      HMRouterMgr.push({
                        pageUrl: PageConstant.Type_Detail, param: param
                      })
                    })
                }, (item: CartoonTag) => {
                  return item.id.toString()
                })
              }

              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)

          }
        }
        if (this.cartoonDetailViewModel.data.collections.length > 0) {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 6,
              lg: 6
            },
            offset: 0,
            order: 0
          }) {
            Row({ space: 10 }) {

              Text("合集").attributeModifier(new DetailLabelModifier())
              Flex({ space: { cross: LengthMetrics.vp(5), main: LengthMetrics.vp(5) } }) {
                ForEach(this.cartoonDetailViewModel.data.collections, (item: EntityCollection) => {
                  Text(item.name)
                    .attributeModifier(new DetailValueRandomColorModifier(item.collectionId))
                }, (item: EntityCollection) => {
                  return item.id.toString()
                })
              }
              .layoutWeight(1)
            }
            .width("100%")
            .alignItems(VerticalAlign.Top)
          }

        }
      }

    }
    .alignItems(HorizontalAlign.Start)
  }

  @Builder
  wrapperContentBuilder() {
    Stack() {
      this.contentBuilder()

      RelativeContainer() {
        if (this.cartoonDetailViewModel.loading) {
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

  @Builder
  contentBuilder() {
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
          md: 4,
          lg: 4
        },
        offset: 0,
        order: 0
      }) {
        CoverImage({
          imageUrl: ResourceService.getInstance()
            .getCartoonPosterUrl({
              id: this.cartoonDetailViewModel.cartoonId,
              width: 320,
              version: this.cartoonDetailViewModel.data.coverVersion
            })
        })
          .width("100%")
          .height(400)
      }


      GridCol({
        span: {
          xs: 12,
          sm: 12,
          md: 8,
          lg: 8
        },
        offset: 0,
        order: 0
      }) {
        this.baseInfo()
      }.padding({ left: 10, right: 10 })

      if (this.frame > 10 && this.cartoonDetailViewModel.sameAuthorCartoonData) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("更多" + this.cartoonDetailViewModel.sameAuthorCartoonData.name)
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.cartoonList(this.cartoonDetailViewModel.sameAuthorCartoonData.entityList)
          }
        }
        .padding(10)
      }

      if (this.frame > 20 && this.cartoonDetailViewModel.relationCartoonData) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("相似类型")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.cartoonList(this.cartoonDetailViewModel.relationCartoonData)
          }
        }
        .padding(10)
      }

      if (this.frame > 30 && this.cartoonDetailViewModel.sameNameCartoonData) {
        GridCol({
          span: {
            xs: 12,
            sm: 12,
            md: 12,
            lg: 12
          },
          offset: 0,
          order: 0
        }) {
          Column({ space: 10 }) {
            Text("相似名称")
              .fontColor("#fff")
              .width("100%")
              .textAlign(TextAlign.Start)
            this.cartoonList(this.cartoonDetailViewModel.sameNameCartoonData)
          }
        }
        .padding(10)
      }
      if (this.frame > 40) {
        if (this.cartoonDetailViewModel.data.type === 1 ||
          this.cartoonDetailViewModel.data.type === 3) {

          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 12,
              lg: 12
            },
            offset: 0,
            order: 0
          }) {
            Grid() {
              LazyForEach(this.cartoonDetailViewModel.pageData, (item: BaseEntityData) => {
                GridItem() {
                  CartoonPageCard({
                    data: item as CartoonPageShowVO,
                    cartoonTitle: this.cartoonDetailViewModel.data.title,
                    onLongPressHandle: (showData) => {
                      let param: SheetDialogParam = new SheetDialogParam([{
                        name: "下载",
                        handler: async (operate) => {
                          operate.close();
                          let downloadUrl = ResourceService.getInstance()
                            .getCartoonPageDownloadUrl({
                              id: showData.id
                            })
                          // 下载
                          let data = await ResourceService.getInstance()
                            .getResource(downloadUrl)
                          // //保存临时位置

                          // let uri =
                          //   await FileUtils.saveTempFile(WindowUtils.context, MD5.digestSync(downloadUrl) + ".jpg",
                          //     data)

                          //保存至download文件夹
                          const documentViewPicker =
                            new picker.DocumentViewPicker(this.getUIContext().getHostContext() as Context);
                          const documentSaveOptions = new picker.DocumentSaveOptions();
                          try {
                            documentSaveOptions.pickerMode = picker.DocumentPickerMode.DOWNLOAD;
                            let documentSaveResult: Array<string> = await documentViewPicker.save(documentSaveOptions)
                            // 开始保存
                            let uri = documentSaveResult[0];
                            logInfo(LogConstants.download,
                              '11111111:' + uri);

                            const cartoonPageFilePath =
                              new fileUri.FileUri(uri +
                                `/${this.cartoonDetailViewModel.data.title}/${item.title}`).path;

                            const cartoonPageFileParentPath =
                              new fileUri.FileUri(uri +
                                `/${this.cartoonDetailViewModel.data.title}`).path;
                            logInfo(LogConstants.download,
                              '222222222:' + cartoonPageFileParentPath);
                            fs.mkdirSync(cartoonPageFileParentPath)

                            logInfo(LogConstants.download,
                              '3333333:' + uri +
                                `/${this.cartoonDetailViewModel.data.title}`);
                            const file = fs.openSync(cartoonPageFilePath, fs.OpenMode.CREATE | fs.OpenMode.READ_WRITE);

                            fs.writeSync(file.fd, data);
                            fs.closeSync(file.fd);
                            logInfo(LogConstants.download,
                              'documentViewPicker.save succeed and uri is:' + uri);
                            ToastUtil.showShort("下载成功")
                          } catch (e) {
                            logInfo(LogConstants.download,
                              'documentViewPicker.save failed and error is:' + e);
                            ToastUtil.showShort("下载失败")
                          }
                        }
                      }, {
                        name: "分享",
                        handler: async (operate) => {
                          operate.close();
                          let downloadUrl = ResourceService.getInstance()
                            .getCartoonPageDownloadUrl({
                              id: showData.id
                            })
                          // 下载
                          let data = await ResourceService.getInstance()
                            .getResource(downloadUrl)
                          //保存临时位置
                          let uri =
                            await FileUtils.saveTempFile(WindowUtils.context, MD5.digestSync(downloadUrl) + ".jpg",
                              data)
                          //分享
                          ShareUtils.shareImage(WindowUtils.context, uri)

                        }
                      }, {
                        name: (item as CartoonPageShowVO).isFavorite === 1 ? "取消收藏" : "收藏",
                        handler: async (operate) => {
                          operate.close();
                          if ((item as CartoonPageShowVO).isFavorite === 1) {
                            let temp = (item as CartoonPageShowVO)
                            await UserFavoriteService.getInstance().cancelCartoonPage(temp.id)
                            temp.isFavorite = 0;
                          } else {
                            let temp = (item as CartoonPageShowVO)
                            await UserFavoriteService.getInstance().addCartoonPage(temp.id)
                            temp.isFavorite = 1;
                          }
                        }
                      }]);
                      DialogUtils.openSheetDialog(WindowUtils.getUiContext(), param)


                    }
                  })
                }
                .height(this.currentBreakpoint === 'sm' ? 180 : 250)
              }, (item: BaseEntityData) => JSON.stringify(item))
            }
            .columnsTemplate(this.currentBreakpoint === 'sm' ? '1fr 1fr 1fr' : '1fr 1fr 1fr 1fr 1fr')
            .columnsGap(10)
            .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
            .rowsGap(10)
            .scrollBar(BarState.Off)
            .height("100%")
            .width("100%")
            .padding({ top: 2, left: 16, right: 16 })
          }
        } else {
          GridCol({
            span: {
              xs: 12,
              sm: 12,
              md: 12,
              lg: 12
            },
            offset: 0,
            order: 0
          }) {
            Grid() {
              LazyForEach(this.cartoonDetailViewModel.episodeData, (item: BaseEntityData) => {
                GridItem() {
                  CartoonCard({ data: item as CartoonListResponseVO })
                }
                .height(this.currentBreakpoint === 'sm' ? 180 : 250)
              }, (item: BaseEntityData) => JSON.stringify(item))
            }
            .columnsTemplate(this.currentBreakpoint === 'sm' ? '1fr 1fr 1fr' : '1fr 1fr 1fr 1fr 1fr')
            .columnsGap(10)
            .nestedScroll({ scrollForward: NestedScrollMode.PARENT_FIRST, scrollBackward: NestedScrollMode.SELF_FIRST })
            .rowsGap(10)
            .scrollBar(BarState.Off)
            .height("100%")
            .width("100%")
            .padding({ top: 2, left: 16, right: 16 })
          }
        }
      }

    }
    .width("100%")
  }

  @Builder
  cartoonList(cartoonList: BaseDatasource<CartoonListResponseVO>) {
    List({ space: 5 }) {
      LazyForEach(cartoonList, (item: BaseEntityData) => {
        ListItem() {
          CartoonCard({ data: item as CartoonListResponseVO })
        }

        .padding(5)
        .width(this.currentBreakpoint === "sm" ? 130 : 180)
        .height("100%")
      }, (item: BaseEntityData) => JSON.stringify(item))
    }
    .scrollBar(BarState.Off)
    .width("100%")
    .height(this.currentBreakpoint === "sm" ? 200 : 300)
    .listDirection(Axis.Horizontal)
  }

  build() {

    BaseDetailPage({
      title: this.cartoonDetailViewModel.data.title,
      backgroundImageUrl: ResourceService.getInstance()
        .getCartoonPosterUrl({
          width: 1080,
          quality: 0.1,
          id: this.cartoonDetailViewModel.cartoonId,
          version: this.cartoonDetailViewModel.data.coverVersion
        }),
      detailBuilder: () => {
        this.wrapperContentBuilder();
      },
    })
      .width("100%")
      .height("100%")

  }
}


