import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const tvSeasonConfigXs: EntityConfig = {

  line: new LineConfig(150, 180),
  grid: new GridConfig('1fr 1fr', 180)
}
const tvSeasonConfigSm: EntityConfig = tvSeasonConfigXs
const tvSeasonConfigMd: EntityConfig = {
  line: new LineConfig(150, 230),
  grid: new GridConfig('1fr 1fr 1fr 1fr', 180)
}
const tvSeasonConfigLg: EntityConfig = tvSeasonConfigMd

export {
  tvSeasonConfigXs, tvSeasonConfigSm, tvSeasonConfigMd, tvSeasonConfigLg
}

