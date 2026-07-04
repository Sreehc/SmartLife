import type { PropsWithChildren, ReactNode } from 'react';
import styles from './PageSection.module.scss';

type PageSectionProps = PropsWithChildren<{
  title: string;
  description?: string;
  aside?: ReactNode;
}>;

export function PageSection({ title, description, aside, children }: PageSectionProps) {
  return (
    <section className={styles.section}>
      <header className={styles.header}>
        <div>
          <h2 className={styles.title}>{title}</h2>
          {description ? <p className={styles.description}>{description}</p> : null}
        </div>
        {aside ? <div className={styles.aside}>{aside}</div> : null}
      </header>
      <div className={styles.content}>{children}</div>
    </section>
  );
}
