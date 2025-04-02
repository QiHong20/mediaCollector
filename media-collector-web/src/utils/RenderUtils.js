import store from "@/store";

export class SizeProperty {
    constructor(
        mobileAmount, mobileSpace,
        xsAmount, xsSpace,
        smAmount, smSpace,
        mdAmount, mdSpace,
        lgAmount, lgSpace,
        xlAmount, xlSpace
    ) {
        this.mobileAmount = mobileAmount;
        this.mobileSpace = mobileSpace;

        this.xsAmount = xsAmount;
        this.xsSpace = xsSpace;

        this.smAmount = smAmount;
        this.smSpace = smSpace;

        this.mdAmount = mdAmount;
        this.mdSpace = mdSpace;

        this.lgAmount = lgAmount;
        this.lgSpace = lgSpace;

        this.xlAmount = xlAmount;
        this.xlSpace = xlSpace;

    }
}

export let SizeEnum = Object.freeze({
    //影片tab
    movieLine: new SizeProperty(2, 10, 4, 5, 5, 5, 6, 20, 8, 20, 10, 20),
    movieWideLine: new SizeProperty(2, 10, 4, 5, 3, 5, 4, 20, 6, 20, 8, 20),
    //影片相关
    movieRelationLine: new SizeProperty(2.2, 10, 4, 5, 5, 5, 5, 20, 6, 20, 8, 20),
    //影片建议页面的
    movieRecommendLine: new SizeProperty(2, 10, 4, 10, 6, 10, 6, 10, 8, 10, 10, 20),
    //电视剧建议
    tvRecommendLine: new SizeProperty(2, 10, 4, 10, 6, 10, 6, 10, 8, 10, 12, 10),
    //电视剧集
    tvEpisodeSize: new SizeProperty(2, 10, 2, 10, 4, 10, 4, 10, 4, 10, 6, 10),
    //影片预览行
    previewLine: new SizeProperty(1.1, 10, 3, 10, 2.5, 10, 4.5, 10, 4.5, 10, 6, 10),
    //演员行
    actorLine: new SizeProperty(2.6, 10, 4, 10, 6, 10, 8, 10, 10, 10, 13, 10),
    //选择演员头像
    actorImagesLine: new SizeProperty(4, 10, 4, 10, 4, 10, 5, 10, 8, 10, 8, 10),
    collectionLine: new SizeProperty(2, 10, 4, 10, 5, 10, 5, 30, 6, 30, 8, 30),
    profileLine: new SizeProperty(2, 10, 3, 10, 4, 10, 4, 30, 5, 30, 5, 30),
    downloadTaskLine: new SizeProperty(1, 10, 1, 10, 2, 10, 2, 30, 2, 30, 2, 30),

});

/**
 *
 * 计算虚拟滚动条的每个item参数
 *
 * @param width 画面总宽度
 * @param posterRate 封面比例 150/75/100 高/宽*100
 */
export function computeRowItemBox(width, posterRate, sizeProperty, paddingOffset) {
    //减去左右padding
    width = width - paddingOffset
    let pageWidth = store.state.screen.innerWidth
    let posterLineAmount,
        posterWidth,
        // posterWidthRate,
        posterHeight,
        lineHeight,
        gridWidth,
        space;
    if (pageWidth >= 1920) {
        posterLineAmount = sizeProperty.xlAmount;
        space = sizeProperty.xlSpace;
    } else if (pageWidth >= 1200) {
        posterLineAmount = sizeProperty.lgAmount;
        space = sizeProperty.lgSpace;
    } else if (pageWidth >= 992) {
        posterLineAmount = sizeProperty.mdAmount;
        space = sizeProperty.mdSpace;
    } else if (pageWidth >= 768) {
        posterLineAmount = sizeProperty.smAmount;
        space = sizeProperty.smSpace;
    } else {
        if (store.state.screen.isSmallScreen) {
            posterLineAmount = sizeProperty.mobileAmount;
            space = sizeProperty.mobileSpace;
        } else {
            posterLineAmount = sizeProperty.xsAmount;
            space = sizeProperty.xsSpace;
        }
    }
    posterWidth = width / posterLineAmount - space;
    // posterWidthRate = (posterWidth-20) / width * 100;
    posterHeight = ((posterWidth) * (posterRate / 100))
    lineHeight = posterHeight
    gridWidth = width / posterLineAmount
    console.debug("正在计算box尺寸", width, posterRate)
    console.debug(" 画布宽度 =============", width)
    console.debug(" page宽度 =============", pageWidth)
    console.debug(" this.posterLineAmount ", posterLineAmount)
    console.debug(" this.posterRate ", posterRate)
    console.debug(" this.posterWidth ", posterWidth)
    console.debug(" this.posterHeight ", posterHeight)
    console.debug(" this.lineHeight ", lineHeight)
    console.debug(" this.gridWidth ", gridWidth)
    return {
        posterLineAmount,
        posterWidth,
        // posterWidthRate,
        gridWidth,
        posterHeight,
        lineHeight
    }

}

export function getImageWidth(width) {
    console.debug("获取图片宽度u", width);
    if (width >= 1800) {
        return 2560;
    } else if (width >= 1200) {
        return 1800;
    } else if (width >= 992) {
        return 1200;
    } else if (width >= 768) {
        return 992;
    } else if (width >= 480) {
        return 768;
    } else if (width >= 320) {
        return 480;
    } else if (width >= 180) {
        return 320;
    } else {
        return 240;
    }
}
