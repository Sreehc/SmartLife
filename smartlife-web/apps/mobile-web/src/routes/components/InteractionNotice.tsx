import styles from './InteractionNotice.module.scss';

export function InteractionNotice({
  message,
  tone = 'default'
}: {
  message: string;
  tone?: 'default' | 'success' | 'error';
}) {
  return <div className={[styles.notice, styles[`notice${capitalize(tone)}`]].join(' ')}>{message}</div>;
}

function capitalize(value: string) {
  return value.charAt(0).toUpperCase() + value.slice(1);
}
