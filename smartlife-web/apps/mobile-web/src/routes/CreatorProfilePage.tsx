import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { creatorApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import { InteractionNotice } from './components/InteractionNotice';
import styles from './CreatorProfilePage.module.scss';

export function CreatorProfilePage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { authStatus } = useAuth();
  const { userId: userIdParam } = useParams();
  const userId = Number(userIdParam);
  const [notice, setNotice] = useState<{ message: string; tone?: 'default' | 'success' | 'error' } | null>(null);

  const profileQuery = useQuery({
    queryKey: queryKeys.creator.detail(userId),
    enabled: Number.isFinite(userId),
    queryFn: () => creatorApi.getProfile(userId)
  });

  const followMutation = useMutation({
    mutationFn: () => creatorApi.follow(userId),
    onSuccess: async (result) => {
      setNotice({ message: result.following ? '已关注该达人' : '已取消关注', tone: 'success' });
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: queryKeys.creator.detail(userId) }),
        queryClient.invalidateQueries({ queryKey: queryKeys.creator.follows(userId) }),
        queryClient.invalidateQueries({ queryKey: queryKeys.creator.fans(userId) })
      ]);
    },
    onError: (error) => setNotice({ message: resolveErrorMessage(error, '关注操作失败'), tone: 'error' })
  });

  if (profileQuery.isPending) {
    return (
      <div className={styles.loadingPage}>
        <div className={styles.heroSkeleton} />
        <div className={styles.panelSkeleton} />
      </div>
    );
  }

  if (profileQuery.isError || !profileQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/" className={styles.backLink}>
          返回首页
        </Link>
        <EmptyStateCard title="达人主页加载失败" description={resolveErrorMessage(profileQuery.error, '请稍后重试。')} />
      </div>
    );
  }

  const profile = profileQuery.data;

  return (
    <div className={styles.page}>
      {notice ? <InteractionNotice message={notice.message} tone={notice.tone} /> : null}

      <Link to="/" className={styles.backLink}>
        返回首页
      </Link>

      <section className={styles.hero} style={profile.backgroundImage ? { backgroundImage: `linear-gradient(rgba(20, 14, 10, 0.42), rgba(20, 14, 10, 0.78)), url(${profile.backgroundImage})` } : undefined}>
        <div className={styles.heroHeader}>
          <img src={profile.avatar} alt={profile.nickname} />
          <div>
            <p className={styles.eyebrow}>达人主页</p>
            <h1>{profile.nickname}</h1>
            <p>{profile.bio}</p>
          </div>
        </div>

        <div className={styles.statGrid}>
          <div>
            <span>粉丝</span>
            <strong>{profile.fansCount}</strong>
          </div>
          <button type="button" onClick={() => void navigate(`/creators/${profile.userId}/network?tab=follows`)}>
            <span>关注</span>
            <strong>{profile.followCount}</strong>
          </button>
          <div>
            <span>获赞</span>
            <strong>{profile.likeReceivedCount}</strong>
          </div>
        </div>

        <div className={styles.badgeRow}>
          {profile.badges.map((badge) => (
            <span key={badge.id}>{badge.name}</span>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>精选内容</h2>
          <span>{profile.featuredPosts.length}</span>
        </div>
        <div className={styles.contentGrid}>
          {profile.featuredPosts.map((item) => (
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
              </div>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>攻略合集</h2>
          <span>{profile.guideCollections.length}</span>
        </div>
        <div className={styles.contentGrid}>
          {profile.guideCollections.map((item) => (
            <button key={item.id} type="button" className={styles.contentCard} onClick={() => void navigate(`/guides/${item.id}`)}>
              <img src={item.cover} alt={item.title} />
              <div>
                <span>{item.postType}</span>
                <h3>{item.title}</h3>
              </div>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>上榜记录</h2>
          <span>{profile.rankingRecords.length}</span>
        </div>
        <div className={styles.linkList}>
          {profile.rankingRecords.map((ranking) => (
            <button key={ranking.id} type="button" className={styles.linkCard} onClick={() => void navigate(`/rankings/${ranking.id}`)}>
              <strong>{ranking.title}</strong>
              <span>{ranking.summary}</span>
            </button>
          ))}
        </div>
      </section>

      <footer className={styles.actionBar}>
        <button type="button" className={styles.secondaryAction} onClick={() => void navigate(`/creators/${profile.userId}/network?tab=fans`)}>
          看粉丝列表
        </button>
        <PrimaryButton
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
              return;
            }
            followMutation.mutate();
          }}
        >
          {followMutation.isPending
            ? '提交中...'
            : authStatus !== 'authenticated'
              ? '登录后关注'
              : profile.isFollowing
                ? '取消关注'
                : '立即关注'}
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
