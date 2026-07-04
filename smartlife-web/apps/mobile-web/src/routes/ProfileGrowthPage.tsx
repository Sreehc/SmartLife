import { useQuery } from '@tanstack/react-query';
import { profileApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link } from 'react-router-dom';
import styles from './ProfileGrowthPage.module.scss';

export function ProfileGrowthPage() {
  const growthQuery = useQuery({
    queryKey: queryKeys.profile.growth,
    queryFn: () => profileApi.getGrowth()
  });

  if (growthQuery.isPending) {
    return <div className={styles.page}><div className={styles.heroSkeleton} /><div className={styles.panelSkeleton} /></div>;
  }

  if (growthQuery.isError || !growthQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/profile" className={styles.backLink}>返回我的</Link>
        <EmptyStateCard title="成长页加载失败" description="请稍后重试。" />
      </div>
    );
  }

  const growth = growthQuery.data;

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的</Link>

      <section className={styles.hero}>
        <p className={styles.eyebrow}>成长体系</p>
        <h1>Lv.{growth.currentLevel}</h1>
        <p>{growth.currentGrowthValue} / {growth.nextLevelThreshold}</p>
        <div className={styles.progressTrack}>
          <div className={styles.progressBar} style={{ width: `${Math.round(growth.growthProgress * 100)}%` }} />
        </div>
      </section>

      <section className={styles.panel}>
        <h2>成长值来源说明</h2>
        <div className={styles.ruleList}>
          {growth.growthRuleSummary.map((item) => (
            <div key={item} className={styles.ruleCard}>{item}</div>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <h2>徽章墙</h2>
        <div className={styles.badgeGrid}>
          {growth.badges.map((badge) => (
            <div key={badge.id} className={styles.badgeCard}>
              <strong>{badge.name}</strong>
              <p>{badge.description}</p>
            </div>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <h2>成长流水</h2>
        <div className={styles.recordList}>
          {growth.growthRecords.map((item) => (
            <div key={`${item.eventType}-${item.bizId ?? 'none'}-${item.createdAt}`} className={styles.recordCard}>
              <div>
                <strong>{item.eventType}</strong>
                <p>{item.createdAt}</p>
              </div>
              <span>+{item.growthValue}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
