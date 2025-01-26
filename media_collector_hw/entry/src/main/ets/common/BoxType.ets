export interface BoxConfig {
  xs: BoxConfigType;
  sm: BoxConfigType;
  md: BoxConfigType;
  lg: BoxConfigType;
}

export interface BoxConfigType {
  actor: EntityConfig
  movie: EntityConfig
  collection: EntityConfig
  tv: EntityConfig
  preview: EntityConfig
  match: EntityConfig
  library: EntityConfig
  batchRename: EntityConfig
  cartoon: EntityConfig
  tvEpisode: EntityConfig
  tvSeason: EntityConfig
}

export interface EntityConfig {
  line: LineConfig
  grid: GridConfig
}

export class GridConfig {
  columnsTemplate: string
  height: number
  columnsGap: number
  rowsGap: number

  constructor(columnsTemplate: string, height: number, columnsGap: number = 10, rowsGap: number = 20) {
    this.columnsTemplate = columnsTemplate;
    this.height = height;
    this.columnsGap = columnsGap;
    this.rowsGap = rowsGap;
  }
}

export class LineConfig {
  width: number
  height: number
  space: number

  constructor(width: number, height: number, space: number = 10) {
    this.width = width;
    this.height = height;
    this.space = space;
  }
}
