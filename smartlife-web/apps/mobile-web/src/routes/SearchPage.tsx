import { startTransition, useDeferredValue, useEffect, useRef, useState } from 'react';
import { useInfiniteQuery, useQuery } from '@tanstack/react-query';
import { merchantApi, queryKeys, searchApi } from '@smartlife/api';
import type { MerchantSearchParams, MerchantSummary, SearchSuggestItem } from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useCity } from '../providers/CityProvider';
import styles from './SearchPage.module.scss';

const historyKey = 'smartlife.search-history';
const hotKeywords = ['约会餐厅', '咖啡散步', '夜场玩乐', '静安寺 brunch', '西湖观影'];
const categoryOptions = [
  { id: 1, label: '美食' },
  { id: 2, label: '咖啡' },
  { id: 3, label: '玩乐' }
] as const;
const distanceOptions = ['附近优先', '3km 内', '5km 内'] as const;
const priceOptions = ['0-50', '50-100', '100-200', '200+'] as const;
const sortOptions = [
  { value: 'recommend', label: '推荐' },
  { value: 'distance', label: '距离' },
  { value: 'rating', label: '评分' },
  { value: 'price', label: '人均' }
] as const;

export function SearchPage() {
  const navigate = useNavigate();
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [searchParams, setSearchParams] = useSearchParams();
  const { selectedCity, districtsByCity } = useCity();
  const [keyword, setKeyword] = useState(searchParams.get('keyword') ?? '');
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const deferredKeyword = useDeferredValue(keyword.trim());
  const committed = parseSearchParams(searchParams);
  const historyList = readHistory();

  useEffect(() => {
    inputRef.current?.focus();
  }, []);

  useEffect(() => {
    setKeyword(searchParams.get('keyword') ?? '');
  }, [searchParams]);

  const suggestionsQuery = useQuery({
    queryKey: queryKeys.search.suggest.list({ keyword: deferredKeyword }),
    enabled: deferredKeyword.length > 0,
    queryFn: () => searchApi.getSuggestions(deferredKeyword)
  });

  const resultParams: MerchantSearchParams = {
    cityId: selectedCity?.id,
    keyword: committed.keyword || undefined,
    categoryId: committed.categoryId ?? undefined,
    districtId: committed.districtId ?? undefined,
    priceRange: committed.priceRange || undefined,
    sort: committed.sort,
    pageSize: 10
  };

  const resultsQuery = useInfiniteQuery({
    queryKey: queryKeys.merchant.list({
      cityId: resultParams.cityId,
      keyword: resultParams.keyword,
      categoryId: resultParams.categoryId,
      districtId: resultParams.districtId,
      priceRange: resultParams.priceRange,
      sort: resultParams.sort,
      pageSize: resultParams.pageSize
    }),
    enabled: Boolean(selectedCity?.id) && hasCommittedSearch(committed),
    initialPageParam: 1,
    queryFn: ({ pageParam }) =>
      merchantApi.search({
        ...resultParams,
        pageNo: pageParam
      }),
    getNextPageParam: (lastPage, allPages) => (lastPage.length >= 10 ? allPages.length + 1 : undefined)
  });

  const merchants = resultsQuery.data?.pages.flatMap((page) => page) ?? [];
  const isResultMode = hasCommittedSearch(committed);

  return (
    <div className={styles.page}>
      <header className={styles.header}>
        <Link to="/" className={styles.backLink}>
          返回
        </Link>
        <div className={styles.searchBox}>
          <input
            ref={inputRef}
            value={keyword}
            placeholder="搜索商户、商圈、品类"
            onChange={(event) => setKeyword(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === 'Enter') {
                event.preventDefault();
                commitSearch(keyword, committed, setSearchParams);
              }
            }}
          />
          <button type="button" onClick={() => commitSearch(keyword, committed, setSearchParams)}>
            搜索
          </button>
        </div>
      </header>

      {!isResultMode ? (
        <section className={styles.discoveryPanel}>
          {!keyword.trim() ? (
            <>
              <section className={styles.discoveryBlock}>
                <div className={styles.blockHeader}>
                  <h2>最近搜索</h2>
                  {historyList.length ? (
                    <button type="button" className={styles.textAction} onClick={clearHistory}>
                      清空
                    </button>
                  ) : null}
                </div>
                <div className={styles.keywordWrap}>
                  {historyList.length ? (
                    historyList.map((item) => (
                      <button key={item} type="button" className={styles.keywordChip} onClick={() => applyKeyword(item, committed, setSearchParams)}>
                        {item}
                      </button>
                    ))
                  ) : (
                    <EmptyStateCard title="还没有搜索记录" description="输入商户、品类或商圈后会自动沉淀到本地搜索历史。" />
                  )}
                </div>
              </section>

              <section className={styles.discoveryBlock}>
                <div className={styles.blockHeader}>
                  <h2>热搜灵感</h2>
                </div>
                <div className={styles.hotGrid}>
                  {hotKeywords.map((item, index) => (
                    <button key={item} type="button" className={styles.hotCard} onClick={() => applyKeyword(item, committed, setSearchParams)}>
                      <span>#{index + 1}</span>
                      <strong>{item}</strong>
                    </button>
                  ))}
                </div>
              </section>
            </>
          ) : (
            <section className={styles.discoveryBlock}>
              <div className={styles.blockHeader}>
                <h2>搜索联想</h2>
              </div>
              <div className={styles.suggestList}>
                {suggestionsQuery.data?.map((item) => (
                  <button
                    key={`${item.type}-${item.keyword}-${item.merchantId ?? item.districtId ?? item.categoryId ?? 0}`}
                    type="button"
                    className={styles.suggestItem}
                    onClick={() => applySuggestion(item, committed, setSearchParams)}
                  >
                    <span className={styles.suggestType}>{item.type}</span>
                    <strong>{item.keyword}</strong>
                  </button>
                ))}
                {suggestionsQuery.isPending ? (
                  <p className={styles.subtleText}>联想加载中...</p>
                ) : null}
                {suggestionsQuery.isError ? (
                  <p className={styles.subtleText}>{resolveErrorMessage(suggestionsQuery.error, '联想加载失败')}</p>
                ) : null}
              </div>
            </section>
          )}
        </section>
      ) : (
        <>
          <section className={styles.filterBar}>
            <button type="button" className={styles.filterButton} onClick={() => setIsFilterOpen(true)}>
              筛选
            </button>
            {sortOptions.map((option) => (
              <button
                key={option.value}
                type="button"
                className={[styles.sortChip, committed.sort === option.value ? styles.sortChipActive : ''].join(' ')}
                onClick={() => patchParams(setSearchParams, committed, { sort: option.value })}
              >
                {option.label}
              </button>
            ))}
          </section>

          <section className={styles.selectedFilters}>
            {buildSelectedLabels(committed, districtsByCity).map((label) => (
              <span key={label} className={styles.selectedChip}>
                {label}
              </span>
            ))}
          </section>

          {resultsQuery.isPending ? (
            <div className={styles.resultGrid}>
              {Array.from({ length: 4 }).map((_, index) => (
                <div key={index} className={styles.resultSkeleton} />
              ))}
            </div>
          ) : null}

          {!resultsQuery.isPending && !merchants.length ? (
            <EmptyStateCard
              title="没有找到符合条件的商户"
              description="可以调整筛选条件、尝试不同关键词，或者先回首页浏览当前城市推荐。"
            />
          ) : null}

          {!!merchants.length ? (
            <div className={styles.resultGrid}>
              {merchants.map((merchant) => (
                <button
                  key={merchant.id}
                  type="button"
                  className={styles.resultCard}
                  onClick={() => {
                    persistHistory(committed.keyword);
                    void navigate(`/merchants/${merchant.id}`);
                  }}
                >
                  <img src={merchant.cover} alt={merchant.name} className={styles.resultCover} />
                  <div className={styles.resultBody}>
                    <div className={styles.resultHeader}>
                      <h3>{merchant.name}</h3>
                      <span>{merchant.rating.toFixed(1)}</span>
                    </div>
                    <p>{merchant.couponBrief}</p>
                    <div className={styles.inlineTags}>
                      {merchant.tags.slice(0, 3).map((tag) => (
                        <span key={tag}>{tag}</span>
                      ))}
                    </div>
                    <div className={styles.resultMeta}>
                      <span>月售 {merchant.saleCount}</span>
                      <span>¥{merchant.avgPrice}</span>
                      <span>{merchant.distanceText}</span>
                    </div>
                  </div>
                </button>
              ))}
            </div>
          ) : null}

          {resultsQuery.hasNextPage ? (
            <div className={styles.loadMoreWrap}>
              <PrimaryButton onClick={() => void resultsQuery.fetchNextPage()} disabled={resultsQuery.isFetchingNextPage}>
                {resultsQuery.isFetchingNextPage ? '加载中...' : '继续加载'}
              </PrimaryButton>
            </div>
          ) : null}

          {resultsQuery.isError ? (
            <EmptyStateCard
              title="搜索结果加载失败"
              description={resolveErrorMessage(resultsQuery.error, '请稍后重试或切换筛选条件后再查看。')}
            />
          ) : null}
        </>
      )}

      {isFilterOpen ? (
        <div className={styles.sheetBackdrop} onClick={() => setIsFilterOpen(false)}>
          <section className={styles.filterSheet} onClick={(event) => event.stopPropagation()}>
            <div className={styles.sheetHeader}>
              <h2>筛选条件</h2>
              <button type="button" className={styles.textAction} onClick={() => setIsFilterOpen(false)}>
                关闭
              </button>
            </div>

            <FilterGroup title="品类">
              {categoryOptions.map((option) => (
                <SelectableChip
                  key={option.id}
                  active={committed.categoryId === option.id}
                  onClick={() => patchParams(setSearchParams, committed, { categoryId: committed.categoryId === option.id ? null : option.id })}
                >
                  {option.label}
                </SelectableChip>
              ))}
            </FilterGroup>

            <FilterGroup title="区域">
              {districtsByCity.map((district) => (
                <SelectableChip
                  key={district.id}
                  active={committed.districtId === district.id}
                  onClick={() => patchParams(setSearchParams, committed, { districtId: committed.districtId === district.id ? null : district.id })}
                >
                  {district.name}
                </SelectableChip>
              ))}
            </FilterGroup>

            <FilterGroup title="距离">
              {distanceOptions.map((option) => (
                <SelectableChip key={option} active={false}>
                  {option}
                </SelectableChip>
              ))}
            </FilterGroup>

            <FilterGroup title="价格">
              {priceOptions.map((option) => (
                <SelectableChip
                  key={option}
                  active={committed.priceRange === option}
                  onClick={() => patchParams(setSearchParams, committed, { priceRange: committed.priceRange === option ? '' : option })}
                >
                  {option}
                </SelectableChip>
              ))}
            </FilterGroup>

            <FilterGroup title="排序">
              {sortOptions.map((option) => (
                <SelectableChip
                  key={option.value}
                  active={committed.sort === option.value}
                  onClick={() => patchParams(setSearchParams, committed, { sort: option.value })}
                >
                  {option.label}
                </SelectableChip>
              ))}
            </FilterGroup>

            <div className={styles.sheetActions}>
              <button
                type="button"
                className={styles.resetButton}
                onClick={() => {
                  startTransition(() => {
                    const next = new URLSearchParams();
                    if (committed.keyword) {
                      next.set('keyword', committed.keyword);
                    }
                    setSearchParams(next);
                  });
                }}
              >
                重置
              </button>
              <PrimaryButton onClick={() => setIsFilterOpen(false)}>应用筛选</PrimaryButton>
            </div>
          </section>
        </div>
      ) : null}
    </div>
  );
}

