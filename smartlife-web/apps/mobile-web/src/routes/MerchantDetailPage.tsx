import { useMutation, useQuery } from '@tanstack/react-query';
import { chatApi, merchantApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import styles from './MerchantDetailPage.module.scss';

export function MerchantDetailPage() {
  const navigate = useNavigate();
  const { authStatus } = useAuth();
  const params = useParams();
  const merchantId = Number(params.merchantId);

  const detailQuery = useQuery({
    queryKey: queryKeys.merchant.detail(merchantId),
    enabled: Number.isFinite(merchantId),
    queryFn: () => merchantApi.getDetail(merchantId)
  });

  const chatMutation = useMutation({
    mutationFn: () => chatApi.createSession({ merchantId, sourcePage: 'MERCHANT_DETAIL' }),
    onSuccess: (session) => {
      void navigate(`/chat/sessions/${session.sessionId}`);
    }
  });

  if (detailQuery.isPending) {
    return (
      <div className={styles.loadingPage}>
        <div className={styles.heroSkeleton} />
        <div className={styles.sectionSkeleton} />
        <div className={styles.sectionSkeleton} />
      </div>
    );
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <div className={styles.errorPage}>
        <Link to="/" className={styles.backLink}>
          返回首页
        </Link>
        <EmptyStateCard
          title="商户详情加载失败"
          description={resolveErrorMessage(detailQuery.error, '请稍后重试，或从首页重新进入该商户。')}
        />
      </div>
    );
  }

  const detail = detailQuery.data;

  return (
    <div className={styles.page}>
      <section className={styles.gallery}>
        <Link to="/" className={styles.backButton}>
          返回
        </Link>
        <div className={styles.primaryImage}>
          <img src={detail.images[0]} alt={detail.name} />
        </div>
        <div className={styles.galleryStrip}>
          {detail.images.slice(1).map((image) => (
            <div key={image} className={styles.secondaryImage}>
              <img src={image} alt={detail.name} />
            </div>
          ))}
        </div>
      </section>

      <section className={styles.heroCard}>
        <div className={styles.heroHeader}>
          <div>
            <p className={styles.eyebrow}>{detail.businessStatus}</p>
            <h1>{detail.name}</h1>
          </div>
          <span className={styles.ratingPill}>{detail.rating.toFixed(1)}</span>
        </div>

        <div className={styles.metrics}>
          <div>
            <span>月售</span>
            <strong>{detail.saleCount}</strong>
          </div>
          <div>
            <span>人均</span>
            <strong>¥{detail.avgPrice}</strong>
          </div>
          <div>
            <span>距离</span>
            <strong>{detail.distanceText}</strong>
          </div>
        </div>

        <div className={styles.tagWrap}>
          {detail.tags.map((tag) => (
            <span key={tag} className={styles.tag}>
              {tag}
            </span>
          ))}
        </div>

        <p className={styles.address}>{detail.address}</p>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>优惠与团购</h2>
          <span>{detail.couponList.length} 条</span>
        </div>
        <div className={styles.couponList}>
          {detail.couponList.map((coupon) => (
            <button
              key={coupon.id}
              type="button"
              className={styles.couponCard}
              onClick={() => void navigate(`/coupons/${coupon.id}`)}
            >
              <div>
                <p>{coupon.couponType}</p>
                <h3>{coupon.title}</h3>
                <span>{coupon.status}</span>
              </div>
              <div className={styles.priceBlock}>
                <strong>¥{coupon.salePrice}</strong>
                <small>¥{coupon.originPrice}</small>
              </div>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>评论摘要</h2>
          <span>{detail.reviewSummary.totalReviews} 条评价</span>
        </div>
        <p className={styles.summary}>{detail.reviewSummary.summary}</p>
        <div className={styles.keywordWrap}>
          {detail.reviewSummary.keywords.map((keyword) => (
            <span key={keyword.keyword} className={styles.keyword}>
              {keyword.keyword} · {keyword.count}
            </span>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>相关内容与攻略</h2>
          <button type="button" className={styles.linkButton} onClick={() => void navigate('/search')}>
            去搜更多
          </button>
        </div>
        <div className={styles.contentList}>
          {detail.relatedContents.map((content) => (
            <button
              key={content.id}
              type="button"
              className={styles.contentCard}
              onClick={() => {
                if (content.merchantId) {
                  void navigate(`/merchants/${content.merchantId}`);
                }
              }}
            >
              <img src={content.cover} alt={content.title} />
              <div>
                <span>{content.postType}</span>
                <h3>{content.title}</h3>
                <p>{content.authorName}</p>
              </div>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>精选评论</h2>
          <span>{detail.reviews.length} 条</span>
        </div>
        <div className={styles.reviewList}>
          {detail.reviews.map((review) => (
            <article key={review.id} className={styles.reviewCard}>
              <div className={styles.reviewHeader}>
                <strong>{review.userNickname}</strong>
                <span>{review.score} 分</span>
              </div>
              <p>{review.content}</p>
              <div className={styles.reviewImages}>
                {review.images.map((image) => (
                  <img key={image} src={image} alt={review.userNickname} />
                ))}
              </div>
              <small>{review.createdAt}</small>
            </article>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>推荐同类商户</h2>
          <span>{detail.similarMerchants.length} 家</span>
        </div>
        <div className={styles.similarList}>
          {detail.similarMerchants.map((merchant) => (
            <button
              key={merchant.id}
              type="button"
              className={styles.similarCard}
              onClick={() => void navigate(`/merchants/${merchant.id}`)}
            >
              <img src={merchant.cover} alt={merchant.name} />
              <div>
                <h3>{merchant.name}</h3>
                <p>{merchant.couponBrief}</p>
              </div>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>榜单引用</h2>
          <button type="button" className={styles.linkButton} onClick={() => void navigate('/rankings')}>
            查看榜单
          </button>
        </div>
        <div className={styles.rankingList}>
          {detail.rankings.map((ranking) => (
            <button key={ranking.id} type="button" className={styles.rankingCard} onClick={() => void navigate('/rankings')}>
              <span>{ranking.boardType}</span>
              <h3>{ranking.title}</h3>
              <p>{ranking.summary}</p>
              <strong>{ranking.merchantName ?? '查看详情'}</strong>
            </button>
          ))}
        </div>
      </section>

      <footer className={styles.actionBar}>
        <button
          type="button"
          className={styles.secondaryAction}
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
            }
          }}
        >
          收藏
        </button>
        <button
          type="button"
          className={styles.secondaryAction}
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
              return;
            }
            chatMutation.mutate();
          }}
        >
          {chatMutation.isPending ? '连接客服...' : '咨询客服'}
        </button>
        <PrimaryButton
          disabled={false}
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
              return;
            }
            if (detail.couponList.length > 0) {
              void navigate(`/coupons/${detail.couponList[0].id}`);
            }
          }}
        >
          {authStatus === 'authenticated' ? '领券 / 抢购 / 下单' : '登录后领券 / 下单'}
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
