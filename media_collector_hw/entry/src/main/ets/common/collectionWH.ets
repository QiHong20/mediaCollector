import { EntityConfig, GridConfig, LineConfig } from './BoxType'
const collectionConfigXs: EntityConfig = {
  line: new LineConfig(150, 180),
  grid: new GridConfig('1fr 1fr 1fr', 180)
}
const collectionConfigSm: EntityConfig = collectionConfigXs
const collectionConfigMd: EntityConfig = {
  line: new LineConfig(180, 250),
  grid: new GridConfig('1fr 1fr 1fr 1fr 1fr', 250, 10, 20)
}
const collectionConfigLg: EntityConfig = collectionConfigMd

export {
  collectionConfigXs, collectionConfigSm, collectionConfigMd, collectionConfigLg
}

