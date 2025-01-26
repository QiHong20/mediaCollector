export class CardTitleModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .maxLines(1)
      .width("100%")
      .fontSize(14)
      .textOverflow({ overflow: TextOverflow.Ellipsis })
      .wordBreak(WordBreak.BREAK_ALL)
      .textAlign(TextAlign.Start)
      .fontColor($r("app.color.text_color_main"))
  }
}


export class CardSecondLineModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .maxLines(1)
      .width("100%")
      .fontSize(12)
      .textOverflow({ overflow: TextOverflow.Ellipsis })
      .wordBreak(WordBreak.BREAK_ALL)
      .textAlign(TextAlign.Start)
      .fontColor($r("app.color.text_color_remark"))
  }
}

export class CardThirdLineModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .maxLines(1)
      .width("100%")
      .fontSize(12)
      .textOverflow({ overflow: TextOverflow.Ellipsis })
      .wordBreak(WordBreak.BREAK_ALL)
      .textAlign(TextAlign.Start)
      .fontColor($r("app.color.text_color_remark"))
  }
}