import { LogConstants } from '../common/LogConstants';
import { MovieService } from '../service/MovieService';
import { logError, logInfo } from '../utils/LogUtils';
import { HttpCancel } from '../utils/HttpUtil';
import { ClickUtil } from '@pura/harmony-utils';
import { LibraryService } from '../service/LibraryService';
import { BaseSelectItem } from '../model/BaseData';
import { CollectionService } from '../service/CollectionService';
import { HMRouterMgr } from '@hadss/hmrouter';
import { EntityEditPageParam } from '../view/entity/EntityEditPage';
import { CartoonService } from '../service/CartoonService';
import { TvService } from '../service/TvService';

@Observed
export class TagSelectItem {
  name: string = '';
  selected: boolean = false;
}

@Observed
export class EntityEditViewModel {
  entityIdList: Array<number> = [];
  entityId?: number;
  type: string = '';
  protected httpCancel: HttpCancel = new HttpCancel();
  loading: boolean = false;
  saveLoading: boolean = false;
  areaHeight: number = 50
  tagSelectList: Array<TagSelectItem> = [];
  tagSelectType: string = ''
  tagSelectedList: Array<TagSelectItem> = [];
  tagSelectedListLength: number = 0;
  title: string = ''
  originalTitle: string = ''
  plot: string = ''
  outline: string = ''
  libraryId: number = 0
  genres: Array<string> = [];
  authors: Array<string> = [];
  tags: Array<string> = [];
  studio: Array<string> = [];
  collections: Array<string> = [];
  //tag genre author producer

  tagType: string = 'tag'

  async init(param: EntityEditPageParam) {
    this.entityIdList = param.idList ?? []
    if (this.entityIdList.length === 1) {
      this.entityId = this.entityIdList[0]
    } else {
      this.entityId = param.id
    }
    this.type = param.type
    try {
      this.loading = true;
      if (this.type === 'movie') {
        if (this.entityId) {
          let data =
            await MovieService.getInstance()
              .info(this.entityId, {
                needInfo: true,
                needActor: false,
                needPreview: false,
                needRelation: false
              }, { httpCancel: this.httpCancel })
          logInfo(LogConstants.component, `movieInfoData is ${JSON.stringify(data)}`)
          this.title = data.title
          this.originalTitle = data.originalTitle
          this.plot = data.plot
          this.outline = data.outline
          this.libraryId = data.libraryId
          this.genres = data.genres.map(v => v.itemLabel)
          this.tags = data.tags.map(v => v.itemLabel)
          this.studio = data.studio.map(v => v.itemLabel)
          this.collections = data.collections.map(v => v.itemLabel)
        } else {
          let data = await MovieService.getInstance()
            .mixInfo({ movieIdList: this.entityIdList }, { httpCancel: this.httpCancel })
          this.libraryId = data.libraryId
          this.genres = data.genres.map(v => v.itemLabel)
          this.tags = data.tags.map(v => v.itemLabel)
          this.studio = data.studio.map(v => v.itemLabel)
          this.collections = data.collections.map(v => v.itemLabel)
        }

      } else if (this.type === 'cartoon') {
        if (this.entityId) {
          let data =
            await CartoonService.getInstance()
              .info(this.entityId, {
                needInfo: true,
                needPreview: false,
                needRelation: false
              }, { httpCancel: this.httpCancel })
          logInfo(LogConstants.component, `cartoonInfoData is ${JSON.stringify(data)}`)
          this.title = data.title
          this.libraryId = data.libraryId
          this.authors = data.authorList.map(v => v.itemLabel)
          this.tags = data.tagList.map(v => v.itemLabel)
          this.collections = data.collections.map(v => v.itemLabel)
        } else {
          let data = await CartoonService.getInstance()
            .mixInfo({ cartoonIdList: this.entityIdList }, { httpCancel: this.httpCancel })
          this.libraryId = data.libraryId
          this.authors = data.authorList.map(v => v.itemLabel)
          this.tags = data.tagList.map(v => v.itemLabel)
          this.collections = data.collections.map(v => v.itemLabel)
        }
      } else if (this.type === 'tv') {
        if (this.entityId) {
          let data =
            await TvService.getInstance()
              .info(this.entityId, {
                needInfo: true,
                needActor: false,
                needPreview: false,
                needRelation: false
              }, { httpCancel: this.httpCancel })
          logInfo(LogConstants.component, `tvInfoData is ${JSON.stringify(data)}`)
          this.title = data.title
          this.originalTitle = data.originalTitle
          this.plot = data.plot
          this.outline = data.outline
          this.libraryId = data.libraryId
          this.genres = data.genres.map(v => v.itemLabel)
          this.tags = data.tags.map(v => v.itemLabel)
          this.studio = data.studio.map(v => v.itemLabel)
        }
        else {
          let data = await TvService.getInstance()
            .mixInfo({ tvIdList: this.entityIdList }, { httpCancel: this.httpCancel })
          this.libraryId = data.libraryId
          this.genres = data.genres.map(v => v.itemLabel)
          this.tags = data.tags.map(v => v.itemLabel)
          this.studio = data.studio.map(v => v.itemLabel)
          this.tags = data.tags.map(v => v.itemLabel)
          this.collections = data.collections.map(v => v.itemLabel)
        }
        // this.collections = data.collections.map(v => v.itemLabel)
      }
      animateTo({
        duration: 300,
        curve: Curve.EaseOut,
        playMode: PlayMode.Normal,
      }, () => {
        this.loading = false;
      })

    } catch (e) {
      logError(LogConstants.component, `error is ${e}`)

    }

  }

