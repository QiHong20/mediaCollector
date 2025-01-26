import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const actorConfigXs: EntityConfig = {
  line: new LineConfig(100, 150),
  grid: new GridConfig('1fr 1fr 1fr', 180)
}
const actorConfigSm: EntityConfig = actorConfigXs
const actorConfigMd: EntityConfig = {
  line: new LineConfig(100, 150),
  grid: new GridConfig('1fr 1fr 1fr', 180)
}
const actorConfigLg: EntityConfig = actorConfigMd

export {
  actorConfigXs, actorConfigSm, actorConfigMd, actorConfigLg
}

