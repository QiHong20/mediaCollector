import { CommonConstants } from '../common/CommonConstants';
import { curves } from '@kit.ArkUI';

import { BaseEntityData } from '../model/BaseData';
import { LogConstants } from '../common/LogConstants';
import { logInfo } from '../utils/LogUtils';

/**
 * Operation Status Enumeration
 */
enum OperationStatus {
  IDLE,
  PRESSING,
  MOVING,
  DROPPING,
  // DELETE
}

/**
 * List item toggle control
 */
@Observed
export abstract class ListExchangeCtrl<T extends BaseEntityData> {
  private modifier: ListItemModifier[] = [];
  //移动的item数量*item高度
  private dragRefOffset: number = 0;
  itemHeight: number = 200;
  //一个格子内的偏移量
  private offsetY: number = 0;
  private state: OperationStatus = OperationStatus.IDLE;
  scroller: Scroller = new Scroller()
  time: number = new Date().getTime();
  containerHeight: number = 500
  /**
   * 当前正在排序的库
   */
  private nowSortLibrary?: T;
  private isLongPress: boolean = false;

  abstract getData(): T[];

  protected initModifier() {
    this.modifier = []
    logInfo(LogConstants.component, `初始化 数据大小${this.getData().length}:${this.modifier.length} `)
    let count = this.getData().length - this.modifier.length
    for (let i = 0; i < count; i++) {
      this.modifier.push(new ListItemModifier());

    }
  }


  /**
   * Gets the properties of the ListItem
   * @param item
   * @returns Returns the custom property object
   */
  getModifier(item: T): ListItemModifier {
    const index: number = this.getData().findIndex((v: T) => v.id === item.id);
    return this.modifier[index];
  }

  getModifierIndex(item: T): number {
    return this.getData().findIndex((v: T) => v.id === item.id);
  }


  /**
   * 开始排序
   * @param item
   */
  startSort(item: T): void {
    this.nowSortLibrary = item;
    this.isLongPress = true;
    const modify = this.getModifier(item)
    this.dragRefOffset = 0;
    animateTo({ curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION }, () => {
      this.state = OperationStatus.PRESSING;
      logInfo(LogConstants.component, `modifier is ${JSON.stringify(modify)}`)
      modify.hasShadow = true;
      modify.scale = 1.04;
    })
  }


  /**
   * 排序时移动
   * @param item
   * @param offsetY 当前拖动的y向量
   */
  sortMove(item: T, event: GestureEvent): void {
    let offsetY = event.offsetY
    // Get the index of the current component
    const index: number = this.getModifierIndex(item);

    this.offsetY = offsetY - this.dragRefOffset;
    this.modifier[index].offsetY = this.offsetY;
    const direction: number = this.offsetY > 0 ? 1 : -1;
    // Animation of zooming out and restoring the covered sub-component when dragging is triggered
    const curveValue: ICurve = curves.initCurve(Curve.Sharp);
    const value: number = curveValue.interpolate(Math.abs(this.offsetY) / this.itemHeight);
    // Calculate Scaling
    const shrinkScale: number = 1 - value / 10;
    if (index < this.modifier.length - 1) {
      this.modifier[index + 1].scale = direction > 0 ? shrinkScale : 1;
    }
    if (index > 0) {
      this.modifier[index - 1].scale = direction > 0 ? 1 : shrinkScale;
    }
    // TODO 不能超过边缘
    // TODO 边缘时向上移动

    let targetAreaPositionY = event.target.area.position.y as number

    logInfo(LogConstants.component,
      `开始排序,相对当前index偏移Y is ${this.offsetY} this.dragRefOffset is ${this.dragRefOffset} 与起始点OffsetY is ${event.offsetY} 当前item的Y坐标 is ${targetAreaPositionY}    event.target.area.height is ${event.target.area.height} `)

    //超过最上面边界时处理
    if (targetAreaPositionY && targetAreaPositionY < 0) {
      animateTo({ curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION }, () => {

        if ((new Date().getTime() - this.time) > 500) {
          this.time = new Date().getTime()
          let scrollerMoveY = -1 * Math.min(this.itemHeight, Math.abs(targetAreaPositionY as number))
          logInfo(LogConstants.component, `开始排序,scrollerMoveY is ${scrollerMoveY}}`)
          this.scroller.scrollBy(0, scrollerMoveY)
          this.dragRefOffset -= scrollerMoveY
        }
      })
    }
    if ((targetAreaPositionY + this.itemHeight) > this.containerHeight) {
      animateTo({ curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION }, () => {

        if ((new Date().getTime() - this.time) > 500) {
          this.time = new Date().getTime()
          let scrollerMoveY =
            Math.min(this.itemHeight, Math.abs(this.itemHeight - (targetAreaPositionY % this.itemHeight)))
          logInfo(LogConstants.component, `开始排序,scrollerMoveY is ${scrollerMoveY}}`)
          this.scroller.scrollBy(0, scrollerMoveY)
          this.dragRefOffset -= scrollerMoveY
        }
      })
    }
    // let rectResult=this.scroller.getItemRect(index)

    // info(LogConstants.component,`当前rectResult,x is ${rectResult.x}  y is ${rectResult.y} width is ${rectResult.width} height is ${rectResult.height}`)


    //偏移量超过高度一半时，发生位移
    if (Math.abs(this.offsetY) > this.itemHeight / 2) {
      if (index + direction < 0 || index + direction >= (this.getData().length)) {
        return;
      }

      animateTo({ curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION }, () => {
        this.offsetY -= direction * this.itemHeight;
        this.dragRefOffset += direction * this.itemHeight;
        this.modifier[index].offsetY = this.offsetY;
        this.changeItem(index, index + direction);
      })


    }
  }

