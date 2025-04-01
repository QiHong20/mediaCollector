import { TreeDownloadFileInfo } from '../../model/DownloadTaskData';


@Observed
export class TreeSelectComponentViewModel {
  loading: boolean = false;
  saveLoading: boolean = false;

  treeRoot: TreeDownloadFileInfo = new TreeDownloadFileInfo();


  async init() {
  }

  async save() {
  }

  selectAllToggle() {


  }

  _selectAll(){

  }


  destroy() {
  }
}