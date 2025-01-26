@Observed
export class MatchListResponseVO {
  /**
   * 标题
   */
  title: string = '';
  /**
   * 简介
   */
  overview: string = '';
  /**
   * 年份
   */
  year: string = '';
  posterUrl: string = '';
  scraperType: number = 0;
  /**
   * 列表id 通过url解析出来的 目标原网站的id
   */
  matchId: string = '';
  url: string = '';
}

export interface MatchListRequestVO {
  /**
   * 电影名称
   */
  title?: string;

  /**
   * 影片类型
   */
  scraperType: number;
  page?: number;
  date?: string;
}



export interface MatchBindRequestVO {
  id: number

  matchId: string;
  /**
   * 影片类型
   */
  scraperType: number;
  attach?: string;
}


export class ScraperListResponseVO {
  type: number = -1;
  name: string = '';
}