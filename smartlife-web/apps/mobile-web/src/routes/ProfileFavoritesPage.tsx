import { useQuery } from '@tanstack/react-query';
import { favoriteApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import styles from './ProfileFavoritesPage.module.scss';

export function ProfileFavoritesPage() {
  const navigate = useNavigate();
  const merchantQuery = useQuery({
    queryKey: queryKeys.favorite.merchants,
    queryFn: () => favoriteApi.getMerchantFavorites()
  });
  const postQuery = useQuery({
    queryKey: queryKeys.favorite.posts,
    queryFn: () => favoriteApi.getPostFavorites()
  });

  if (merchantQuery.isPending || postQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeletonCard} /><div className={styles.skeletonCard} /></div>;
  }

  if (merchantQuery.isError || postQuery.isError) {
    return (
      <div className={styles.page}>
        <Link to="/profile" className={styles.backLink}>返回我的</Link>
        <EmptyStateCard title="收藏加载失败" description="请稍后重试。" />
      </div>
    );
  }

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的</Link>

      <section className={styles.panel}>
        <p className={styles.eyebrow}>我的收藏</p>
        <h1>商户与内容双列表</h1>
      </section>

      <section className={styles.panel}>
        <h2>收藏商户</h2>
        {merchantQuery.data?.length ? (
          <div className={styles.list}>
            {merchantQuery.data.map((item) => (
              <button key={item.merchantId} type="button" className={styles.card} onClick={() => void navigate(`/merchants/${item.merchantId}`)}>
                <img src={item.cover} alt={item.merchantName} />
                <div>
                  <strong>{item.merchantName}</strong>
                  <p>{item.couponBrief}</p>
                  <span>{item.favoritedAt}</span>
                </div>
              </button>
            ))}
          </div>
        ) : <EmptyStateCard title="还没有收藏商户" description="遇到喜欢的店先点收藏，后续会沉淀到这里。" />}
      </section>

      <section className={styles.panel}>
        <h2>收藏内容</h2>
        {postQuery.data?.length ? (
          <div className={styles.list}>
            {postQuery.data.map((item) => (
              <button
                key={item.postId}
                type="button"
                className={styles.card}
                onClick={() => void navigate(item.postType === 'GUIDE' ? `/guides/${item.postId}` : `/posts/${item.postId}`)}
              >
                <img src={item.cover} alt={item.title} />
                <div>
                  <strong>{item.title}</strong>
                  <p>{item.authorName}</p>
                  <span>{item.favoritedAt}</span>
                </div>
              </button>
            ))}
          </div>
        ) : <EmptyStateCard title="还没有收藏内容" description="收藏过的笔记、攻略和短视频会集中出现在这里。" />}
      </section>
    </div>
  );
}
