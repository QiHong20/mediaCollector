import { EntityConfig, GridConfig, LineConfig } from './BoxType'
const tvEpisodeConfigXs: EntityConfig = {

  line: new LineConfig(100, 150),
  grid: new GridConfig('1fr 1fr', 180)
}
const tvEpisodeConfigSm: EntityConfig = tvEpisodeConfigXs
const tvEpisodeConfigMd: EntityConfig = {
  line: new LineConfig(100, 150),
  grid: new GridConfig('1fr 1fr 1fr 1fr 1fr', 180)
}
const tvEpisodeConfigLg: EntityConfig = tvEpisodeConfigMd

export {
  tvEpisodeConfigXs, tvEpisodeConfigSm, tvEpisodeConfigMd, tvEpisodeConfigLg
}

