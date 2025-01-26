export interface NameCloudReportVO {
  amount: number;
  name: string;
}


export interface NameCloudRequestVO {
  /**
   *   MOVIE(1, "电影"),
   CARTOON(2, "漫画"),
   CARTOON_PAGE(22, "漫画页"),
   TV(3, "电视剧"),
   MUSIC(4, "音乐");
   */
  libraryType: number;
  type: string;
  libraryId?: number
}
