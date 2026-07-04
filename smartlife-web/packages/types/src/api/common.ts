export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface ApiSuccessResponse<T> extends ApiResponse<T> {
  code: 0;
  message: 'success' | string;
}

export interface PaginationResult<T> {
  list: T[];
  pageNo: number;
  pageSize: number;
  total: number;
  hasMore: boolean;
}
