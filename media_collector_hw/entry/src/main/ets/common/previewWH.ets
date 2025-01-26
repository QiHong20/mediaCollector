import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const previewConfigXs: EntityConfig = {
  line: new LineConfig(200, 120),
  grid: new GridConfig('1fr 1fr', 100)
}
const previewConfigSm: EntityConfig = previewConfigXs
const previewConfigMd: EntityConfig = {
  line: new LineConfig(300, 150),
  grid: new GridConfig('1fr 1fr 1fr', 100)
}
const previewConfigLg: EntityConfig = previewConfigMd

export {
  previewConfigXs, previewConfigSm, previewConfigMd, previewConfigLg
}

