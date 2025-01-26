import { EntityRenameData } from '../../view/batchRename/BatchRenamePage';

@Observed
export class BatchRenameCardViewModel {
  title: string = '';
  titleAfter: string = '';

  destroy() {
  }

  init(data: EntityRenameData) {
  }
}