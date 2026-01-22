/* 大小写字母 */
export function awaitTime(time) {
    return new Promise(resolve => {
        setTimeout(() => {
            resolve()
        }, time);
    })
}

export function secondToTimePretty(seconds) {
    if (!seconds) {
        return ""
    }
    let hours = Math.floor(seconds / (60 * 60));
    let hoursStr = hours <= 0 ? '' : hours + '小时';
    let minus = Math.floor(seconds / 60 % 60)
    let minusStr = minus <= 0 ? '' : minus + '分钟';

    let second = Math.floor(seconds % 60)
    let secondsStr = second <= 0 ? '' : second + '秒';

    return hoursStr + minusStr + secondsStr;
}

export function isAndroid() {
    return /Android/i.test(navigator.userAgent);
}

export function isPC() {
    return !isAndroid() && !/iPhone|iPad|iPod/i.test(navigator.userAgent);
}

export function secondToTime(curr) {

    console.debug(curr);
    let hours = Math.floor(curr / 60 / 60)
    let hoursStr = hours <= 0 ? '' : hours + ':';
    let minus = Math.floor((curr % (60 * 60)) / 60)
    let minusStr = minus <= 0 ? '00:' : (minus + ':').padStart(3, '0')
    let seconds = curr % 60
    let secondsStr = seconds <= 0 ? '00' : (Math.floor(seconds).toString()).padStart(2, '0')
    console.debug(curr, hoursStr + minusStr + secondsStr)
    return hoursStr + minusStr + secondsStr;
}

export function minutesToTime(curr) {
    if (!curr) {
        return ""
    }
    let hours = Math.floor(curr / 60);
    let hoursStr = hours <= 0 ? '' : hours + '小时';
    let minus = Math.floor(curr % 60)
    let minusStr = minus <= 0 ? '' : minus + '分钟';

    return hoursStr + minusStr;
}

export function byteAmountToPretty(amount) {
    let tail = ["B", "KB", "MB", "GB", "TB"];
    if (amount === 0) {
        return "0KB"
    }
    if (!amount) {
        return "未知";
    }
    let num = parseInt(amount);
    let index = 0;
    while (true) {
        if (num < 1024) {
            return num.toFixed(2) + tail[index];
        } else {
            num /= 1024;
            index++;
        }
    }


}

export const DEFAULT_CARTOON_DETAIL = {
    id: null,
    authorList: [],
    pageList: [],
    type: null,
    nHentaiId: null,
    pageAmount: null,
    childAmount: null,
    coverUrl: null,
    jmttId: null,
    sameAuthorList: {
        authorId: null,
        authorName: null,
        cartoonList: []
    },

    episodeList: [],
    sameNameList: [],
    relationList: [],
    tagList: [],
    userRate: 0.0,
    posterUrl: null,
    previewUrl: null,
    title: null,
    edit: false,
    viewed: null,
    lastViewTime: null,
    episodeName: null,
    coverVersion: 1,
};
export const DEFAULT_TV_DETAIL = {
    id: null,
    libraryId: null,
    genres: [],
    tagList: [],
    tags: [],
    collections: [],
    movieFiles: [{id: 1, type: 3, filePath: "1234"}],
    parentFilePath: null,
    newParentFilePath: null,
    outline: null,
    title: null,
    originalTitle: null,
    lastViewPoint: 0,
    userRate: 0.0,
    tmdbRate: null,
    imdbRate: null,
    doubanRate: null,
    viewed: null,
    plot: null,
    sameNameList: [],
    relationList: [],
    actorShowList: [],
    lastViewTime: null,
    premiered: null,
    seasons: [],
    studio: [],
    producer: [],
    gechuId: null,
    posterUrl: null,
    backgroundUrl: null,
    videoId: null,
    tmdbId: null,


    previewUrl: null,
};
export const DEFAULT_TV_SEASON_DETAIL = {
    id: null,
    tvId: null,
    libraryId: null,
    genres: [],
    tagList: [],
    seasons: [],
    index: null,
    tags: [],
    collections: [],
    actorShowList: [],
    movieFiles: [{id: 1, type: 3, filePath: "1234"}],
    parentFilePath: null,
    newParentFilePath: null,
    outline: null,
    title: null,
    originalTitle: null,
    lastViewPoint: 0,
    userRate: 0.0,
    viewed: null,
    plot: null,
    lastViewTime: null,
    premiered: null,
    episodes: [],
    studio: [],
    producer: [],
    gechuId: null,
    posterUrl: null,
    backgroundUrl: null,
    videoId: null,
    tmdbId: null,
    previewUrl: null,
    previewGifUrl: null,
};


