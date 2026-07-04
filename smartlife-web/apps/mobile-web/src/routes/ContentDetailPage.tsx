import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { contentApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import { InteractionNotice } from './components/InteractionNotice';
import styles from './ContentDetailPage.module.scss';

export function ContentDetailPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { authStatus } = useAuth();
  const { postId: postIdParam } = useParams();
  const postId = Number(postIdParam);
  const [commentValue, setCommentValue] = useState('');
  const [notice, setNotice] = useState<{ message: string; tone?: 'default' | 'success' | 'error' } | null>(null);

  const detailQuery = useQuery({
    queryKey: queryKeys.content.detail(postId),
    enabled: Number.isFinite(postId),
    queryFn: () => contentApi.getPostDetail(postId)
  });

  const likeMutation = useMutation({
    mutationFn: () => contentApi.likePost(postId),
    onSuccess: async () => {
      setNotice({ message: '点赞状态已更新', tone: 'success' });
      await invalidateDetail();
    },
    onError: (error) => setNotice({ message: resolveErrorMessage(error, '点赞失败'), tone: 'error' })
  });

  const favoriteMutation = useMutation({
    mutationFn: () => contentApi.favoritePost(postId),
    onSuccess: async () => {
      setNotice({ message: '收藏状态已更新', tone: 'success' });
      await invalidateDetail();
    },
    onError: (error) => setNotice({ message: resolveErrorMessage(error, '收藏失败'), tone: 'error' })
  });

  const commentMutation = useMutation({
    mutationFn: () => contentApi.commentPost(postId, commentValue.trim()),
    onSuccess: async () => {
      setNotice({ message: '评论已发布', tone: 'success' });
      setCommentValue('');
      await invalidateDetail();
    },
    onError: (error) => setNotice({ message: resolveErrorMessage(error, '评论失败'), tone: 'error' })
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
        <EmptyStateCard title="内容详情加载失败" description={resolveErrorMessage(detailQuery.error, '请稍后重试，或从首页重新进入。')} />
      </div>
    );
  }

  const detail = detailQuery.data;

  async function invalidateDetail() {
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: queryKeys.content.detail(postId) }),
      queryClient.invalidateQueries({ queryKey: queryKeys.content.feed.list() }),
      queryClient.invalidateQueries({ queryKey: queryKeys.home.feed.list() }),
      queryClient.invalidateQueries({ queryKey: queryKeys.creator.detail(detail.author.id) })
    ]);
  }

  return (
    <div className={styles.page}>
      {notice ? <InteractionNotice message={notice.message} tone={notice.tone} /> : null}

      <section className={styles.gallery}>
        <Link to="/" className={styles.backButton}>
          返回
        </Link>
        <div className={styles.coverFrame}>
          <img
            src={detail.mediaList[0]?.coverUrl ?? detail.mediaList[0]?.mediaUrl}
            alt={detail.title}
          />
        </div>
        {detail.mediaList.length > 1 ? (
          <div className={styles.mediaRail}>
            {detail.mediaList.slice(1).map((media) => (
              <div key={media.mediaUrl} className={styles.mediaThumb}>
                <img src={media.coverUrl ?? media.mediaUrl} alt={detail.title} />
                <span>{media.mediaType === 'VIDEO' ? '视频' : '图片'}</span>
              </div>
            ))}
          </div>
        ) : null}
      </section>

      <section className={styles.heroCard}>
        <div className={styles.heroTop}>
          <span className={styles.typePill}>{detail.postType}</span>
          <strong>{detail.publishedAt}</strong>
        </div>
        <h1>{detail.title}</h1>
        <p className={styles.bodyCopy}>{detail.content}</p>

        <button
          type="button"
          className={styles.authorCard}
          onClick={() => void navigate(`/creators/${detail.author.id}`)}
        >
          <img src={detail.author.avatar} alt={detail.author.nickname} />
          <div>
            <strong>{detail.author.nickname}</strong>
            <p>{detail.author.bio ?? '城市生活分享者'}</p>
          </div>
        </button>

        <div className={styles.metricRow}>
          <span>{detail.likeCount} 点赞</span>
          <span>{detail.favoriteCount} 收藏</span>
          <span>{detail.commentCount} 评论</span>
        </div>

        {detail.topics.length ? (
          <div className={styles.topicWrap}>
            {detail.topics.map((topic) => (
              <span key={topic}>#{topic}</span>
            ))}
          </div>
        ) : null}
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>关联商户</h2>
          <span>{detail.relatedMerchants.length}</span>
        </div>
        <div className={styles.merchantList}>
          {detail.relatedMerchants.map((merchant) => (
            <button
              key={merchant.id}
              type="button"
              className={styles.linkCard}
              onClick={() => void navigate(`/merchants/${merchant.id}`)}
            >
              <strong>{merchant.name ?? `商户 #${merchant.id}`}</strong>
              <span>进入商户详情</span>
            </button>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>评论区</h2>
          <span>{detail.comments.length}</span>
        </div>
        <div className={styles.commentComposer}>
          <textarea
            rows={3}
            value={commentValue}
            placeholder={authStatus === 'authenticated' ? '写下你的真实感受...' : '登录后可发表评论'}
            disabled={authStatus !== 'authenticated'}
            onChange={(event) => setCommentValue(event.target.value)}
          />
          <PrimaryButton
            onClick={() => {
              if (authStatus !== 'authenticated') {
                void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
                return;
              }
              if (!commentValue.trim()) {
                setNotice({ message: '评论内容不能为空', tone: 'error' });
                return;
              }
              commentMutation.mutate();
            }}
            disabled={commentMutation.isPending}
          >
            {commentMutation.isPending ? '发布中...' : '发布评论'}
          </PrimaryButton>
        </div>
        <div className={styles.commentList}>
          {detail.comments.map((comment) => (
            <article key={comment.id} className={styles.commentCard}>
              <div className={styles.commentHead}>
                <img src={comment.userAvatar} alt={comment.userNickname} />
                <div>
                  <strong>{comment.userNickname}</strong>
                  <span>{comment.createdAt}</span>
                </div>
              </div>
              <p>{comment.content}</p>
            </article>
          ))}
        </div>
      </section>

      <section className={styles.panel}>
        <div className={styles.panelHeader}>
          <h2>相关内容</h2>
          <span>{detail.relatedContents.length}</span>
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
                <p>{item.author.nickname}</p>
              </div>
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
              return;
            }
            likeMutation.mutate();
          }}
        >
          {likeMutation.isPending ? '提交中...' : detail.interaction.liked ? '已赞' : '点赞'}
        </button>
        <button
          type="button"
          className={styles.secondaryAction}
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
              return;
            }
            favoriteMutation.mutate();
          }}
        >
          {favoriteMutation.isPending ? '提交中...' : detail.interaction.favorited ? '已藏' : '收藏'}
        </button>
        <PrimaryButton
          onClick={() => void navigate(detail.relatedMerchants[0] ? `/merchants/${detail.relatedMerchants[0].id}` : '/search')}
        >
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
