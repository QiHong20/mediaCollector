export class PageData<T> {
  data: T[] = [];
  total: number = 0;
}

export class PageRequest {
  page?: number = 1;
  pageSize: number = 10;
}