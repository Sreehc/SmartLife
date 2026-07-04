import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import { useCity } from '../providers/CityProvider';
import styles from './MobileLayout.module.scss';

const navItems = [
  { to: '/', label: '首页', accent: '流' },
  { to: '/map', label: '地图', accent: '图' },
  { to: '/publish', label: '发布', accent: '+' },
  { to: '/messages', label: '消息', accent: '信' },
  { to: '/profile', label: '我的', accent: '我' }
] as const;

export function MobileLayout() {
  const { currentUser, authStatus } = useAuth();
  const { selectedCity, locationStatus } = useCity();

  return (
    <div className={styles.layout}>
      <div className={styles.backdrop} />
      <header className={styles.header}>
        <div>
          <p className={styles.eyebrow}>SmartLife Citybook</p>
          <h1 className={styles.title}>
            {selectedCity?.name ?? '城市'}今日精选
          </h1>
        </div>
        <div className={styles.metaPanel}>
          <span className={styles.metaChip}>定位 {locationStatus}</span>
          <span className={styles.metaChip}>
            {authStatus === 'authenticated' ? currentUser?.nickname ?? '已登录' : '游客模式'}
          </span>
        </div>
      </header>

      <main className={styles.main}>
        <Outlet />
      </main>

      <nav className={styles.bottomNav} aria-label="主导航">
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === '/'}
            className={({ isActive }) => [styles.navItem, isActive ? styles.navItemActive : ''].join(' ')}
          >
            <span className={styles.navIcon}>{item.accent}</span>
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
