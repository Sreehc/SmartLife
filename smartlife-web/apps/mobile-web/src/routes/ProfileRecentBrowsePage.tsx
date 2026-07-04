import { useQuery } from '@tanstack/react-query';
import { profileApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import styles from './ProfileRecentBrowsePage.module.scss';

export function ProfileRecentBrowsePage() {
  const navigate = useNavigate();
  const insightsQuery = useQuery({
    queryKey: queryKeys.profile.insights,
    queryFn: () => profileApi.getInsights()
  });

  if (insightsQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeletonCard} /></div>;
  }

  if (insightsQuery.isError || !insightsQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/profile" className={styles.backLink}>返回我的</Link>
        <EmptyStateCard title="最近浏览加载失败" description="请稍后重试。" />
      </div>
    );
  }

  const items = insightsQuery.data.recentBrowse;

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的</Link>
      <section className={styles.panel}>
        <p className={styles.eyebrow}>最近浏览</p>
        <h1>最近看过的商户与内容</h1>
      </section>

      {items.length ? (
        <section className={styles.list}>
          {items.map((item) => (
            <button
              key={item.id}
              type="button"
              className={styles.card}
              onClick={() => {
                if (item.targetType === 'MERCHANT') {
                  void navigate(`/merchants/${item.targetId}`);
                  return;
                }
                if (item.targetType === 'GUIDE') {
                  void navigate(`/guides/${item.targetId}`);
                  return;
                }
                void navigate(`/posts/${item.targetId}`);
              }}
            >
              {item.cover ? <img src={item.cover} alt={item.title ?? '最近浏览'} /> : <div className={styles.thumbPlaceholder}>看</div>}
              <div>
                <strong>{item.title ?? `${item.targetType} #${item.targetId}`}</strong>
                <p>{item.targetType}</p>
                <span>{item.browsedAt}</span>
              </div>
            </button>
          ))}
        </section>
      ) : (
        <EmptyStateCard title="还没有最近浏览" description="开始浏览商户、笔记或攻略后，这里会沉淀你的访问记录。" />
      )}
    </div>
  );
}
