import { EntityConfig, GridConfig, LineConfig } from './BoxType'
const cartoonConfigXs: EntityConfig = {
  line: new LineConfig(150, 180),
  grid: new GridConfig('1fr 1fr 1fr', 180)
}
const cartoonConfigSm: EntityConfig = cartoonConfigXs
const cartoonConfigMd: EntityConfig = {
  line: new LineConfig(180, 250),
  grid:
  new GridConfig('1fr 1fr 1fr 1fr 1fr', 250)
}
const cartoonConfigLg: EntityConfig = cartoonConfigMd

export {
  cartoonConfigXs, cartoonConfigSm, cartoonConfigMd, cartoonConfigLg
}

