import { getEnv } from '@smartlife/utils';

export const API_BASE_URL = getEnv('VITE_API_BASE_URL', '/api/v1');
export const API_REQUEST_TIMEOUT = Number(getEnv('VITE_API_TIMEOUT', '10000'));
