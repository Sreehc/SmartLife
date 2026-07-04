import { useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { contentApi, profileApi, queryKeys } from '@smartlife/api';
import type { ContentFeedItem, ProfileContentTab, UserReviewListItem } from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import styles from './ProfileHomePage.module.scss';

export function ProfileHomePage() {
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const [activeTab, setActiveTab] = useState<ProfileContentTab>('DYNAMIC');

  const dashboardQuery = useQuery({
    queryKey: queryKeys.profile.dashboard,
    queryFn: () => profileApi.getDashboard()
  });

  const insightsQuery = useQuery({
    queryKey: queryKeys.profile.insights,
    queryFn: () => profileApi.getInsights()
  });

  const growthQuery = useQuery({
    queryKey: queryKeys.profile.growth,
    queryFn: () => profileApi.getGrowth()
  });

  const reviewsQuery = useQuery({
    queryKey: queryKeys.profile.reviews,
    queryFn: () => profileApi.getMyReviews(),
    enabled: activeTab === 'REVIEW'
  });

  const dynamicQuery = useQuery({
    queryKey: queryKeys.content.feed.list({ authorId: currentUser?.id, tab: activeTab }),
    queryFn: () =>
      contentApi.getFeed({
        authorId: currentUser?.id,
        pageNo: 1,
        pageSize: 12
      }),
    enabled: Boolean(currentUser?.id) && activeTab !== 'REVIEW'
  });

  const isPending = dashboardQuery.isPending || insightsQuery.isPending || growthQuery.isPending;

  const tabItems = useMemo(() => {
    if (activeTab === 'REVIEW') {
      return reviewsQuery.data ?? [];
    }
    const items = dynamicQuery.data ?? [];
    if (activeTab === 'NOTE') {
      return items.filter((item) => item.postType === 'NOTE' || item.postType === 'SHORT_VIDEO');
    }
    return items;
  }, [activeTab, dynamicQuery.data, reviewsQuery.data]);

  if (isPending) {
    return (
      <div className={styles.page}>
        <div className={styles.heroSkeleton} />
        <div className={styles.panelSkeleton} />
        <div className={styles.panelSkeleton} />
      </div>
    );
  }

  if (dashboardQuery.isError || !dashboardQuery.data || insightsQuery.isError || !insightsQuery.data || growthQuery.isError || !growthQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/" className={styles.backLink}>返回首页</Link>
        <EmptyStateCard title="我的主页加载失败" description="请稍后重试，或重新登录后查看。" />
      </div>
    );
  }

  const dashboard = dashboardQuery.data;
  const insights = insightsQuery.data;
  const growth = growthQuery.data;

  return (
    <div className={styles.page}>
      <Link to="/" className={styles.backLink}>返回首页</Link>

      <section className={styles.hero}>
        <div className={styles.heroTop}>
          <img src={dashboard.user.avatar} alt={dashboard.user.nickname} />
          <div>
            <p className={styles.eyebrow}>我的主页</p>
            <h1>{dashboard.user.nickname}</h1>
            <p>{insights.tasteProfile.summary ?? dashboard.tasteProfileSummary ?? '完善个人简介和偏好，让推荐更懂你。'}</p>
          </div>
        </div>

        <div className={styles.growthCapsule} onClick={() => void navigate('/profile/growth')} role="button" tabIndex={0}>
          <div>
            <span>Lv.{growth.currentLevel}</span>
            <strong>{growth.currentGrowthValue} / {growth.nextLevelThreshold}</strong>
          </div>
          <p>已获得 {growth.badges.length} 枚徽章，查看成长来源与徽章墙</p>
        </div>

        <div className={styles.statGrid}>
          <button type="button" onClick={() => void navigate(`/creators/${dashboard.user.id}/network?tab=fans`)}>
            <span>粉丝</span>
            <strong>{dashboard.fansCount}</strong>
          </button>
          <button type="button" onClick={() => void navigate(`/creators/${dashboard.user.id}/network?tab=follows`)}>
            <span>关注</span>
            <strong>{dashboard.followCount}</strong>
          </button>
          <div>
            <span>获赞</span>
            <strong>{dashboard.likedCount}</strong>
          </div>
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>足迹 / 打卡 / 口味档案</h2>
          <span>成长洞察</span>
        </div>
        <div className={styles.infoGrid}>
          <div className={styles.infoCard}>
            <strong>{insights.footprintStats.cityCount}</strong>
            <span>点亮城市</span>
          </div>
          <div className={styles.infoCard}>
            <strong>{insights.checkinCount}</strong>
            <span>打卡次数</span>
          </div>
          <div className={styles.infoCard}>
            <strong>{insights.tasteProfile.mealCount}</strong>
            <span>口味档案</span>
          </div>
        </div>
        <p className={styles.summary}>{insights.tasteProfile.summary ?? '继续浏览、打卡和评价，口味档案会持续收敛。'}</p>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>快捷功能区</h2>
          <span>资产入口</span>
        </div>
        <div className={styles.quickGrid}>
          {dashboard.quickActions.map((item) => (
            <button key={item.key} type="button" className={styles.quickCard} onClick={() => item.route && void navigate(item.route)}>
              <span className={styles.quickIcon}>{item.icon}</span>
              <strong>{item.title}</strong>
              <span>{item.count ?? 0}</span>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>内容资产</h2>
          <span>动态 / 笔记 / 评价</span>
        </div>
        <div className={styles.tabBar}>
          {(['DYNAMIC', 'NOTE', 'REVIEW'] as ProfileContentTab[]).map((tab) => (
            <button
              key={tab}
              type="button"
              className={[styles.tabButton, activeTab === tab ? styles.tabButtonActive : ''].join(' ')}
              onClick={() => setActiveTab(tab)}
            >
              {tab === 'DYNAMIC' ? '动态' : tab === 'NOTE' ? '笔记' : '评价'}
            </button>
          ))}
        </div>

        {tabItems.length === 0 ? (
          <div className={styles.emptyWrap}>
            <EmptyStateCard
              title={activeTab === 'REVIEW' ? '还没有评价内容' : '还没有发布内容'}
              description={activeTab === 'REVIEW' ? '完成核销后的订单会在这里引导你去评价。' : '去发布一条笔记、短视频或攻略，让主页开始沉淀内容资产。'}
            />
            <PrimaryButton onClick={() => void navigate(activeTab === 'REVIEW' ? '/profile/pending-reviews' : '/publish')}>
              {activeTab === 'REVIEW' ? '去评价' : '去发布'}
            </PrimaryButton>
          </div>
        ) : (
          <div className={styles.contentList}>
            {activeTab === 'REVIEW'
              ? (tabItems as UserReviewListItem[]).map((item) => (
                  <button key={item.reviewId} type="button" className={styles.reviewCard} onClick={() => void navigate(`/merchants/${item.merchantId}`)}>
                    <div>
                      <strong>{item.merchantName}</strong>
                      <p>{item.content || '这条评价暂未填写详细文字。'}</p>
                    </div>
                    <span>{item.score} 分</span>
                  </button>
                ))
              : (tabItems as ContentFeedItem[]).map((item) => (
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
                      <strong>{item.title}</strong>
                      <p>{item.likeCount} 赞 · {item.commentCount} 评论</p>
                    </div>
                  </button>
                ))}
          </div>
        )}
      </section>
    </div>
  );
}
