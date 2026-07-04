import { useQuery } from '@tanstack/react-query';
import { profileApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link } from 'react-router-dom';
import styles from './ProfileCouponsPage.module.scss';

export function ProfileCouponsPage() {
  const dashboardQuery = useQuery({
    queryKey: queryKeys.profile.dashboard,
    queryFn: () => profileApi.getDashboard()
  });

  if (dashboardQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeletonCard} /></div>;
  }

  if (dashboardQuery.isError || !dashboardQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/profile" className={styles.backLink}>返回我的</Link>
        <EmptyStateCard title="卡券页加载失败" description="请稍后重试。" />
      </div>
    );
  }

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的</Link>
      <section className={styles.panel}>
        <p className={styles.eyebrow}>我的卡券</p>
        <h1>可用卡券与待使用资产</h1>
        <p>当前聚合数量：{dashboardQuery.data.availableCouponCount} 张</p>
      </section>
      <EmptyStateCard title="卡券明细页待继续扩展" description="5.6 先完成聚合入口与统计回显，后续可在 5.8 或交易深化阶段继续补完整卡券列表。" />
    </div>
  );
}
