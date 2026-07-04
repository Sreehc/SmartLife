import type { PropsWithChildren } from 'react';
import styles from './AppShell.module.scss';

type AppShellProps = PropsWithChildren<{
  brand: string;
  title: string;
  subtitle: string;
  navItems?: readonly string[];
}>;

export function AppShell({ brand, title, subtitle, navItems, children }: AppShellProps) {
  return (
    <main className={styles.shell}>
      <header className={styles.header}>
        <span className={styles.brand}>{brand}</span>
        <h1 className={styles.title}>{title}</h1>
        <p className={styles.subtitle}>{subtitle}</p>
        {navItems?.length ? (
          <ul className={styles.nav}>
            {navItems.map((item) => (
              <li key={item} className={styles.navItem}>
                {item}
              </li>
            ))}
          </ul>
        ) : null}
      </header>
      <section className={styles.content}>{children}</section>
    </main>
  );
}
