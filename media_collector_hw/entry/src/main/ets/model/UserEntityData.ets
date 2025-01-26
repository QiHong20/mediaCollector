export interface UserEntityViewingRequestVO {
  libraryId: number;
  entityId: number;
  viewPoint: string | number;
}

export interface UserEntityRateRequestVO {
  libraryId?: number;
  entityId: number;
  type?: number;
  rate: number;
}