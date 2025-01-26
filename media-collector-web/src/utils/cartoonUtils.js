
/**
 * 1 字典序
 * 2 通过正则获取猜测
 * @param list 列表
 * @param type
 */
export function sortPageList(list, type) {
    console.debug("list", list);
    let res= list.sort((a, b) => {
        if (type === 1) {
            return a.fileName > b.fileName ? 1 : -1;
        } else if (type === 2) {
            //智能排序
            let regExp = /^.*?(\d+)(\.jpg|\.webp|\.png|\.jpeg){0,1}/;
            let aString = a.fileName.toLocaleLowerCase();
            aString = aString.replaceAll("\\(", "")
            aString = aString.replaceAll("\\)", "")
            let aa = regExp.exec(aString)


            let bString = b.fileName.toLocaleLowerCase();
            bString = bString.replaceAll("\\(", "")
            bString = bString.replaceAll("\\)", "")
            let bb = regExp.exec(bString)
            if (!aa) {
                return -1;
            }
            if (!bb) {
                return 1;
            }
            return parseInt(aa[1]) - parseInt(bb[1])
        }
    });

    console.debug("res", res);
    return res;
}
