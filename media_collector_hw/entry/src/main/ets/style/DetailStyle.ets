import { LogConstants } from '../common/LogConstants'
import { ColorUtils } from '../utils/ColorUtils'
import { logInfo } from '../utils/LogUtils'

export class DetailPlotModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#fff")
  }
}


export class DetailLabelModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#fff")
  }
}


export class DetailValueModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#fff")
  }
}

export class DetailValueRandomColorModifier implements AttributeModifier<TextAttribute> {
  txtColor: string = 'rgb(255,0,0)'

  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor(this.txtColor)
    // .backgroundColor(this.bgColor)
  }

  constructor(id: number | string) {
    this.txtColor = ColorUtils.randomColor(id)
    logInfo(LogConstants.system, `generate color ${id} to ${this.txtColor}`)
  }
}

