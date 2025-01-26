import { EntityConfig, GridConfig, LineConfig } from './BoxType'

const batchRenameConfigXs: EntityConfig = {
  line: new LineConfig(200, 120),
  grid: new GridConfig('1fr', 150)
}
const batchRenameConfigSm: EntityConfig = batchRenameConfigXs
const batchRenameConfigMd: EntityConfig = {
  line: new LineConfig(300, 150),
  grid: new GridConfig('1fr 1fr', 150)
}
const batchRenameConfigLg: EntityConfig = batchRenameConfigMd

export {
  batchRenameConfigXs, batchRenameConfigSm, batchRenameConfigMd, batchRenameConfigLg
}

