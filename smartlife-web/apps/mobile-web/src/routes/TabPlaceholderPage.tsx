import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import styles from './TabPlaceholderPage.module.scss';

type TabPlaceholderPageProps = {
  eyebrow: string;
  title: string;
  description: string;
  children?: ReactNode;
};

export function TabPlaceholderPage({ eyebrow, title, description, children }: TabPlaceholderPageProps) {
  return (
    <div className={styles.page}>
      <Link to="/" className={styles.backLink}>
        返回首页
      </Link>
      <section className={styles.card}>
        <p className={styles.eyebrow}>{eyebrow}</p>
        <h1 className={styles.title}>{title}</h1>
        <p className={styles.description}>{description}</p>
      </section>
      {children}
    </div>
  );
}
