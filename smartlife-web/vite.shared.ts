import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { resolve } from 'node:path';

export const createViteConfig = (rootDir: string) =>
  defineConfig({
    plugins: [react()],
    resolve: {
      alias: {
        '@': resolve(rootDir, 'src'),
        '@smartlife/api': resolve(rootDir, '../../packages/api/src'),
        '@smartlife/types': resolve(rootDir, '../../packages/types/src'),
        '@smartlife/ui': resolve(rootDir, '../../packages/ui/src'),
        '@smartlife/utils': resolve(rootDir, '../../packages/utils/src')
      }
    }
  });
