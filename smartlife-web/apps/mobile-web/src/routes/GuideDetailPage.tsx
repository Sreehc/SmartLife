import { useQuery } from '@tanstack/react-query';
import { contentApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate, useParams } from 'react-router-dom';
import styles from './GuideDetailPage.module.scss';

export function GuideDetailPage() {
  const navigate = useNavigate();
  const { postId: postIdParam } = useParams();
  const postId = Number(postIdParam);

  const detailQuery = useQuery({
    queryKey: queryKeys.content.guideDetail(postId),
    enabled: Number.isFinite(postId),
    queryFn: () => contentApi.getGuideDetail(postId)
  });

  if (detailQuery.isPending) {
    return (
      <div className={styles.loadingPage}>
        <div className={styles.heroSkeleton} />
        <div className={styles.panelSkeleton} />
        <div className={styles.panelSkeleton} />
      </div>
    );
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <div className={styles.errorPage}>
        <Link to="/" className={styles.backLink}>
          返回首页
        </Link>
        <EmptyStateCard title="攻略详情加载失败" description={resolveErrorMessage(detailQuery.error, '请稍后重试。')} />
      </div>
    );
  }

  const detail = detailQuery.data;

  return (
    <div className={styles.page}>
      <section className={styles.hero}>
        <Link to="/" className={styles.backButton}>
          返回
        </Link>
        <p className={styles.eyebrow}>城市攻略</p>
        <h1>{detail.title}</h1>
        <p className={styles.description}>{detail.recommendedReason}</p>
        <div className={styles.sceneTags}>
          {detail.sceneTags.map((tag) => (
            <span key={tag}>{tag}</span>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>作者</h2>
        </div>
        <button type="button" className={styles.authorCard} onClick={() => void navigate(`/creators/${detail.author.id}`)}>
          <img src={detail.author.avatar} alt={detail.author.nickname} />
          <div>
            <strong>{detail.author.nickname}</strong>
            <p>{detail.author.bio ?? '攻略创作者'}</p>
          </div>
        </button>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>正文</h2>
        </div>
        <p className={styles.content}>{detail.content}</p>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>店铺清单</h2>
          <span>{detail.merchantList.length}</span>
        </div>
        <div className={styles.linkList}>
          {detail.merchantList.map((merchant) => (
            <button key={merchant.id} type="button" className={styles.linkCard} onClick={() => void navigate(`/merchants/${merchant.id}`)}>
              <strong>{merchant.name ?? `商户 #${merchant.id}`}</strong>
              <span>进入商户详情</span>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>关联榜单</h2>
          <span>{detail.rankingRefs.length}</span>
        </div>
        <div className={styles.linkList}>
          {detail.rankingRefs.map((ranking) => (
            <button key={ranking.id} type="button" className={styles.linkCard} onClick={() => void navigate(`/rankings/${ranking.id}`)}>
              <strong>{ranking.title}</strong>
              <span>{ranking.summary}</span>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>相关内容</h2>
        </div>
        <div className={styles.relatedGrid}>
          {detail.relatedContents.map((item) => (
            <button
              key={item.id}
              type="button"
              className={styles.relatedCard}
              onClick={() => {
                const nextRoute = item.postType === 'GUIDE' ? `/guides/${item.id}` : `/posts/${item.id}`;
                void navigate(nextRoute);
              }}
            >
              <img src={item.cover} alt={item.title} />
              <div>
                <span>{item.postType}</span>
                <h3>{item.title}</h3>
              </div>
            </button>
          ))}
        </div>
      </section>

      <footer className={styles.actionBar}>
        <PrimaryButton onClick={() => void navigate(detail.merchantList[0] ? `/merchants/${detail.merchantList[0].id}` : '/search')}>
          去关联商户
        </PrimaryButton>
      </footer>
    </div>
  );
}

function resolveErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