function FilterGroup({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section className={styles.group}>
      <h3>{title}</h3>
      <div className={styles.optionWrap}>{children}</div>
    </section>
  );
}

function SelectableChip({
  active,
  children,
  onClick
}: {
  active: boolean;
  children: React.ReactNode;
  onClick?: () => void;
}) {
  return (
    <button
      type="button"
      className={[styles.optionChip, active ? styles.optionChipActive : ''].join(' ')}
      onClick={onClick}
    >
      {children}
    </button>
  );
}

function commitSearch(
  keyword: string,
  committed: ReturnType<typeof parseSearchParams>,
  setSearchParams: ReturnType<typeof useSearchParams>[1]
) {
  const value = keyword.trim();
  persistHistory(value);
  patchParams(setSearchParams, committed, { keyword: value });
}

function applyKeyword(
  keyword: string,
  committed: ReturnType<typeof parseSearchParams>,
  setSearchParams: ReturnType<typeof useSearchParams>[1]
) {
  persistHistory(keyword);
  patchParams(setSearchParams, committed, { keyword });
}

function applySuggestion(
  item: SearchSuggestItem,
  committed: ReturnType<typeof parseSearchParams>,
  setSearchParams: ReturnType<typeof useSearchParams>[1]
) {
  persistHistory(item.keyword);
  patchParams(setSearchParams, committed, {
    keyword: item.type === 'CATEGORY' ? '' : item.keyword,
    categoryId: item.categoryId,
    districtId: item.districtId
  });
}

