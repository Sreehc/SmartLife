import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { creatorApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import { InteractionNotice } from './components/InteractionNotice';
import styles from './CreatorNetworkPage.module.scss';

export function CreatorNetworkPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { authStatus } = useAuth();
  const { userId: userIdParam } = useParams();
  const userId = Number(userIdParam);
  const [searchParams, setSearchParams] = useSearchParams();
  const activeTab = searchParams.get('tab') === 'fans' ? 'fans' : 'follows';
  const [notice, setNotice] = useState<{ message: string; tone?: 'default' | 'success' | 'error' } | null>(null);

  const listQuery = useQuery({
    queryKey: activeTab === 'fans' ? queryKeys.creator.fans(userId) : queryKeys.creator.follows(userId),
    enabled: Number.isFinite(userId),
    queryFn: () => (activeTab === 'fans' ? creatorApi.getFans(userId) : creatorApi.getFollows(userId))
  });

  const followMutation = useMutation({
    mutationFn: (targetUserId: number) => creatorApi.follow(targetUserId),
    onSuccess: async (result) => {
      setNotice({ message: result.following ? '已关注该达人' : '已取消关注', tone: 'success' });
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: queryKeys.creator.follows(userId) }),
        queryClient.invalidateQueries({ queryKey: queryKeys.creator.fans(userId) })
      ]);
    },
    onError: (error) => setNotice({ message: resolveErrorMessage(error, '关注操作失败'), tone: 'error' })
  });

  return (
    <div className={styles.page}>
      {notice ? <InteractionNotice message={notice.message} tone={notice.tone} /> : null}

      <Link to={`/creators/${userId}`} className={styles.backLink}>
        返回达人主页
      </Link>

      <section className={styles.tabRow}>
        <button
          type="button"
          className={[styles.tabButton, activeTab === 'follows' ? styles.tabButtonActive : ''].join(' ')}
          onClick={() => setSearchParams({ tab: 'follows' })}
        >
          关注
        </button>
        <button
          type="button"
          className={[styles.tabButton, activeTab === 'fans' ? styles.tabButtonActive : ''].join(' ')}
          onClick={() => setSearchParams({ tab: 'fans' })}
        >
          粉丝
        </button>
      </section>

      {listQuery.isError ? (
        <EmptyStateCard title="列表加载失败" description={resolveErrorMessage(listQuery.error, '请稍后重试。')} />
      ) : null}

      {!listQuery.isPending && !listQuery.data?.length ? (
        <EmptyStateCard title="当前列表为空" description="等用户关系继续沉淀后，这里会展示真实粉丝与关注列表。" />
      ) : null}

      <section className={styles.list}>
        {listQuery.data?.map((item) => (
          <article key={item.userId} className={styles.listCard}>
            <button type="button" className={styles.profileLink} onClick={() => void navigate(`/creators/${item.userId}`)}>
              <img src={item.avatar} alt={item.nickname} />
              <div>
                <strong>{item.nickname}</strong>
                <p>{item.bio}</p>
                <span>Lv.{item.level} · 粉丝 {item.fansCount} · 关注 {item.followCount}</span>
              </div>
            </button>
            <button
              type="button"
              className={styles.followButton}
              onClick={() => {
                if (authStatus !== 'authenticated') {
                  void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`);
                  return;
                }
                followMutation.mutate(item.userId);
              }}
            >
              {followMutation.isPending ? '处理中...' : item.isFollowing ? '取消关注' : '关注'}
            </button>
          </article>
        ))}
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
