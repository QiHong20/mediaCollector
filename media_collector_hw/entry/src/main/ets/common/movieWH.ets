import { EntityConfig, GridConfig, LineConfig } from './BoxType'
const movieConfigXs: EntityConfig = {
  line: new LineConfig(120, 220),
  grid: new GridConfig('1fr 1fr 1fr', 220)
}
const movieConfigSm: EntityConfig = movieConfigXs
const movieConfigMd: EntityConfig = {
  line: new LineConfig(140, 250),
  grid: new GridConfig('1fr 1fr 1fr 1fr 1fr', 250)
}
const movieConfigLg: EntityConfig = {
  line: new LineConfig(140, 250),
  grid: new GridConfig('1fr 1fr 1fr 1fr 1fr 1fr 1fr', 350)
}

export {
  movieConfigXs, movieConfigSm, movieConfigMd, movieConfigLg
}