function patchParams(
  setSearchParams: ReturnType<typeof useSearchParams>[1],
  committed: ReturnType<typeof parseSearchParams>,
  patch: Partial<ReturnType<typeof parseSearchParams>>
) {
  startTransition(() => {
    const nextState = { ...committed, ...patch };
    const next = new URLSearchParams();
    if (nextState.keyword) {
      next.set('keyword', nextState.keyword);
    }
    if (nextState.categoryId) {
      next.set('categoryId', String(nextState.categoryId));
    }
    if (nextState.districtId) {
      next.set('districtId', String(nextState.districtId));
    }
    if (nextState.priceRange) {
      next.set('priceRange', nextState.priceRange);
    }
    if (nextState.sort && nextState.sort !== 'recommend') {
      next.set('sort', nextState.sort);
    }
    setSearchParams(next);
  });
}

function parseSearchParams(searchParams: URLSearchParams) {
  return {
    keyword: searchParams.get('keyword') ?? '',
    categoryId: parseOptionalNumber(searchParams.get('categoryId')),
    districtId: parseOptionalNumber(searchParams.get('districtId')),
    priceRange: searchParams.get('priceRange') ?? '',
    sort: (searchParams.get('sort') as MerchantSearchParams['sort']) ?? 'recommend'
  };
}

