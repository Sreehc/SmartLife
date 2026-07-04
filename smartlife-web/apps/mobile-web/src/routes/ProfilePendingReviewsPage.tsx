import { useQuery } from '@tanstack/react-query';
import { profileApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import styles from './ProfilePendingReviewsPage.module.scss';

export function ProfilePendingReviewsPage() {
  const navigate = useNavigate();
  const reviewsQuery = useQuery({
    queryKey: queryKeys.profile.reviews,
    queryFn: () => profileApi.getMyReviews()
  });

  if (reviewsQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeletonCard} /></div>;
  }

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的</Link>
      <section className={styles.panel}>
        <p className={styles.eyebrow}>待评价 / 已评价</p>
        <h1>评价入口承接页</h1>
        <p>当前基于已评价内容聚合展示，未评价订单统计会在我的主页快捷区回显。</p>
      </section>

      {reviewsQuery.isError ? (
        <EmptyStateCard title="评价列表加载失败" description="请稍后重试。" />
      ) : reviewsQuery.data?.length ? (
        <section className={styles.list}>
          {reviewsQuery.data.map((item) => (
            <button key={item.reviewId} type="button" className={styles.card} onClick={() => void navigate(`/merchants/${item.merchantId}`)}>
              <div>
                <strong>{item.merchantName}</strong>
                <p>{item.content || '这条评价暂未填写详细文字。'}</p>
              </div>
              <span>{item.score} 分</span>
            </button>
          ))}
        </section>
      ) : (
        <EmptyStateCard title="还没有评价内容" description="完成核销后的订单会逐步引导你沉淀真实评价。" />
      )}
    </div>
  );
}
