export interface ViewLogPageRequestVO {
  movieId?: number
  tvId?: number
  tvSeasonId?: number
  tvEpisodeId?: number
  cartoonId?: number
  movieFileId?: number
  page?: number
  pageSize?: number
}

export interface ViewLogPageResponseVO {
  /**
   * 观看时间
   */
  startTime: Date;

  /**
   * 结束时间
   */
  endTime: Date;

  username: string;

  /**
   * 观看的秒数
   */
  viewedSeconds: number;

  /**
   * 平台
   */
  platform: string;

  /**
   * 设备名称
   */
  deviceName: string;

  os: string;
}