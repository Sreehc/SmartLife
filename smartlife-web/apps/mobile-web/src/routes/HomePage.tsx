import { useInfiniteQuery, useQuery } from '@tanstack/react-query';
import { homeApi, queryKeys } from '@smartlife/api';
import type { BenefitCardSummary, ContentSummary, HomeFeedItem, MerchantSummary, RankingCardSummary } from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useNavigate } from 'react-router-dom';
import { useCity } from '../providers/CityProvider';
import styles from './HomePage.module.scss';

export function HomePage() {
  const navigate = useNavigate();
  const { selectedCity, locationStatus } = useCity();
  const activeChannel = 'city';

  const channelsQuery = useQuery({
    queryKey: queryKeys.home.channels,
    queryFn: () => homeApi.getChannels(activeChannel)
  });

  const feedQuery = useInfiniteQuery({
    queryKey: queryKeys.home.feed.list({ cityId: selectedCity?.id, channel: activeChannel }),
    enabled: Boolean(selectedCity?.id),
    initialPageParam: 1,
    queryFn: ({ pageParam }) =>
      homeApi.getFeed({
        cityId: selectedCity!.id,
        pageNo: pageParam,
        pageSize: 8
      }),
    getNextPageParam: (lastPage) => (lastPage.hasMore ? lastPage.pageNo + 1 : undefined)
  });

  const firstPage = feedQuery.data?.pages[0];
  const items = feedQuery.data?.pages.flatMap((page) => page.items) ?? [];

  return (
    <div className={styles.page}>
      <section className={styles.channelBar}>
        {channelsQuery.data?.map((channel) => (
          <button
            key={channel.key}
            type="button"
            className={[styles.channelTab, channel.active ? styles.channelTabActive : ''].join(' ')}
          >
            {channel.title}
          </button>
        ))}
      </section>

      <section className={styles.hero}>
        <button
          type="button"
          className={styles.searchTrigger}
          onClick={() => void navigate('/search')}
        >
          <span className={styles.searchLabel}>搜商户 / 品类 / 商圈</span>
          <span className={styles.searchTools}>搜</span>
        </button>

        <div className={styles.heroMeta}>
          <div>
            <p className={styles.metaTitle}>浏览状态</p>
            <strong>{selectedCity?.name ?? '未选择城市'}</strong>
          </div>
          <div>
            <p className={styles.metaTitle}>定位反馈</p>
            <strong>{locationStatus === 'denied' ? '当前城市精选' : locationStatus}</strong>
          </div>
        </div>
      </section>

      <section className={styles.categoryGrid}>
        {firstPage?.categories.map((category) => (
          <button
            key={category.id}
            type="button"
            className={styles.categoryCard}
            onClick={() => void navigate(`/search?categoryId=${category.id}&keyword=${encodeURIComponent(category.title)}`)}
          >
            <span className={styles.categoryIcon}>{category.title.slice(0, 1)}</span>
            <span>{category.title}</span>
          </button>
        ))}
      </section>

      <section className={styles.operationGrid}>
        {firstPage?.rankingCards.slice(0, 2).map((ranking, index) => (
          <button
            key={ranking.id}
            type="button"
            className={[styles.operationCard, styles.rankingCard].join(' ')}
            onClick={() => void navigate('/rankings')}
          >
            <span className={styles.operationBadge}>榜 {index + 1}</span>
            <h2>{ranking.title}</h2>
            <p>{ranking.summary}</p>
            <strong>{ranking.merchantName ?? '查看详情'}</strong>
          </button>
        ))}

        {firstPage?.benefitCards.slice(0, 2).map((benefit) => (
          <button
            key={benefit.id}
            type="button"
            className={[styles.operationCard, styles.benefitCard].join(' ')}
            onClick={() => handleBenefitJump(benefit, navigate)}
          >
            <span className={styles.operationBadge}>福利</span>
            <h2>{benefit.title}</h2>
            <p>{benefit.subtitle}</p>
            <strong>{benefit.highlight}</strong>
          </button>
        ))}
      </section>

      {feedQuery.isPending ? (
        <section className={styles.feedGrid}>
          {Array.from({ length: 4 }).map((_, index) => (
            <div key={index} className={styles.skeletonCard} />
          ))}
        </section>
      ) : null}

      {!feedQuery.isPending && !items.length ? (
        <EmptyStateCard
          title="当前城市暂时没有推荐流"
          description="先保留城市状态和搜索入口，等增量数据或运营内容补齐后会自动接入。"
        />
      ) : null}

      {!!items.length ? (
        <section className={styles.feedGrid}>
          {items.map((item) => (
            <FeedCard
              key={item.key}
              item={item}
              onMerchantClick={(merchantId) => void navigate(`/merchants/${merchantId}`)}
              onContentClick={(content) => {
                const nextRoute = content.postType === 'GUIDE' ? `/guides/${content.id}` : `/posts/${content.id}`;
                void navigate(nextRoute);
              }}
              onCreatorClick={(authorId) => void navigate(`/creators/${authorId}`)}
              onRankingClick={(rankingId) => void navigate(rankingId ? `/rankings/${rankingId}` : '/rankings')}
              onSearchClick={(keyword) => void navigate(`/search?keyword=${encodeURIComponent(keyword)}`)}
            />
          ))}
        </section>
      ) : null}

      {feedQuery.hasNextPage ? (
        <div className={styles.loadMoreWrap}>
          <PrimaryButton onClick={() => void feedQuery.fetchNextPage()} disabled={feedQuery.isFetchingNextPage}>
            {feedQuery.isFetchingNextPage ? '加载中...' : '继续浏览更多'}
          </PrimaryButton>
        </div>
      ) : null}

      {feedQuery.isError ? (
        <EmptyStateCard
          title="首页推荐流加载失败"
          description={resolveErrorMessage(feedQuery.error, '请稍后重试或切换城市后再查看。')}
        />
      ) : null}
    </div>
  );
}

