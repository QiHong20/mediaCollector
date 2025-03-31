export class EditLabelModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#ffbababa")
      .width("100%")
      .textAlign(TextAlign.Start)
  }
}


export class EditValueModifier implements AttributeModifier<TextInputAttribute> {
  applyNormalAttribute(instance: TextInputAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#fff")
      .placeholderColor("#fff")
      .backgroundColor($r("app.color.background_color1"))
      .width("100%")
      .textAlign(TextAlign.Start)
  }
}


export class EditAreaValueModifier implements AttributeModifier<TextAreaAttribute> {
  applyNormalAttribute(instance: TextAreaAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#fff")
      .backgroundColor($r("app.color.background_color1"))
      .width("100%")
      .textAlign(TextAlign.Start)
  }
}

