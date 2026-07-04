export const getEnv = (key: string, fallback = ''): string => {
  const value = import.meta.env[key];

  if (typeof value === 'string' && value.length > 0) {
    return value;
  }

  return fallback;
};
