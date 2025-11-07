import { relationalStore } from '@kit.ArkData';
import { DownloadFile } from '../entity/DownloadFile';
import { BaseMapper } from './BaseMapper';


export class DownloadFileMapper extends BaseMapper<DownloadFile> {

  tableName: string = "download_file"
  private static instance: DownloadFileMapper;

  public static getInstance(): DownloadFileMapper {
    if (!DownloadFileMapper.instance) {
      DownloadFileMapper.instance = new DownloadFileMapper();
    }
    return DownloadFileMapper.instance;
  }

  from(resultSet: relationalStore.ResultSet): DownloadFile {
    let obj = new DownloadFile();
    obj.id = resultSet.getLong(resultSet.getColumnIndex("ID"));
    obj.fileName = resultSet.getString(resultSet.getColumnIndex("fileName"));
    obj.filePath = resultSet.getString(resultSet.getColumnIndex("filePath"));
    obj.fileSize = resultSet.getLong(resultSet.getColumnIndex("fileSize"));
    obj.status = resultSet.getLong(resultSet.getColumnIndex("status"));
    obj.downloadedSize = resultSet.getLong(resultSet.getColumnIndex("downloadedSize"));
    obj.movieId = resultSet.getLong(resultSet.getColumnIndex("movieId"));
    obj.movieFileId = resultSet.getLong(resultSet.getColumnIndex("movieFileId"));
    obj.tvId = resultSet.getLong(resultSet.getColumnIndex("tvId"));
    obj.taskId = resultSet.getString(resultSet.getColumnIndex("taskId"));
    obj.tvSeasonId = resultSet.getLong(resultSet.getColumnIndex("tvSeasonId"));
    obj.tvEpisodeId = resultSet.getLong(resultSet.getColumnIndex("tvEpisodeId"));
    obj.cartoonId = resultSet.getLong(resultSet.getColumnIndex("cartoonId"));
    obj.cartoonPageId = resultSet.getLong(resultSet.getColumnIndex("cartoonPageId"));
    obj.libraryId = resultSet.getLong(resultSet.getColumnIndex("libraryId"));
    obj.type = resultSet.getLong(resultSet.getColumnIndex("type"));
    obj.downloadTime = resultSet.getLong(resultSet.getColumnIndex("downloadTime"));
    obj.downloadedTime = resultSet.getLong(resultSet.getColumnIndex("downloadedTime"));
    return obj;
  }


  async getByMovieFileId(movieFileId: number): Promise<DownloadFile | null> {
    return await this.getOne(this.getPredicates().equalTo("movieFileId", movieFileId))
  }

  async getByTaskId(taskId: string): Promise<DownloadFile | null> {
    return await this.getOne(this.getPredicates().equalTo("taskId", taskId))

  }

  async selectByMovieId(movieId: number): Promise<Array<DownloadFile>> {
    return await this.list(this.getPredicates().equalTo("movieId", movieId))
  }

  async selectByTvEpisodeId(tvEpisodeId: number): Promise<Array<DownloadFile>>{
    return await this.list(this.getPredicates().equalTo("tvEpisodeId", tvEpisodeId))

  }
  async selectByCartoonId(cartoonId: number): Promise<Array<DownloadFile>>{
    return await this.list(this.getPredicates().equalTo("cartoonId", cartoonId))

  }
}