import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { chatApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import type { ChatMessageItem, ChatStructuredCard } from '@smartlife/types';
import styles from './ChatSessionPage.module.scss';

export function ChatSessionPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { sessionId: sessionIdParam } = useParams();
  const sessionId = Number(sessionIdParam);
  const [inputValue, setInputValue] = useState('');
  const [localPendingMessages, setLocalPendingMessages] = useState<ChatMessageItem[]>([]);

  const sessionQuery = useQuery({
    queryKey: queryKeys.chat.session.messages(sessionId),
    enabled: Number.isFinite(sessionId),
    queryFn: () => chatApi.getMessages(sessionId)
  });

  const sendMutation = useMutation({
    mutationFn: async (content: string) => {
      const optimisticMessage: ChatMessageItem = {
        id: Date.now(),
        senderType: 'USER',
        messageType: 'TEXT',
        content,
        cards: [],
        createdAt: '发送中...'
      };
      setLocalPendingMessages((current) => [...current, optimisticMessage]);
      return chatApi.sendMessage(sessionId, content);
    },
    onSuccess: async () => {
      setInputValue('');
      setLocalPendingMessages([]);
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: queryKeys.chat.session.messages(sessionId) }),
        queryClient.invalidateQueries({ queryKey: queryKeys.message.list() })
      ]);
    },
    onError: () => {
      setLocalPendingMessages([]);
    }
  });

  const transferMutation = useMutation({
    mutationFn: () => chatApi.transfer(sessionId, '用户主动请求转人工'),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.chat.session.messages(sessionId) });
      await queryClient.invalidateQueries({ queryKey: queryKeys.message.list() });
    }
  });

  const closeMutation = useMutation({
    mutationFn: () => chatApi.closeSession(sessionId, '用户主动关闭会话'),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.chat.session.messages(sessionId) });
    }
  });

  const mergedMessages = useMemo(() => {
    return [...(sessionQuery.data?.messages ?? []), ...localPendingMessages];
  }, [localPendingMessages, sessionQuery.data?.messages]);

  if (sessionQuery.isPending) {
    return (
      <div className={styles.page}>
        <div className={styles.heroSkeleton} />
        <div className={styles.messageSkeleton} />
        <div className={styles.messageSkeleton} />
      </div>
    );
  }

  if (sessionQuery.isError || !sessionQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/messages" className={styles.backLink}>返回消息</Link>
        <EmptyStateCard title="客服会话加载失败" description="请稍后重试，或重新从商户详情、订单详情进入客服。" />
      </div>
    );
  }

  const session = sessionQuery.data;
  const isClosed = session.status === 'CLOSED';

  return (
    <div className={styles.page}>
      <Link to="/messages" className={styles.backLink}>返回消息</Link>

      <section className={styles.heroCard}>
        <div>
          <p className={styles.eyebrow}>AI 客服</p>
          <h1>商户咨询与订单协助</h1>
          <p className={styles.description}>先给结论，再补充说明；查询失败时自动切换 FAQ 兜底。</p>
        </div>
        <div className={styles.actionRow}>
          <button type="button" className={styles.secondaryAction} onClick={() => transferMutation.mutate()} disabled={transferMutation.isPending}>
            {transferMutation.isPending ? '提交中...' : '转人工'}
          </button>
          <button type="button" className={styles.secondaryAction} onClick={() => closeMutation.mutate()} disabled={closeMutation.isPending || isClosed}>
            {isClosed ? '会话已关闭' : closeMutation.isPending ? '关闭中...' : '关闭会话'}
          </button>
        </div>
      </section>

      <section className={styles.contextCard}>
        <div className={styles.contextItem}>
          <span>商户</span>
          <strong>{session.context.merchantName ?? '未指定'}</strong>
        </div>
        <div className={styles.contextItem}>
          <span>订单</span>
          <strong>{session.context.orderNo ?? '未指定'}</strong>
        </div>
        <div className={styles.contextItem}>
          <span>状态</span>
          <strong>{session.status}</strong>
        </div>
      </section>

      {session.transferStatus === 'PENDING' ? (
        <section className={styles.noticeBar}>
          <strong>转人工处理中</strong>
          <span>当前会话历史会保留，你仍可查看过往回复。</span>
        </section>
      ) : null}

      <section className={styles.messageList}>
        {mergedMessages.map((message) => (
          <article
            key={message.id}
            className={[styles.messageBubble, message.senderType === 'USER' ? styles.messageBubbleUser : styles.messageBubbleAi].join(' ')}
          >
            <div className={styles.messageMeta}>
              <strong>{resolveSenderName(message.senderType)}</strong>
              <span>{message.createdAt}</span>
            </div>
            <p>{message.content}</p>
            {message.cards?.length ? (
              <div className={styles.cardRail}>
                {message.cards.map((card, index) => (
                  <StructuredCard key={`${message.id}-${card.cardType}-${index}`} card={card} />
                ))}
              </div>
            ) : null}
          </article>
        ))}
      </section>

      <section className={styles.composer}>
        <textarea
          rows={3}
          value={inputValue}
          disabled={isClosed}
          placeholder={isClosed ? '当前会话已关闭，可重新从商户或订单进入客服。' : '例如：这家店现在有什么券？为什么推荐我去这里？'}
          onChange={(event) => setInputValue(event.target.value)}
        />
        <PrimaryButton
          disabled={isClosed || sendMutation.isPending}
          onClick={() => {
            if (!inputValue.trim()) {
              return;
            }
            sendMutation.mutate(inputValue.trim());
          }}
        >
          {sendMutation.isPending ? '发送中...' : '发送消息'}
        </PrimaryButton>
      </section>
    </div>
  );
}