type FeedCardProps = {
  item: HomeFeedItem;
  onMerchantClick: (merchantId: number) => void;
  onContentClick: (content: ContentSummary) => void;
  onCreatorClick: (authorId: number) => void;
  onRankingClick: (rankingId?: number) => void;
  onSearchClick: (keyword: string) => void;
};

function FeedCard({ item, onMerchantClick, onContentClick, onCreatorClick, onRankingClick, onSearchClick }: FeedCardProps) {
  if (item.type === 'MERCHANT' && item.merchant) {
    return (
      <button type="button" className={[styles.feedCard, styles.merchantCard].join(' ')} onClick={() => onMerchantClick(item.merchant!.id)}>
        <MerchantCardBody merchant={item.merchant} />
      </button>
    );
  }

  if (item.type === 'CONTENT' && item.content) {
    return (
      <button
        type="button"
        className={[styles.feedCard, styles.contentCard].join(' ')}
        onClick={() => onContentClick(item.content!)}
      >
        <div className={styles.contentCover}>
          <img src={item.content.cover} alt={item.content.title} />
        </div>
        <div className={styles.feedBody}>
          <span className={styles.cardLabel}>{item.content.postType}</span>
          <h3>{item.content.title}</h3>
          <button
            type="button"
            className={styles.authorLink}
            onClick={(event) => {
              event.stopPropagation();
              void onCreatorClick(item.content!.authorId);
            }}
          >
            {item.content.authorName}
          </button>
          <div className={styles.metaRow}>
            <span>{item.content.likeCount} 赞</span>
            <span>{item.content.commentCount} 评论</span>
          </div>
        </div>
      </button>
    );
  }

  if (item.type === 'RANKING' && item.ranking) {
    return (
      <button
        type="button"
        className={[styles.feedCard, styles.rankingCardCompact].join(' ')}
        onClick={() => onRankingClick(item.ranking?.id)}
      >
        <span className={styles.cardLabel}>榜单精选</span>
        <h3>{item.ranking.title}</h3>
        <p>{item.ranking.summary}</p>
        <strong>{item.ranking.merchantName ?? '查看榜单'}</strong>
      </button>
    );
  }

  if (item.type === 'BENEFIT' && item.benefit) {
    return (
      <button
        type="button"
        className={[styles.feedCard, styles.benefitCardCompact].join(' ')}
        onClick={() => {
          if (item.benefit?.merchantId) {
            onMerchantClick(Number(item.benefit.merchantId));
          } else {
            onSearchClick(item.benefit?.title ?? '福利');
          }
        }}
      >
        <span className={styles.cardLabel}>福利精选</span>
        <h3>{item.benefit.title}</h3>
        <p>{item.benefit.subtitle}</p>
        <strong>{item.benefit.highlight}</strong>
      </button>
    );
  }

  return null;
}

function MerchantCardBody({ merchant }: { merchant: MerchantSummary }) {
  return (
    <>
      <div className={styles.merchantCover}>
        <img src={merchant.cover} alt={merchant.name} />
      </div>
      <div className={styles.feedBody}>
        <div className={styles.cardHeader}>
          <span className={styles.cardLabel}>商户</span>
          <span className={styles.score}>{merchant.rating.toFixed(1)}</span>
        </div>
        <h3>{merchant.name}</h3>
        <p>{merchant.couponBrief}</p>
        <div className={styles.tagRow}>
          {merchant.tags.slice(0, 2).map((tag) => (
            <span key={tag} className={styles.tag}>
              {tag}
            </span>
          ))}
        </div>
        <div className={styles.metaRow}>
          <span>月售 {merchant.saleCount}</span>
          <span>¥{merchant.avgPrice}</span>
          <span>{merchant.distanceText}</span>
        </div>
      </div>
    </>
  );
}

function handleBenefitJump(benefit: BenefitCardSummary, navigate: ReturnType<typeof useNavigate>) {
  if (benefit.merchantId) {
    navigate(`/merchants/${benefit.merchantId}`);
    return;
  }
  navigate(`/search?keyword=${encodeURIComponent(benefit.title)}`);
}

function resolveErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
