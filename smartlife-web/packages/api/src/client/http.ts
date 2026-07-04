import axios, { AxiosError, AxiosInstance, AxiosRequestConfig } from 'axios';
import type { ApiResponse } from '@smartlife/types';
import { API_BASE_URL, API_REQUEST_TIMEOUT } from '../config/baseUrl';

type AccessTokenResolver = () => string | null | undefined;
type RequestTraceIdResolver = () => string | null | undefined;
type UnauthorizedHandler = () => Promise<string | null>;

let accessTokenResolver: AccessTokenResolver | undefined;
let requestTraceIdResolver: RequestTraceIdResolver | undefined;
let unauthorizedHandler: UnauthorizedHandler | undefined;
let refreshPromise: Promise<string | null> | null = null;

export class HttpClientError extends Error {
  constructor(
    message: string,
    public readonly code?: number,
    public readonly status?: number,
    public readonly isNetworkError = false
  ) {
    super(message);
    this.name = 'HttpClientError';
  }
}

export const httpClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: API_REQUEST_TIMEOUT,
  headers: {
    'Content-Type': 'application/json'
  }
});

export const setAccessTokenResolver = (resolver?: AccessTokenResolver) => {
  accessTokenResolver = resolver;
};

export const setRequestTraceIdResolver = (resolver?: RequestTraceIdResolver) => {
  requestTraceIdResolver = resolver;
};

export const setUnauthorizedHandler = (handler?: UnauthorizedHandler) => {
  unauthorizedHandler = handler;
};

httpClient.interceptors.request.use((config) => {
  const token = accessTokenResolver?.();
  const traceId = requestTraceIdResolver?.();

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  if (traceId) {
    config.headers['X-Request-Id'] = traceId;
  }

  return config;
});

httpClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiResponse<unknown>>) => {
    if (error.response?.data?.code === 40101 && error.config && unauthorizedHandler) {
      const originalConfig = error.config as AxiosRequestConfig & { _retry?: boolean };
      if (!originalConfig._retry) {
        originalConfig._retry = true;
        refreshPromise ??= unauthorizedHandler().finally(() => {
          refreshPromise = null;
        });
        const nextToken = await refreshPromise;
        if (nextToken) {
          originalConfig.headers = {
            ...originalConfig.headers,
            Authorization: `Bearer ${nextToken}`
          };
          return httpClient.request(originalConfig);
        }
      }
    }

    const payload = error.response?.data;
    const status = error.response?.status;
    const code = payload?.code ?? mapHttpStatusToCode(status, error.code);
    const message = payload?.message ?? mapErrorMessage(code, error.message);
    const isNetworkError = !error.response;

    return Promise.reject(new HttpClientError(message, code, status, isNetworkError));
  }
);

export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await httpClient.request<ApiResponse<T>>(config);
  const payload = response.data;

  if (payload.code !== 0) {
    throw new HttpClientError(payload.message, payload.code);
  }

  return payload.data;
}

function mapHttpStatusToCode(status?: number, axiosCode?: string): number | undefined {
  if (axiosCode === 'ECONNABORTED') {
    return 50001;
  }

  switch (status) {
    case 401:
      return 40101;
    case 403:
      return 40301;
    case 404:
      return 40401;
    case 409:
      return 40901;
    case 422:
      return 42201;
    case 500:
      return 50001;
    default:
      return undefined;
  }
}

function mapErrorMessage(code?: number, fallback?: string): string {
  switch (code) {
    case 40101:
      return 'Unauthorized';
    case 40301:
      return 'Forbidden';
    case 40401:
      return 'Resource not found';
    case 40901:
      return 'Conflict';
    case 40902:
      return 'Insufficient stock';
    case 42201:
      return 'Invalid request parameters';
    case 50001:
      return 'System error';
    default:
      return fallback ?? 'Request failed';
  }
}
