import { fileURLToPath } from 'node:url';
import { dirname } from 'node:path';
import { createViteConfig } from '../../vite.shared';

const rootDir = dirname(fileURLToPath(import.meta.url));

export default createViteConfig(rootDir);