export const DEFAULT_TV_EPISODE_DETAIL = {
    id: null,
    libraryId: null,
    genres: [],
    tagList: [],
    tags: [],
    collections: [],
    previewList: [],
    actorShowList: [],
    movieFiles: [{id: 1, type: 3, filePath: "1234"}],
    tvSeasonInfo: {number: null},
    tvInfo: {title: null},
    parentFilePath: null,
    newParentFilePath: null,
    outline: null,
    title: null,
    originalTitle: null,
    lastViewPoint: 0,
    userRate: 0.0,
    viewed: null,
    plot: null,
    lastViewTime: null,
    premiered: null,
    episodes: [],
    studio: [],
    producer: [],
    gechuId: null,
    posterUrl: null,
    imageUrl: null,
    backgroundUrl: null,
    videoId: null,
    tmdbId: null,

    previewUrl: null,
    videoFileId: null,
    viewedPercent: null
};
export const DEFAULT_LIBRARY_DETAIL = {
    id: null,
    name: null,
    filePathList: [],
    uploadFilePath: null,
    downloadFilePath: null,
    cacheFilePath: null,
    type: null,
    queryMode: null,
    posterRate: null,
};
export const DEFAULT_COLLECTION_DETAIL = {
    id: null,
    name: null,
    isAutoCollect: null,
    rule: {},
};
export const DEFAULT_ACTOR_DETAIL = {
    id: null,
    name: null,
    originalName: null,
}
export const DEFAULT_DOWNLOAD_TASK = {
    id: null,
    /**
     * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
     */
    status: 0,
    state: '',
    torrentState: '',
    seeding: false,
    /**
     * 下载保存路径
     */
    downloadPath: null,
    /**
     * 下载进度0-1
     */
    progress: 0,
    /**
     * 是否已完成
     */
    finished: 0,
    /**
     * 下载速度(B/s)
     */
    downloadSpeed: 0,
    checkFileProgress: 0,
    uploadSpeed: 0,
    /**
     * 已上传量(字节)
     */
    uploaded: 0,
    /**
     * 每个块的大小
     */
    pieceLength: 0,
    /**
     * 总共的块数量
     */
    pieceAmount: 0,
    /**
     * 正在下载的块索引列表
     */
    downloadingPieces: [],
    /**
     * 已完成的块索引列表
     */
    downloadDonePieces: [],
    /**
     * 已下载量(字节)
     */
    downloaded: 0,
    /**
     * 当前连接的对等节点数
     */
    peers: 0,
    uploads: 0,
    seeds: null,
    complete: null,
    pieces: null,
    connections: null,
    incomplete: null,
    /**
     * 当前种子数
     */
    seeders: null,
    /**
     * 磁力链的info_hash，40字符SHA1值
     */
    infoHash: null,
    /**
     * 资源名称
     */
    name: null,
    /**
     * 类型 1 磁力链  2 torrent
     */
    type: 1,
    // /**
    //  * 原始磁力链
    //  */
    // magnetUrl: null
    /**
     * 总大小(字节)
     */
    totalSize: 0,
    needDownloadFileSize: 0,
    /**
     * 文件数量
     */
    fileCount: 0,
    needDownloadFileCount: 0,
    /**
     * 已完成文件数量
     */
    completeFileCount: 0,
    /**
     * 资源描述
     */
    description: null,
    /**
     * 创建时间
     */
    createTime: null,
    /**
     * 更新时间
     */
    updateTime: null,
    /**
     * 完成时间
     */
    completeTime: null
}
export const DEFAULT_MOVIE_DETAIL = {
    id: null,
    libraryId: null,
    genres: [],
    backgroundVersion: 1,
    viewConfig: null,
    time: null,
    videoFileId: null,
    posterVersion: 1,
    extendProperty: null,
    tagList: [],
    originalLanguageName: null,
    originalLanguage: null,
    tags: [],
    collections: [],
    actorShowList: [],
    relationMovieList: [],
    sameNameMovieList: [],
    sameCollectionMovieList: [],
    previewList: [],
    moreActorMovieList: {
        actorId: null,
        actorName: null,
        movieList: []
    },
    movieFiles: [{id: 1, type: 3, filePath: "1234"}],
    parentFilePath: null,
    newParentFilePath: null,
    outline: null,
    title: null,
    originalTitle: null,
    lastViewPoint: 0,
    userRate: 0.0,
    viewed: null,
    plot: null,
    lastViewTime: null,
    premiered: null,
    tmdbRate: null,
    imdbRate: null,
    dmmRate: null,
    doubanRate: null,
    fc2Rate: null,
    studio: [],
    subtitleList: [],
    producer: [],
    gechuId: null,
    posterUrl: null,
    backgroundUrl: null,
    videoId: null,
    tmdbId: null,
    doubanId: null,
    imdbId: null,
    dmmId: null,
    isMovie: false,
    isTv: false,
    previewUrl: null,
}

export function arrayEqualByEachRetain(arrA, arrB) {
    if (!Array.isArray(arrA)) return false;
    if (!Array.isArray(arrB)) return false;
    if (arrA.length !== arrB.length) {
        return false;
    }

    for (let a of arrA) {
        if (!arrB.includes(a)) return false;
    }
    for (let b of arrB) {
        if (!arrA.includes(b)) return false;
    }
    return true;
}

const step = 100;

export async function graceReplaceList(source, target = [], notGrace, time = 0) {

    if (notGrace) {
        source.splice(0, 99999);
        for (let item of target) {
            source.push(item);
        }
        return Promise.resolve()
    }

    await awaitTime(time);
    source.splice(0, 99999);
    let count = 0;
    for (let item of target) {
        if ((count++) % step === 0) {
            await awaitTime(0);
        }
        source.push(item);
    }
    return Promise.resolve()
}

export async function gracePushList(source, target = [], notGrace) {
    if (notGrace) {
        for (let item of target) {
            source.push(item);
        }
        return Promise.resolve()
    }
    let count = 0;
    for (let item of target) {
        if ((count++) % step === 0) {
            await awaitTime(0);
        }
        source.push(item);
    }
    return Promise.resolve()
}
