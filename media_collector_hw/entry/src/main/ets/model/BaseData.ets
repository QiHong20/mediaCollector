export interface BaseSelectItem<T> {
  itemLabel: string;
  itemId: T;
}

export interface SortSelectItem<T> extends BaseSelectItem<T> {
  asc: boolean;
}


export interface FilterSelectItem<T> extends BaseSelectItem<T> {
  selected: boolean;
}
export interface BaseEntityData {
  id: number;
  selectStatus?: number;
  title?: string;
  year?: string;

}