import { useEffect, useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { chatApi, messageApi, queryKeys } from '@smartlife/api';
import type { MessageCategory, MessageListItem, SocialMessageSummaryItem } from '@smartlife/types';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import styles from './MessageCenterPage.module.scss';

const categories: Array<{ key: MessageCategory; title: string }> = [
  { key: 'SOCIAL', title: '社交互动' },
  { key: 'ORDER', title: '订单消息' },
  { key: 'SYSTEM', title: '系统通知' },
  { key: 'CUSTOMER_SERVICE', title: '客服消息' }
];

export function MessageCenterPage() {
  const navigate = useNavigate();
  const [activeCategory, setActiveCategory] = useState<MessageCategory>('SOCIAL');
  const [activeSocialSubtype, setActiveSocialSubtype] = useState<string | undefined>();

  const summaryQuery = useQuery({
    queryKey: queryKeys.message.socialSummary,
    queryFn: () => messageApi.getSocialSummary()
  });

  const listQuery = useQuery({
    queryKey: queryKeys.message.list({ category: activeCategory, subType: activeSocialSubtype }),
    queryFn: () => messageApi.list({ category: activeCategory, subType: activeSocialSubtype, pageNo: 1, pageSize: 20 })
  });

  useEffect(() => {
    if (!listQuery.data || listQuery.data.length === 0) {
      return;
    }
    void messageApi.markCategoryRead(activeCategory);
  }, [activeCategory, listQuery.data]);

  const socialCards = useMemo<SocialMessageSummaryItem[]>(() => {
    const summary = summaryQuery.data;
    return [
      {
        key: 'LIKE_FAVORITE_HELPFUL',
        title: '点赞 / 收藏 / 有帮助',
        description: '看看谁为你的内容停留',
        count: (summary?.likeCount ?? 0) + (summary?.favoriteCount ?? 0) + (summary?.helpfulCount ?? 0)
      },
      {
        key: 'COMMENT_MENTION',
        title: '评论和 @',
        description: '有人正在回应你的观点',
        count: summary?.commentMentionCount ?? 0
      },
      {
        key: 'NEW_FOLLOWER',
        title: '新增粉丝',
        description: '关注你的新用户都在这里',
        count: summary?.newFollowerCount ?? 0
      }
    ];
  }, [summaryQuery.data]);

  return (
    <div className={styles.page}>
      <Link to="/" className={styles.backLink}>返回首页</Link>

      <section className={styles.headerCard}>
        <div>
          <p className={styles.eyebrow}>消息</p>
          <h1>互动回流与业务提醒</h1>
          <p className={styles.description}>社交互动优先展示，其次是订单、系统和客服消息。</p>
        </div>
        <button type="button" className={styles.friendButton} onClick={() => void navigate('/creators/1/network?tab=follows')}>
          添加好友
        </button>
      </section>

      <section className={styles.noticeBar}>
        <strong>系统提示</strong>
        <span>新增社交消息默认采用聚合已读，不逐条写入持久消息。</span>
      </section>

      <section className={styles.socialGrid}>
        {socialCards.map((item) => (
          <button
            key={item.key}
            type="button"
            className={styles.socialCard}
            onClick={() => {
              setActiveCategory('SOCIAL');
              setActiveSocialSubtype(item.key);
            }}
          >
            <strong>{item.title}</strong>
            <p>{item.description}</p>
            <span>{item.count} 条更新</span>
          </button>
        ))}
      </section>

      <section className={styles.categoryBar}>
        {categories.map((category) => (
          <button
            key={category.key}
            type="button"
            className={[styles.categoryTab, activeCategory === category.key ? styles.categoryTabActive : ''].join(' ')}
            onClick={() => {
              setActiveCategory(category.key);
              if (category.key !== 'SOCIAL') {
                setActiveSocialSubtype(undefined);
              }
            }}
          >
            {category.title}
          </button>
        ))}
      </section>

      {listQuery.isPending ? (
        <section className={styles.list}>
          {Array.from({ length: 4 }).map((_, index) => (
            <div key={index} className={styles.skeletonCard} />
          ))}
        </section>
      ) : null}

      {!listQuery.isPending && (listQuery.data?.length ?? 0) === 0 ? (
        <EmptyStateCard
          title="暂时没有消息"
          description={activeCategory === 'SOCIAL' ? '当你的内容收到点赞、评论或关注时，会优先出现在这里。' : '当前分类还没有新的业务提醒。'}
        />
      ) : null}

      {listQuery.data?.length ? (
        <section className={styles.list}>
          {listQuery.data.map((item) => (
            <MessageCard key={item.id} item={item} />
          ))}
        </section>
      ) : null}
    </div>
  );
}

function MessageCard({ item }: { item: MessageListItem }) {
  const navigate = useNavigate();

  return (
    <article
      className={[styles.messageCard, item.isRead ? styles.messageCardRead : ''].join(' ')}
      onClick={() => {
        if (item.category === 'CUSTOMER_SERVICE' && item.targetId) {
          void navigate(`/chat/sessions/${item.targetId}`);
        }
      }}
      role="button"
      tabIndex={0}
    >
      <div className={styles.messageHead}>
        <div>
          <p className={styles.messageCategory}>{item.category}</p>
          <h2>{item.title}</h2>
        </div>
        <span>{item.createdAt}</span>
      </div>

      <p className={styles.messageContent}>{item.content}</p>

      <div className={styles.messageMeta}>
        <span>{item.actionText}</span>
        {item.actor?.nickname ? <strong>{item.actor.nickname}</strong> : null}
      </div>
    </article>
  );
}
