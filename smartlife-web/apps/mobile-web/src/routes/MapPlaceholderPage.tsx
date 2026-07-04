import { useEffect, useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { mapApi, queryKeys } from '@smartlife/api';
import type { MapCategoryChip, MapPoiItem } from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import { useCity } from '../providers/CityProvider';
import { AmapCanvas } from './components/AmapCanvas';
import { FallbackMapCanvas } from './components/FallbackMapCanvas';
import styles from './MapPage.module.scss';

const categoryChips: MapCategoryChip[] = [
  { key: 'recommend', title: '推荐' },
  { key: 'food', title: '美食', category: '美食' },
  { key: 'coffee', title: '咖啡', category: '咖啡' },
  { key: 'play', title: '玩乐', category: '玩乐' },
  { key: 'spot', title: '景点', category: '景点' },
  { key: 'shop', title: '购物', category: '购物' }
];

const mapVendor = (import.meta.env.VITE_MAP_VENDOR || 'amap').toLowerCase();
const amapKey = import.meta.env.VITE_AMAP_KEY || '';

export function MapPlaceholderPage() {
  const navigate = useNavigate();
  const { selectedCity, locatedCity, locationStatus, locateCity } = useCity();
  const [activeChip, setActiveChip] = useState<MapCategoryChip>(categoryChips[0]);
  const [activeMerchantId, setActiveMerchantId] = useState<number | null>(null);
  const [drawerExpanded, setDrawerExpanded] = useState(false);
  const shouldUseAmap = mapVendor === 'amap' && Boolean(amapKey);

  const poisQuery = useQuery({
    queryKey: queryKeys.map.pois.list({
      cityId: selectedCity?.id,
      category: activeChip.category
    }),
    enabled: Boolean(selectedCity?.id),
    queryFn: () =>
      mapApi.getPois({
        cityId: selectedCity!.id,
        category: activeChip.category
      })
  });

  useEffect(() => {
    if (poisQuery.data?.length) {
      setActiveMerchantId((current) =>
        current && poisQuery.data.some((item) => item.merchantId === current)
          ? current
          : poisQuery.data[0]!.merchantId
      );
      return;
    }
    setActiveMerchantId(null);
  }, [poisQuery.data]);

  const drawerQuery = useQuery({
    queryKey: queryKeys.map.drawer.detail(activeMerchantId),
    enabled: Boolean(activeMerchantId),
    queryFn: () => mapApi.getPoiDrawer(activeMerchantId!)
  });

  const activePoi = useMemo(
    () => poisQuery.data?.find((item) => item.merchantId === activeMerchantId) ?? null,
    [activeMerchantId, poisQuery.data]
  );

  return (
    <div className={styles.page}>
      <header className={styles.topBar}>
        <Link to="/" className={styles.backLink}>
          返回
        </Link>
        <button type="button" className={styles.searchBar} onClick={() => void navigate('/search')}>
          <span>搜索附近商户 / 商圈</span>
          <strong>{selectedCity?.name ?? '城市中'}</strong>
        </button>
      </header>

      <section className={styles.chipRow}>
        {categoryChips.map((chip) => (
          <button
            key={chip.key}
            type="button"
            className={[styles.chip, activeChip.key === chip.key ? styles.chipActive : ''].join(' ')}
            onClick={() => setActiveChip(chip)}
          >
            {chip.title}
          </button>
        ))}
      </section>

      <section className={styles.canvasShell}>
        {shouldUseAmap ? (
          <AmapCanvas
            amapKey={amapKey}
            pois={poisQuery.data ?? []}
            activeMerchantId={activeMerchantId}
            onMarkerSelect={(merchantId) => {
              setActiveMerchantId(merchantId);
              setDrawerExpanded(true);
            }}
          />
        ) : (
          <FallbackMapCanvas
            cityName={selectedCity?.name ?? '当前城市'}
            pois={poisQuery.data ?? []}
            activeMerchantId={activeMerchantId}
            onMarkerSelect={(merchantId) => {
              setActiveMerchantId(merchantId);
              setDrawerExpanded(true);
            }}
          />
        )}

        <div className={styles.floatingActions}>
          <button type="button" className={styles.floatButton} onClick={() => void navigate('/rankings')}>
            榜单
          </button>
          <button
            type="button"
            className={styles.floatButton}
            onClick={() => void navigate('/login?redirect=/map')}
          >
            收藏
          </button>
          <button
            type="button"
            className={styles.floatButtonStrong}
            onClick={() => void locateCity()}
          >
            {locationStatus === 'locating' ? '定位中' : '定位'}
          </button>
        </div>

        {!shouldUseAmap ? (
          <div className={styles.fallbackBanner}>
            <strong>高德地图降级态</strong>
            <span>当前未配置 `VITE_AMAP_KEY`，已启用可运行的结构降级模式。</span>
          </div>
        ) : null}
      </section>

      {poisQuery.isError ? (
        <EmptyStateCard
          title="地图点位加载失败"
          description={resolveErrorMessage(poisQuery.error, '请稍后重试，或切换当前城市后再试。')}
        />
      ) : null}

      {!poisQuery.isPending && !poisQuery.data?.length ? (
        <EmptyStateCard
          title="当前筛选下没有点位"
          description="可切换品类、切换城市，或直接去搜索页查看更多结果。"
        />
      ) : null}

      <section className={[styles.drawer, drawerExpanded ? styles.drawerExpanded : ''].join(' ')}>
        <div className={styles.drawerGrip} onClick={() => setDrawerExpanded((value) => !value)} />

        {drawerQuery.isPending ? (
          <div className={styles.drawerLoading}>抽屉加载中...</div>
        ) : null}

        {drawerQuery.data ? (
          <>
            <div className={styles.drawerHeader}>
              <div>
                <p className={styles.drawerEyebrow}>{selectedCity?.name ?? locatedCity?.name ?? '当前城市'}</p>
                <h2>{drawerQuery.data.merchant.name}</h2>
              </div>
              <span className={styles.drawerScore}>{drawerQuery.data.rating.toFixed(1)}</span>
            </div>

            <div className={styles.drawerMeta}>
              <span>人均 ¥{drawerQuery.data.avgPrice}</span>
              <span>{drawerQuery.data.distanceText}</span>
              <span>{drawerQuery.data.couponBrief}</span>
            </div>

            <div className={styles.drawerTags}>
              {drawerQuery.data.merchant.tags.map((tag) => (
                <span key={tag}>{tag}</span>
              ))}
            </div>

            <div className={styles.poiHint}>
              <strong>当前点位</strong>
              <span>
                {activePoi?.name ?? drawerQuery.data.merchant.name} · {activePoi ? `${activePoi.lat.toFixed(3)}, ${activePoi.lng.toFixed(3)}` : '点位同步中'}
              </span>
            </div>

            <div className={styles.drawerActions}>
              <button type="button" className={styles.drawerGhost} onClick={() => void navigate('/search')}>
                搜附近
              </button>
              <PrimaryButton onClick={() => void navigate(`/merchants/${drawerQuery.data!.merchant.id}`)}>
                进入商户详情
              </PrimaryButton>
            </div>
          </>
        ) : null}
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
