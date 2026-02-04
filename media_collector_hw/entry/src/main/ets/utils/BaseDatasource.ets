export class BaseDatasource<T> implements IDataSource {
  data: Array<T> = []
  listener: DataChangeListener | null = null;

  totalCount(): number {
    return this.data.length
  }

  getData(index: number): T {
    return this.data[index]
  }

  setData(plantLogData: Array<T>) {
    this.data.splice(0, 9999999999)
    this.data.push(...plantLogData)
    // this.data = plantLogData
    this.listener?.onDataReloaded()
  }

  appendData(plantLogData: Array<T>) {
    this.data.push(...plantLogData)
    this.listener?.onDataReloaded()
  }

  dataChange(index: number) {
    this.listener?.onDataChange(index)
  }

  deleteIndex(index: number) {
    this.data.splice(index, 1)
    // this.listener?.onDataDelete(index)
    this.listener?.onDataReloaded()
  }

  dataReloaded() {
    this.listener?.onDataReloaded()
  }

  addData(plantLogData: Array<T>) {
    this.data.push(...plantLogData)
    this.listener?.onDataReloaded()
  }


  pushData(data: T): void {
    this.data.push(data);
    this.listener?.onDataAdd(this.data.length - 1);
  }

  unshiftData(data: T): void {
    this.data.unshift(data);
    this.listener?.onDataAdd(0);
  }

  registerDataChangeListener(listener: DataChangeListener): void {
    this.listener = listener
  }

  unregisterDataChangeListener(listener: DataChangeListener): void {
    this.listener = null;
  }
}
