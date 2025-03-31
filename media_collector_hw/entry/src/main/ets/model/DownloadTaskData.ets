@Observed
export class DownloadTaskListResponseVO {
  id: number = 0;
  /**
   * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
   */
  status: number = 0;
  /**
   * 下载保存路径
   */
  downloadPath: string = '';
  /**
   * 下载进度0-1
   */
  progress: number = 0;
  /**
   * 下载速度(B/s)
   */
  downloadSpeed: number = 0;
  /**
   * 已上传量(字节)
   */
  uploaded: number = 0;
  /**
   * 每个块的大小
   */
  pieceLength: number = 0;
  /**
   * 总共的块数量
   */
  pieceAmount: number = 0;
  /**
   * 已下载量(字节)
   */
  downloaded: number = 0;
  /**
   * 当前连接的对等节点数
   */
  peers: number = 0;
  /**
   * 当前种子数
   */
  seeders: number = 0;
  /**
   * 磁力链的info_hash，40字符SHA1值
   */
  infoHash: string = '';
  /**
   * 资源名称
   */
  name: string = '';
  /**
   * 类型 1 磁力链  2 torrent
   */
  type: number = 0;
  // /**
  //  * 原始磁力链
  //  */
  // magnetUrl: string = '';
  /**
   * 总大小(字节)
   */
  totalSize: number = 0;
  /**
   * 文件数量
   */
  fileCount: number = 0;
  /**
   * 已完成文件数量
   */
  completeFileCount: number = 0;
  /**
   * 资源描述
   */
  description: string = '';
  /**
   * 创建时间
   */
  createTime: string = '';
  /**
   * 更新时间
   */
  updateTime: string = '';
  /**
   * 完成时间
   */
  completeTime: string = '';
}

export interface DownloadTaskListRequestVO {
  keyword?: string;
}

export interface InfoDownloadTaskRequestVO {
  url?: string;
}



@Observed
export class DownloadTaskInfoResponseVO {
  /**
   * 是否已存在
   */
  isExist: boolean = false;
  /**
   * 已上传量(字节)
   */
  uploaded: number = 0;
  /**
   * 每个块的大小
   */
  pieceLength: number = 0;
  /**
   * 总共的块数量
   */
  pieceAmount: number = 0;
  /**
   * 磁力链的info_hash，40字符SHA1值
   */
  infoHash: string = '';
  /**
   * 资源名称
   */
  name: string = '';
  /**
   * 总大小(字节)
   */
  totalSize: number = 0;
  /**
   * 文件数量
   */
  fileCount: number = 0;
  fileList: DownloadFileInfoVO[] = []
}

@Observed
export class DownloadFileInfoVO {
  /**
   * 文件索引
   */
  index: number = 0;
  /**
   * 文件路径
   */
  path: string = '';
  /**
   * 是否需要下载
   */
  needDownload: boolean = true;
  /**
   * 文件大小(字节)
   */
  fileSize: number = 0;
}

@Observed
export class AddDownloadTaskRequestVO {
  /**
   * 下载URL（不可为空）
   */
  url: string = '';
  /**
   * 文件列表
   */
  fileList: string[] = [];
}

@Observed
export class CurrentTaskInfoVO {
  /**
   * 对等节点数量
   */
  peerAmount: number = 0;
  /**
   * 种子节点数量
   */
  seedAmount: number = 0;
  /**
   * 已完成块数量
   */
  pieceAmount: number = 0;
  /**
   * 已完成数量
   */
  completeAmount: number = 0;
  /**
   * 已上传量
   */
  uploadAmount: number = 0;
  /**
   * 连接数量
   */
  connectionAmount: number = 0;
  /**
   * 进度(0-1)
   */
  progress: number = 0;
}

export interface OperateDownloadTaskRequestVO {
  taskId: number
}

export interface DeleteDownloadTaskRequestVO {
  taskId: number
  needDeleteFiles: boolean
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