import { relationalStore } from '@kit.ArkData';
import { BaseEntity } from '../mapper/BaseEntity';

export class DownloadFile extends BaseEntity {
  id: number
  fileName: string
  filePath: string
  fileSize: number
  /**
   * 状态 0 暂停 1正在下载 2 下载完成 3 下载失败
   */
  status: number
  downloadedSize: number
  movieId: number;
  movieFileId: number;
  taskId: string;
  cartoonId: number;
  cartoonPageId: number;
  tvId: number;
  tvSeasonId: number;
  tvEpisodeId: number;
  libraryId: number;
  type: number;
  downloadTime: number;
  downloadedTime: number

  // toValuesBucket(e:DownloadFile): relationalStore.ValuesBucket {
  //   let valueBucket2: relationalStore.ValuesBucket  = {
  //   ...e
  //   };
  //   // let valueBucket: relationalStore.ValuesBucket  = {
  //   //   id: this.id,
  //   //   fileName: this.fileName,
  //   // };
  //   return valueBucket2
  // }

}

export class ValueUtils {
  static toValuesBucket(entity: object): relationalStore.ValuesBucket {
    let valueBucket: relationalStore.ValuesBucket = {
      ...entity
    };
    // const personProps = getClassProps(entity);
    // 打印属性名和属性值类型
    // for (const key in personProps) {
    //   console.log(`属性名: ${key}, 类型: ${typeof personProps[key]}`);
    // }

    // console.log(`属性名: ${JSON.stringify(Object.getOwnPropertyNames(entity))}`);
    // for (const key in entity as DownloadFile) {
    //   console.log(`属性名: ${key}, 值: ${entity[key]}`);
    // }
    return valueBucket
  }
}

// 定义一个泛型类型，用于表示类的属性名和属性值类型
type ClassProps<T> = {
  [K in keyof T]: T[K];
};

// 定义一个函数，接受一个类的实例作为参数，并返回该类的属性和类型信息
function getClassProps<T>(obj: T): ClassProps<T> {
  return obj as any;
}