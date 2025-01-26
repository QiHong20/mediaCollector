import { relationalStore } from '@kit.ArkData';
import { LogConstants } from '../../common/LogConstants';
import { logError, logInfo } from '../../utils/LogUtils';
import { ValueUtils } from '../entity/DownloadFile';
import { BaseEntity } from './BaseEntity';

export abstract class BaseMapper<T extends BaseEntity> {
  abstract tableName: string;

  abstract from(resultSet: relationalStore.ResultSet): T;

  getRdbStore() {
    return AppStorage.get("rdbStore") as relationalStore.RdbStore
  }

  async save(entity: T): Promise<number> {
    try {
      let v: relationalStore.ValuesBucket = ValueUtils.toValuesBucket(entity);
      logInfo(LogConstants.db, `正在添加${this.tableName},${JSON.stringify(v)}`)
      let result: number = await this.getRdbStore().insert(this.tableName, v)
      logInfo(LogConstants.db, `添加结果${this.tableName},${result}`)
      return result;
    } catch (e) {
      logError(LogConstants.db, `${JSON.stringify(e)}}`)
      return -1;
    }
  }

  getPredicates(): relationalStore.RdbPredicates {
    return new relationalStore.RdbPredicates(this.tableName);
  }

  async updateById(entity: T) {
    let predicates = new relationalStore.RdbPredicates(this.tableName);
    predicates.equalTo("id", entity.id)
    let result: number = await this.getRdbStore().update(ValueUtils.toValuesBucket(entity), predicates)
    if (result < 0) {
      throw Error("修改失败")
    }
  }

  async deleteById(entity: T) {
    let predicates = new relationalStore.RdbPredicates(this.tableName);
    predicates.equalTo("id", entity.id)
    let result: number = await this.getRdbStore().delete(predicates)
    if (result < 0) {
      throw Error("删除失败")
    }
  }

  async getOne(predicates: relationalStore.RdbPredicates): Promise<T | null> {
    let resultSet: relationalStore.ResultSet = await this.getRdbStore().query(predicates)
    logInfo(LogConstants.db,
      `ResultSet column names: ${resultSet.columnNames}, column count: ${resultSet.columnCount}`);
    // resultSet是一个数据集合的游标，默认指向第-1个记录，有效的数据从0开始。
    let result: Array<T> = [];
    while (resultSet.goToNextRow()) {
      result.push(this.from(resultSet))
    }
    // 释放数据集的内存，若不释放可能会引起fd泄露与内存泄露
    resultSet.close();
    return result.length > 0 ? result[0] : null
  }

  async list(predicates?: relationalStore.RdbPredicates): Promise<Array<T>> {
    try {
      if (!predicates) {
        predicates = new relationalStore.RdbPredicates(this.tableName);
      }
      logInfo(LogConstants.db, `正在查询${this.tableName}`)
      // predicates.equalTo("NAME", "Rose");
      let resultSet: relationalStore.ResultSet = await this.getRdbStore().query(predicates)
      logInfo(LogConstants.db,
        `ResultSet column names: ${resultSet.columnNames}, column count: ${resultSet.columnCount}`);
      // resultSet是一个数据集合的游标，默认指向第-1个记录，有效的数据从0开始。
      let result: Array<T> = [];
      while (resultSet.goToNextRow()) {

        result.push(this.from(resultSet))

      }
      // 释放数据集的内存，若不释放可能会引起fd泄露与内存泄露
      resultSet.close();
      return result
    } catch (e) {
      logError(LogConstants.db, `${JSON.stringify(e)}}`)
      return [];
    }

  }
}