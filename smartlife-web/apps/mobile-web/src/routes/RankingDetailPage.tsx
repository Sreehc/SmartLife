import { useQuery } from '@tanstack/react-query';
import { queryKeys, rankingApi } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate, useParams } from 'react-router-dom';
import styles from './RankingDetailPage.module.scss';

export function RankingDetailPage() {
  const navigate = useNavigate();
  const { boardId: boardIdParam } = useParams();
  const boardId = Number(boardIdParam);

  const detailQuery = useQuery({
    queryKey: queryKeys.ranking.detail(boardId),
    enabled: Number.isFinite(boardId),
    queryFn: () => rankingApi.detail(boardId)
  });

  if (detailQuery.isPending) {
    return (
      <div className={styles.loadingPage}>
        <div className={styles.heroSkeleton} />
        <div className={styles.panelSkeleton} />
      </div>
    );
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/rankings" className={styles.backLink}>
          返回榜单
        </Link>
        <EmptyStateCard title="榜单详情加载失败" description={resolveErrorMessage(detailQuery.error, '请稍后重试。')} />
      </div>
    );
  }

  const detail = detailQuery.data;

  return (
    <div className={styles.page}>
      <Link to="/rankings" className={styles.backLink}>
        返回榜单
      </Link>

      <section className={styles.hero}>
        <p className={styles.eyebrow}>{detail.boardType}</p>
        <h1>{detail.title}</h1>
        <p>{detail.summary}</p>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>Top 商户</h2>
          <span>{detail.topMerchants.length}</span>
        </div>
        <div className={styles.linkList}>
          {detail.topMerchants.map((merchant, index) => (
            <button key={merchant.id} type="button" className={styles.linkCard} onClick={() => void navigate(`/merchants/${merchant.id}`)}>
              <strong>#{index + 1} {merchant.name ?? `商户 #${merchant.id}`}</strong>
              <span>进入商户详情</span>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>精选攻略 / 内容</h2>
          <span>{detail.featuredContents.length}</span>
        </div>
        <div className={styles.contentGrid}>
          {detail.featuredContents.map((item) => (
            <button
              key={item.id}
              type="button"
              className={styles.contentCard}
              onClick={() => {
                const nextRoute = item.postType === 'GUIDE' ? `/guides/${item.id}` : `/posts/${item.id}`;
                void navigate(nextRoute);
              }}
            >
              <img src={item.cover} alt={item.title} />
              <div>
                <span>{item.postType}</span>
                <h3>{item.title}</h3>
                <p>{item.author.nickname}</p>
              </div>
            </button>
          ))}
        </div>
      </section>
    </div>
  );
}

function resolveErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
