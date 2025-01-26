

export class MatchLabelModifier implements AttributeModifier<TextAttribute> {
  applyNormalAttribute(instance: TextAttribute): void {
    instance
      .fontSize(14)
      .fontColor("#ffd9d9d9")
  }
}



