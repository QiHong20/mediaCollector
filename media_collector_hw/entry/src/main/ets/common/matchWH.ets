import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const matchConfigXs: EntityConfig = {
  line: new LineConfig(200, 120),
  grid: new GridConfig('1fr', 100)
}
const matchConfigSm: EntityConfig = matchConfigXs
const matchConfigMd: EntityConfig = {
  line: new LineConfig(300, 150),
  grid: new GridConfig('1fr 1fr', 150)
}
const matchConfigLg: EntityConfig = matchConfigMd

export {
  matchConfigXs, matchConfigSm, matchConfigMd, matchConfigLg
}