  isSorting() {
    return this.isLongPress === true;
  }

  sortDrop(item: T): void {
    logInfo(LogConstants.component, `onDrop drop`);
    const index: number = this.getModifierIndex(item);
    this.dragRefOffset = 0;
    this.offsetY = 0;
    this.isLongPress = false;
    /**
     * Resumes the zoomed-out subcomponent that is being dragged and provides the animation
     * Construct an interpolator spring curve object
     * Initial velocity is 0,Quality is 1,Stiffness is 400,Damping is 38
     */
    animateTo({ curve: curves.interpolatingSpring(0, 1, 400, 38) }, () => {
      this.state = OperationStatus.DROPPING;
      if (index < this.modifier.length - 1) {
        this.modifier[index + 1].scale = 1;
      }
      if (index > 0) {
        this.modifier[index - 1].scale = 1;
      }
    })


    /**
     * Restores the zoom-in and shadow effects of the dragged subcomponent and provides animations
     * Construct an interpolator spring curve object
     * Initial velocity is 14,Quality is 1,Stiffness is 170,Damping is 17
     */
    animateTo({ curve: curves.interpolatingSpring(14, 1, 170, 17) }, () => {
      this.state = OperationStatus.IDLE;
      this.modifier[index].hasShadow = false;
      this.modifier[index].scale = 1;
      this.modifier[index].offsetY = 0;
    })
    logInfo(LogConstants.component, `onDrop end`);

    //上传配置
    this.onListExchangeEnded(index)

  }

  abstract onListExchangeEnded(index: number);
  /**
   * ListItem Swap Position
   * @param index
   * @param newIndex
   */
  changeItem(index: number, newIndex: number): void {
    const tmp: T[] = this.getData().splice(index, 1);
    this.getData().splice(newIndex, 0, tmp[0]);
    const tmp2: ListItemModifier[] = this.modifier.splice(index, 1);
    this.modifier.splice(newIndex, 0, tmp2[0]);
  }

  //
  // /**
  //  * Delete List Item
  //  * @param item
  //  */
  // deleteItem(item: T): void {
  //   const index: number = this.deductionData.indexOf(item);
  //   this.dragRefOffset = 0;
  //   animateTo({
  //     curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION, onFinish: () => {
  //       animateTo({
  //         curve: Curve.Friction, duration: CommonConstants.ANIMATE_DURATION, onFinish: () => {
  //           this.state = OperationStatus.IDLE;
  //         }
  //       }, () => {
  //         this.modifier.splice(index, 1);
  //         this.deductionData.splice(index, 1);
  //       })
  //     }
  //   }, () => {
  //     this.state = OperationStatus.DELETE;
  //     this.modifier[index].offsetX = CommonConstants.LIST_ITEM_LEFT_OFFSET;
  //     this.modifier[index].opacity = 0;
  //   })
  // }
}

/**
 * Custom Attribute Modifiers
 */
export class ListItemModifier implements AttributeModifier<ListItemAttribute> {
  public hasShadow: boolean = false;
  public isDeleted: boolean = false;
  public scale: number = 1;
  public offsetY: number = 0;
  public offsetX: number = 0;
  public opacity: number = 1;
  public static instance: ListItemModifier | null = null;

  public static getInstance(): ListItemModifier {
    if (!ListItemModifier.instance) {
      ListItemModifier.instance = new ListItemModifier();
    }
    return ListItemModifier.instance;
  }

  /**
   * Defines the style of a component in normal state.
   * @param instance
   */
  applyNormalAttribute(instance: ListItemAttribute): void {
    if (this.hasShadow) {
      instance.shadow({
        radius: 70,
        color: "#fff"
      });
      instance.zIndex(1);
      instance.opacity(0.5);
    } else {
      instance.opacity(1);
    }
    instance.translate({ x: this.offsetX, y: this.offsetY });
    instance.scale({ x: this.scale, y: this.scale });
  }
}