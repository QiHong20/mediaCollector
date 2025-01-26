import { actorConfigLg, actorConfigMd, actorConfigSm, actorConfigXs } from './actorWH';
import { movieConfigLg, movieConfigMd, movieConfigSm, movieConfigXs } from './movieWH';
import { collectionConfigLg, collectionConfigMd, collectionConfigSm, collectionConfigXs } from './collectionWH';
import { tvConfigLg, tvConfigMd, tvConfigSm, tvConfigXs } from './tvWH';
import { cartoonConfigLg, cartoonConfigMd, cartoonConfigSm, cartoonConfigXs } from './cartoonWH';
import { tvEpisodeConfigLg, tvEpisodeConfigMd, tvEpisodeConfigSm, tvEpisodeConfigXs } from './tvEpisodeWH';
import { BoxConfig, BoxConfigType } from './BoxType';
import { previewConfigLg, previewConfigMd, previewConfigSm, previewConfigXs } from './previewWH';
import { matchConfigLg, matchConfigMd, matchConfigSm, matchConfigXs } from './matchWH';
import { libraryConfigLg, libraryConfigMd, libraryConfigSm, libraryConfigXs } from './libraryWH';
import { batchRenameConfigLg, batchRenameConfigMd, batchRenameConfigSm, batchRenameConfigXs } from './batchRenameWH';
import { tvSeasonConfigLg, tvSeasonConfigMd, tvSeasonConfigSm, tvSeasonConfigXs } from './tvSeasonWH';

export class CommonConstants {
  /**
   * The animation duration
   */
  static readonly ANIMATE_DURATION: number = 300;
  /**
   * WindowWidthVp SM.
   */
  static readonly WINDOW_WIDTH_VP_SM: number = 320;
  /**
   * WindowWidthVp MD.
   */
  static readonly WINDOW_WIDTH_VP_MD: number = 600;
  /**
   * WindowWidthVp LG.
   */
  static readonly WINDOW_WIDTH_VP_LG: number = 840;
  static readonly header_height: number = 40
  //顶部操作条图标大小
  static readonly header_icon_width: number = 17

  static getBoxConfigType(breakPoint: string): BoxConfigType {
    if (breakPoint === 'sm') {
      return CommonConstants.Entity_Box.sm
    } else if (breakPoint === 'xs') {
      return CommonConstants.Entity_Box.xs
    } else if (breakPoint === 'md') {
      return CommonConstants.Entity_Box.md
    } else if (breakPoint === 'lg') {
      return CommonConstants.Entity_Box.lg
    } else {
      throw new Error("未知的")

    }
  }

  static readonly Entity_Box: BoxConfig = {
    xs: {
      actor: actorConfigXs,
      movie: movieConfigXs,
      collection: collectionConfigXs,
      tv: tvConfigXs,
      cartoon: cartoonConfigXs,
      tvEpisode: tvEpisodeConfigXs,
      tvSeason: tvSeasonConfigXs,
      preview: previewConfigXs,
      match: matchConfigXs,
      library: libraryConfigXs,
      batchRename: batchRenameConfigXs,
    },
    sm: {
      actor: actorConfigSm,
      movie: movieConfigSm,
      collection: collectionConfigSm,
      tv: tvConfigSm,
      cartoon: cartoonConfigSm,
      tvEpisode: tvEpisodeConfigSm,
      tvSeason: tvSeasonConfigSm,
      preview: previewConfigSm,
      match: matchConfigSm,
      library: libraryConfigSm,
      batchRename: batchRenameConfigSm,
    },
    md: {
      actor: actorConfigMd,
      movie: movieConfigMd,
      collection: collectionConfigMd,
      tv: tvConfigMd,
      cartoon: cartoonConfigMd,
      tvEpisode: tvEpisodeConfigMd,
      tvSeason: tvSeasonConfigMd,
      preview: previewConfigMd,
      match: matchConfigMd,
      library: libraryConfigMd,
      batchRename: batchRenameConfigMd,
    },
    lg: {
      preview: previewConfigLg,
      match: matchConfigLg,
      library: libraryConfigLg,
      batchRename: batchRenameConfigLg,
      actor: actorConfigLg,
      movie: movieConfigLg,
      collection: collectionConfigLg,
      tv: tvConfigLg,
      cartoon: cartoonConfigLg,
      tvEpisode: tvEpisodeConfigLg,
      tvSeason: tvSeasonConfigLg
    }
  }
}
