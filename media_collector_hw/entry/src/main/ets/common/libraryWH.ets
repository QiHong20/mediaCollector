import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const libraryConfigXs: EntityConfig = {
  line: new LineConfig(200, 120),
  grid: new GridConfig('1fr', 120)
}
const libraryConfigSm: EntityConfig = libraryConfigXs
const libraryConfigMd: EntityConfig = {
  line: new LineConfig(300, 150),
  grid: new GridConfig('1fr 1fr', 120)
}
const libraryConfigLg: EntityConfig = libraryConfigMd

export {
  libraryConfigXs, libraryConfigSm, libraryConfigMd, libraryConfigLg
}

