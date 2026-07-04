import { useQuery } from '@tanstack/react-query';
import { queryKeys, rankingApi } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import { useCity } from '../providers/CityProvider';
import styles from './RankingsPage.module.scss';

const boardTabs = [
  { value: '', label: '全部榜单' },
  { value: 'CITY_POPULAR', label: '热门榜' },
  { value: 'CITY_REPUTATION', label: '口碑榜' },
  { value: 'CATEGORY_TOP', label: '品类榜' }
] as const;

export function RankingsPage() {
  const navigate = useNavigate();
  const { selectedCity } = useCity();
  const activeBoardType = '';

  const rankingsQuery = useQuery({
    queryKey: queryKeys.ranking.list({ cityId: selectedCity?.id, boardType: activeBoardType }),
    enabled: Boolean(selectedCity?.id),
    queryFn: () =>
      rankingApi.list({
        cityId: selectedCity!.id,
        boardType: activeBoardType || undefined
      })
  });

  return (
    <div className={styles.page}>
      <Link to="/" className={styles.backLink}>
        返回首页
      </Link>

      <section className={styles.hero}>
        <p className={styles.eyebrow}>榜单频道</p>
        <h1>{selectedCity?.name ?? '当前城市'}榜单精选</h1>
        <p>把 5.3 的承接页升级成真实榜单频道，榜单项可继续进入榜单详情或商户详情。</p>
      </section>

      <section className={styles.tabRow}>
        {boardTabs.map((tab) => (
          <button
            key={tab.value || 'ALL'}
            type="button"
            className={[styles.tabButton, activeBoardType === tab.value ? styles.tabButtonActive : ''].join(' ')}
          >
            {tab.label}
          </button>
        ))}
      </section>

      {rankingsQuery.isError ? (
        <EmptyStateCard title="榜单加载失败" description="可以先回首页浏览推荐流，稍后再试。" />
      ) : null}

      {!rankingsQuery.isPending && !rankingsQuery.data?.length ? (
        <EmptyStateCard title="当前城市暂无榜单" description="等待增量数据继续补齐后，这里会展示真实榜单频道。" />
      ) : null}

      <section className={styles.list}>
        {rankingsQuery.data?.map((ranking) => (
          <button key={ranking.id} type="button" className={styles.listCard} onClick={() => void navigate(`/rankings/${ranking.id}`)}>
            <span className={styles.eyebrow}>{ranking.boardType}</span>
            <h2>{ranking.title}</h2>
            <p>{ranking.summary}</p>
            <strong>{ranking.topMerchantName ?? ranking.topGuideTitle ?? '查看详情'}</strong>
          </button>
        ))}
      </section>
    </div>
  );
}