function StructuredCard({ card }: { card: ChatStructuredCard }) {
  if (card.cardType === 'COUPON') {
    return (
      <div className={styles.structuredCard}>
        <span className={styles.cardType}>优惠券</span>
        <strong>{String(card.payload.title ?? '优惠信息')}</strong>
        <p>¥{String(card.payload.salePrice ?? '--')} · {String(card.payload.status ?? '')}</p>
      </div>
    );
  }
  if (card.cardType === 'ORDER_STATUS') {
    return (
      <div className={styles.structuredCard}>
        <span className={styles.cardType}>订单状态</span>
        <strong>{String(card.payload.orderNo ?? '订单')}</strong>
        <p>{String(card.payload.status ?? '')}</p>
      </div>
    );
  }
  if (card.cardType === 'MERCHANT') {
    return (
      <div className={styles.structuredCard}>
        <span className={styles.cardType}>商户信息</span>
        <strong>{String(card.payload.name ?? '商户')}</strong>
        <p>评分 {String(card.payload.rating ?? '--')} · 人均 ¥{String(card.payload.avgPrice ?? '--')}</p>
      </div>
    );
  }
  if (card.cardType === 'CONTENT') {
    return (
      <div className={styles.structuredCard}>
        <span className={styles.cardType}>相关内容</span>
        <strong>{String(card.payload.title ?? '内容')}</strong>
        <p>{String(card.payload.authorName ?? '')}</p>
      </div>
    );
  }
  if (card.cardType === 'RANKING') {
    return (
      <div className={styles.structuredCard}>
        <span className={styles.cardType}>榜单</span>
        <strong>{String(card.payload.title ?? '榜单')}</strong>
        <p>{String(card.payload.summary ?? '')}</p>
      </div>
    );
  }
  return (
    <div className={styles.structuredCard}>
      <span className={styles.cardType}>{card.cardType}</span>
      <strong>结构化信息</strong>
    </div>
  );
}

function resolveSenderName(senderType: string) {
  switch (senderType) {
    case 'USER':
      return '你';
    case 'SYSTEM':
      return '系统';
    default:
      return 'SmartLife AI';
  }
}
