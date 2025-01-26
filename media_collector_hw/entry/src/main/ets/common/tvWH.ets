import { EntityConfig, GridConfig, LineConfig } from './BoxType'
const tvConfigXs: EntityConfig = {
  line: new LineConfig(150, 180),
  grid: new GridConfig('1fr 1fr 1fr', 180)
}
const tvConfigSm: EntityConfig = tvConfigXs
const tvConfigMd: EntityConfig = {
  line: new LineConfig(180, 250),
  grid:
  new GridConfig('1fr 1fr 1fr 1fr 1fr', 250)
}
const tvConfigLg: EntityConfig = tvConfigMd

export {
  tvConfigXs, tvConfigSm, tvConfigMd, tvConfigLg
}

