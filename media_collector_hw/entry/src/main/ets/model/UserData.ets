import { BaseEntityData } from './BaseData';

export class UserStatistics {
  username: string = '用户9527';
  createTime: string = '';
  userStatistics: UserStatisticsVO = new UserStatisticsVO()
}

export class UserInfo {
  username: string = '用户9527';
  userId: number = 0;
  uuid: string = ''
}

export class UserStatisticsVO {
  userId: number = 0;
  movieAmount: number = 0;
  tvAmount: number = 0;
  tvEpisodeAmount: number = 0;
  cartoonAmount: number = 0;
}

export interface UserLoginVO {
  username: string
  password: string


}

export interface UserLoginCodeVO {
  username: string
  code: string
  token: string


}


export class UserLoginResponseVO {
  username: string = "";
  userId: number = 0
  token: string = ""
}


export class ViewHistoryResponseVO implements BaseEntityData {
  title: string = '';
  year: string = '';
  tvTitle?: string;
  tvSeasonNumber?: number;
  tvEpisodeNumber?: number;
  seasonAmount?: number;
  episodeAmount?: number;
  id: number = 0;
  libraryId: number = 0;
  entityId: number = 0;
  type: number = 0;
  lastViewPoint: string = '';
  lastViewTime: string = '';
  tvEpisodeTitle?: string
  pageAmount?: number;
  posterVersion?: number;
  backgroundVersion?: number;
}