function parseOptionalNumber(value: string | null) {
  if (!value) {
    return null;
  }
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function buildSelectedLabels(
  committed: ReturnType<typeof parseSearchParams>,
  districts: Array<{ id: number; name: string }>
) {
  const labels: string[] = [];
  if (committed.keyword) {
    labels.push(`关键词: ${committed.keyword}`);
  }
  if (committed.categoryId) {
    const category = categoryOptions.find((item) => item.id === committed.categoryId);
    if (category) {
      labels.push(`品类: ${category.label}`);
    }
  }
  if (committed.districtId) {
    const district = districts.find((item) => item.id === committed.districtId);
    if (district) {
      labels.push(`区域: ${district.name}`);
    }
  }
  if (committed.priceRange) {
    labels.push(`价格: ${committed.priceRange}`);
  }
  labels.push(`排序: ${sortOptions.find((item) => item.value === committed.sort)?.label ?? '推荐'}`);
  return labels;
}

function hasCommittedSearch(committed: ReturnType<typeof parseSearchParams>) {
  return Boolean(committed.keyword || committed.categoryId || committed.districtId || committed.priceRange || committed.sort !== 'recommend');
}

function readHistory() {
  const raw = window.localStorage.getItem(historyKey);
  if (!raw) {
    return [] as string[];
  }
  try {
    const parsed = JSON.parse(raw) as string[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function persistHistory(keyword: string) {
  const value = keyword.trim();
  if (!value) {
    return;
  }
  const next = [value, ...readHistory().filter((item) => item !== value)].slice(0, 8);
  window.localStorage.setItem(historyKey, JSON.stringify(next));
}

function clearHistory() {
  window.localStorage.removeItem(historyKey);
  window.location.reload();
}

function resolveErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
