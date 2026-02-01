@Observed
export class DownloadTaskListResponseVO {
  id: number = 0;
  /**
   * DOWNLOADING
   * SEEDING
   * CHECKING_FILES
   */
  torrentState: string = '';
  /**
   * 下载保存路径
   */
  downloadPath: string = '';
  /**
   * 下载进度0-1
   */
  progress: number = 0;
  connections: number = 0;
  seeds: number = 0;
  checkFileProgress: number = 0;
  /**
   * 下载速度(B/s)
   */
  downloadSpeed: number = 0;
  uploadSpeed: number = 0;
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
  needDownloadFileSize: number = 0;
  /**
   * 文件数量
   */
  fileCount: number = 0;
  needDownloadFileCount: number = 0;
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
  magnetUrl?: string;
  torrentData?: string;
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
  magnetUrl: string = '';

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
  downloadFileCount: number = 0;
  fileList: DownloadFileInfoVO[] = []
  fileTree: TreeDownloadFileInfo[] = []
}

@Observed
export class TreeDownloadFileInfo {
  id: string = '';
  isFile: boolean = false;
  /** 文件夹为空 */
  index: number = 0;
  fileSize: number = 0;
  needDownload: boolean = true;
  path: string = '';
  open: boolean = true;
  /**
   * 选择状态  0 未选择 1 已选择  2 部分选择
   */
  selectStatus: number = 1;
  /** 是否顶层 */
  children: TreeDownloadFileInfo[] = [];
  /**
   * 父节点
   */
  parent?: TreeDownloadFileInfo;
  selectedFileCount: number = 0;
  itemCount: number = 0;

  selectAll(needCheckStatus = true) {
    this.selectStatus = 1
    if (this.isFile) {
      this.selectedFileCount = 1;
      this.itemCount = 1;
    }


    this.children.forEach(v => {
      v.selectAll()
    })
    if (needCheckStatus) {
      this.parent?.checkStatus()
    }
  }

  unselectAll(needCheckStatus = true) {
    this.selectStatus = 0
    if (this.isFile) {
      this.selectedFileCount = 0
      this.itemCount = 1;
    }

    this.children.forEach(v => {
      v.unselectAll()
    })
    if (needCheckStatus) {
      this.parent?.checkStatus()
    }


  }

  //检查当前状态
  checkStatus() {
    let selectedAmount = this.children.filter(v => v.selectStatus === 1).length
    this.selectedFileCount =
      this.children.map(v => v.selectedFileCount).reduce((sum, current) => sum + current, 0);
    this.itemCount =
      this.children.map(v => v.itemCount).reduce((sum, current) => sum + current, 0);
    let allAmount = this.children.length
    if (selectedAmount === 0) {
      this.selectStatus = 0
    } else if (selectedAmount === allAmount) {
      this.selectStatus = 1
    } else {
      this.selectStatus = 2
    }
    this.parent?.checkStatus()

  }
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
export class DownloadTaskNoticeVO {
  infoHash: string = '';
  progress: number = 0;
  name: string = '';
  downloadSpeed: number = 0;
  uploadSpeed: number = 0;
  checkFileProgress: number = 0;
  uploaded: number = 0;
  downloaded: number = 0;
  completeFileCount: number = 0;
  connections: number = 0;
  pieces: number = 0;
  seeds: number = 0;
  peers: number = 0;
  fileCount: number = 0;
  needDownloadFileCount: number = 0;
  needDownloadFileSize: number = 0;
  torrentState: string = '';
}


@Observed
export class AddDownloadTaskRequestVO {
  /**
   * 下载URL（不可为空）
   */
  magnetUrl?: string = '';
  /**
   * torrent file base64
   */
  torrentData?: string = '';
  /**
   * 文件列表 ,文件index
   */
  fileList: number[] = [];
  libraryId: number = 0;
  downloadPath?: string;
}

@Observed
export class DownloadTaskFileInfoVO {
  id: number = 0; // Long in Java -> number in TS (or bigint if very large numbers are needed)

  /**
   * 任务的hash
   */
  infoHash: string = ''
  /**
   * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
   */
  status: number = 0;
  /**
   * 下载保存路径
   */
  downloadPath: string = ''
  /**
   * 下载进度0-1
   */
  progress: number = 0;
  /**
   * Mapped to database column "index"
   */
  index: number = 0;
  fileSize: number = 0;
  /**
   * 已下载量(字节)
   */
  downloaded: number = 0;
  /**
   * 资源路径
   */
  filePath: string = '';
  /**
   * 文件名称
   */
  fileName: string = '';
  /**
   * 完成时间
   */
  completeTime: string = ''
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
  totalUpload: number = 0;
  /**
   * 分享率
   */
  shareRatio: number = 0.0;

  /**
   * 连接数量
   */
  connectionAmount: number = 0;
  /**
   * 进度(0-1)
   */
  progress: number = 0;
  fileList: DownloadTaskFileInfoVO[] = []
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