  async save() {
    this.saveLoading = true;
    if (this.type === 'movie') {
      await MovieService.getInstance().update({
        idList: this.entityId ? [this.entityId] : this.entityIdList,
        title: this.title,
        originalTitle: this.originalTitle,
        plot: this.plot,
        outline: this.outline,
        tagList: this.tags,
        genreList: this.genres,
        collectionList: this.collections,
        studioList: this.studio
      }, {
        httpCancel: this.httpCancel
      })
    } else if (this.type === 'tv') {
      await TvService.getInstance().update({
        idList: this.entityId ? [this.entityId] : this.entityIdList,
        title: this.title,
        originalTitle: this.originalTitle,
        plot: this.outline,
        tagList: this.tags,
        genreList: this.genres,
        collectionList: this.collections,
        studioList: this.studio
      }, {
        httpCancel: this.httpCancel
      })
    } else if (this.type === 'tv') {
      await CartoonService.getInstance().update({
        idList: this.entityId ? [this.entityId] : this.entityIdList,
        title: this.title,
        desc: this.outline,
        tagList: this.tags,
        authorList: this.authors,
        collectionList: this.collections,
      }, {
        httpCancel: this.httpCancel
      })
    }
    else if (this.type === 'cartoon') {
      await CartoonService.getInstance().update({
        idList: this.entityId ? [this.entityId] : this.entityIdList,
        title: this.title,
        desc: this.outline,
        tagList: this.tags,
        authorList: this.authors,
        collectionList: this.collections,
      }, {
        httpCancel: this.httpCancel
      })
    }
    this.saveLoading = false;
    HMRouterMgr.pop()
  }

  toggleTagSelect(item: TagSelectItem) {
    if (this.tagSelectedList.findIndex(v => v.name === item.name) >= 0) {
      this.tagSelectedList.splice(this.tagSelectedList.findIndex(v => v.name === item.name), 1)
      if (this.tagSelectList.findIndex(v => v.name === item.name) >= 0) {
        this.tagSelectList[this.tagSelectList.findIndex(v => v.name === item.name)].selected = false;
      }


    } else {
      this.tagSelectedList.push(item)
      if (this.tagSelectList.findIndex(v => v.name === item.name) >= 0) {
        this.tagSelectList[this.tagSelectList.findIndex(v => v.name === item.name)].selected = true;
      }
    }
    this.tagSelectedListLength = this.tagSelectedList.length
    logInfo(LogConstants.component, `toggleTagSelect ${item} ${JSON.stringify(this.tagSelectedList)}}`)
  }


  searchTag(text: string) {
    ClickUtil.debounce(async () => {
      let tagListRes: Array<BaseSelectItem<number>> = []
      if (this.tagSelectType === "genre") {
        tagListRes = await LibraryService.getInstance()
          .genreList({
            tag: text, limit: 100
          },
            { httpCancel: this.httpCancel })
      } else if (this.tagSelectType === "tag") {
        tagListRes = await LibraryService.getInstance()
          .tagList({
            tag: text, limit: 100
          },
            { httpCancel: this.httpCancel })
      } else if (this.tagSelectType === "studio") {
        tagListRes = await LibraryService.getInstance()
          .studioList({
            tag: text, limit: 100
          },
            { httpCancel: this.httpCancel })
      } else if (this.tagSelectType === "collection") {
        tagListRes = (await CollectionService.getInstance()
          .list({
            libraryId: this.libraryId,
            name: text,
            pageSize: 100
          }, { httpCancel: this.httpCancel })).data
      }


      let data = tagListRes.map(v => {
        let item: TagSelectItem = new TagSelectItem()
        item.name = v.itemLabel;
        item.selected = this.tagSelectedList.findIndex(vv => vv.name === v.itemLabel) >= 0;
        return item;
      })
      let index = data.findIndex(v => v.name === text)
      if (index < 0) {
        let item: TagSelectItem = new TagSelectItem()
        item.name = text;
        item.selected = this.tagSelectedList.findIndex(vv => vv.name === text) >= 0;
        data.unshift(item)
      }

      this.tagSelectList = data;
      // this.loading = false;

      // this.isSearching = false;
    }, 500, "search")
  }

  destroy() {
  }
}