import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { adminApi, merchantAdminApi, queryKeys } from '@smartlife/api';
import {
  AppShell,
  EmptyStateCard,
  PageSection,
  PrimaryButton
} from '@smartlife/ui';
import { Navigate } from 'react-router-dom';
import { useMemo, useState } from 'react';
import type {
  AdminChatConfigRequest,
  AdminGrowthConfigRequest,
  AdminPostAuditRequest,
  MerchantAdminCouponCreateRequest
} from '@smartlife/types';
import { useAdminAuth } from '../providers/AdminAuthProvider';
import { AdminVerifyPage } from './AdminVerifyPage';
import styles from './AdminHomePage.module.scss';

type WorkspaceMode = 'merchant' | 'operations';

const EMPTY_COUPON_FORM: MerchantAdminCouponCreateRequest = {
  title: '',
  couponType: 'GROUP_BUY',
  originPrice: 199,
  salePrice: 128,
  startTime: '2026-05-10 10:00:00',
  endTime: '2026-05-31 23:59:59',
  limitPerUser: 1,
  description: '到店核销使用，支持周末与节假日。',
  totalStock: 120
};

const EMPTY_AUDIT_FORM: AdminPostAuditRequest = {
  status: 'APPROVED',
  reason: ''
};

const EMPTY_GROWTH_FORM: AdminGrowthConfigRequest = {
  publishNoteGrowth: 8,
  publishGuideGrowth: 15,
  checkinGrowth: 5,
  contentLikedGrowth: 2,
  contentFavoritedGrowth: 3,
  badgeRuleSummary: '首次发布、攻略创作者、高分推荐官、打卡达人'
};

const EMPTY_CHAT_FORM: AdminChatConfigRequest = {
  faqText: '券使用前请关注有效期、核销规则与退款说明。',
  sensitiveWords: '返现,外挂,黄牛',
  toolSwitches: {
    merchant: true,
    coupon: true,
    order: true,
    review: true,
    content: true,
    ranking: true
  },
  humanTransferEnabled: true
};

function formatCurrency(value: number) {
  return `¥${value.toFixed(0)}`;
}

function StatusChip({ status }: { status: string }) {
  return <span className={styles.statusChip}>{status}</span>;
}

export function AdminHomePage() {
  const { isAuthenticated, signOut } = useAdminAuth();
  const queryClient = useQueryClient();
  const [mode, setMode] = useState<WorkspaceMode>('merchant');
  const [couponForm, setCouponForm] = useState<MerchantAdminCouponCreateRequest>(EMPTY_COUPON_FORM);
  const [postAuditForm, setPostAuditForm] = useState<AdminPostAuditRequest>(EMPTY_AUDIT_FORM);
  const [reviewAuditForm, setReviewAuditForm] = useState<AdminPostAuditRequest>(EMPTY_AUDIT_FORM);
  const [growthForm, setGrowthForm] = useState<AdminGrowthConfigRequest>(EMPTY_GROWTH_FORM);
  const [chatForm, setChatForm] = useState<AdminChatConfigRequest>(EMPTY_CHAT_FORM);

  const merchantCouponsQuery = useQuery({
    queryKey: queryKeys.merchantAdmin.coupons,
    queryFn: merchantAdminApi.listCoupons,
    enabled: isAuthenticated && mode === 'merchant'
  });
  const merchantReviewsQuery = useQuery({
    queryKey: queryKeys.merchantAdmin.reviews,
    queryFn: merchantAdminApi.listReviews,
    enabled: isAuthenticated && mode === 'merchant'
  });
  const merchantPostsQuery = useQuery({
    queryKey: queryKeys.merchantAdmin.posts,
    queryFn: merchantAdminApi.listPosts,
    enabled: isAuthenticated && mode === 'merchant'
  });
  const merchantVerifyRecordsQuery = useQuery({
    queryKey: queryKeys.merchantAdmin.verifyRecords,
    queryFn: merchantAdminApi.listVerifyRecords,
    enabled: isAuthenticated && mode === 'merchant'
  });

  const adminUsersQuery = useQuery({
    queryKey: queryKeys.admin.users,
    queryFn: adminApi.listUsers,
    enabled: isAuthenticated && mode === 'operations'
  });
  const adminCouponsQuery = useQuery({
    queryKey: queryKeys.admin.coupons,
    queryFn: adminApi.listCoupons,
    enabled: isAuthenticated && mode === 'operations'
  });
  const adminReviewsQuery = useQuery({
    queryKey: queryKeys.admin.reviews,
    queryFn: adminApi.listReviews,
    enabled: isAuthenticated && mode === 'operations'
  });
  const adminPostsQuery = useQuery({
    queryKey: queryKeys.admin.posts,
    queryFn: adminApi.listPosts,
    enabled: isAuthenticated && mode === 'operations'
  });
  const adminRankingsQuery = useQuery({
    queryKey: queryKeys.admin.rankings,
    queryFn: adminApi.listRankings,
    enabled: isAuthenticated && mode === 'operations'
  });
  const growthConfigQuery = useQuery({
    queryKey: queryKeys.admin.growthConfig,
    queryFn: adminApi.getGrowthConfig,
    enabled: isAuthenticated && mode === 'operations'
  });
  const chatConfigQuery = useQuery({
    queryKey: queryKeys.admin.chatConfig,
    queryFn: adminApi.getChatConfig,
    enabled: isAuthenticated && mode === 'operations'
  });

  const createCouponMutation = useMutation({
    mutationFn: () => merchantAdminApi.createCoupon(couponForm),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.merchantAdmin.coupons });
      setCouponForm(EMPTY_COUPON_FORM);
    }
  });

  const merchantCouponStatusMutation = useMutation({
    mutationFn: ({ couponId, status }: { couponId: number; status: string }) =>
      merchantAdminApi.updateCouponStatus(couponId, status),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.merchantAdmin.coupons });
    }
  });

  const adminCouponStatusMutation = useMutation({
    mutationFn: ({ couponId, status }: { couponId: number; status: string }) =>
      adminApi.updateCouponStatus(couponId, { status }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.coupons });
    }
  });

  const reviewAuditMutation = useMutation({
    mutationFn: (reviewId: number) => adminApi.auditReview(reviewId, reviewAuditForm),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.reviews });
    }
  });

  const postAuditMutation = useMutation({
    mutationFn: (postId: number) => adminApi.auditPost(postId, postAuditForm),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.posts });
    }
  });

  const rankingMutation = useMutation({
    mutationFn: ({
      boardId,
      title,
      summary,
      status
    }: {
      boardId: number;
      title: string;
      summary: string;
      status: string;
    }) => adminApi.updateRanking(boardId, { title, summary, status }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.rankings });
    }
  });

  const growthMutation = useMutation({
    mutationFn: () => adminApi.updateGrowthConfig(growthForm),
    onSuccess: async (data) => {
      setGrowthForm({
        publishNoteGrowth: data.publishNoteGrowth,
        publishGuideGrowth: data.publishGuideGrowth,
        checkinGrowth: data.checkinGrowth,
        contentLikedGrowth: data.contentLikedGrowth,
        contentFavoritedGrowth: data.contentFavoritedGrowth,
        badgeRuleSummary: data.badgeRuleSummary
      });
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.growthConfig });
    }
  });

  const chatMutation = useMutation({
    mutationFn: () => adminApi.updateChatConfig(chatForm),
    onSuccess: async (data) => {
      setChatForm({
        faqText: data.faqText,
        sensitiveWords: data.sensitiveWords,
        toolSwitches: data.toolSwitches,
        humanTransferEnabled: data.humanTransferEnabled
      });
      await queryClient.invalidateQueries({ queryKey: queryKeys.admin.chatConfig });
    }
  });

  const workspaceMeta = useMemo(
    () =>
      mode === 'merchant'
        ? {
            title: '商家端 / 活动与核销工作台',
            subtitle: '覆盖商家活动管理、订单核销、评论查看、内容认领与核销记录。',
            navItems: ['活动管理', '到店核销', '评论查看', '关联内容', '核销记录']
          }
        : {
            title: '运营后台 / 审核与配置中心',
            subtitle: '覆盖活动上下架、内容审核、榜单配置、成长规则与客服配置。',
            navItems: ['用户查询', '活动管理', '评论审核', '内容审核', '榜单配置', '成长规则', '客服配置']
          },
    [mode]
  );

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return (
    <AppShell
      brand="SmartLife Console"
      title={workspaceMeta.title}
      subtitle={workspaceMeta.subtitle}
      navItems={workspaceMeta.navItems}
    >
      <PageSection
        title="工作台切换"
        description="按文档要求共用一个后台壳层，同时承载商家活动管理/核销和运营审核/配置。"
        aside={
          <div className={styles.actionRow}>
            <PrimaryButton onClick={() => setMode('merchant')} disabled={mode === 'merchant'}>
              商家端
            </PrimaryButton>
            <PrimaryButton onClick={() => setMode('operations')} disabled={mode === 'operations'}>
              运营后台
            </PrimaryButton>
            <PrimaryButton onClick={() => signOut()}>退出登录</PrimaryButton>
          </div>
        }
      >
        <div className={styles.workspaceGrid}>
          <article className={styles.workspaceCard}>
            <h3>商家端目标</h3>
            <p>活动创建、上下架、订单核销、评论查看、关联内容查看、核销记录追踪。</p>
          </article>
          <article className={styles.workspaceCard}>
            <h3>运营后台目标</h3>
            <p>优惠券审核、评论审核、内容审核、榜单维护、成长规则配置、客服 FAQ 与开关配置。</p>
          </article>
        </div>
      </PageSection>

      {mode === 'merchant' ? (
        <>
          <PageSection
            title="活动管理"
            description="严格对齐 7.21 后台活动管理页，包含查询结果、状态查看、上下架动作与创建入口。"
          >
            <div className={styles.formCard}>
              <div className={styles.formGrid}>
                <label>
                  <span>活动标题</span>
                  <input
                    value={couponForm.title}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, title: event.target.value }))}
                    placeholder="例如：双人火锅秒杀团"
                  />
                </label>
                <label>
                  <span>活动类型</span>
                  <select
                    value={couponForm.couponType}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, couponType: event.target.value }))}
                  >
                    <option value="GROUP_BUY">普通券</option>
                    <option value="FLASH_SALE">秒杀券</option>
                    <option value="VOUCHER">代金券</option>
                  </select>
                </label>
                <label>
                  <span>原价</span>
                  <input
                    type="number"
                    value={couponForm.originPrice}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, originPrice: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>售价</span>
                  <input
                    type="number"
                    value={couponForm.salePrice}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, salePrice: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>开始时间</span>
                  <input
                    value={couponForm.startTime}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, startTime: event.target.value }))}
                  />
                </label>
                <label>
                  <span>结束时间</span>
                  <input
                    value={couponForm.endTime}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, endTime: event.target.value }))}
                  />
                </label>
                <label>
                  <span>限领</span>
                  <input
                    type="number"
                    value={couponForm.limitPerUser}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, limitPerUser: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>库存</span>
                  <input
                    type="number"
                    value={couponForm.totalStock}
                    onChange={(event) => setCouponForm((prev) => ({ ...prev, totalStock: Number(event.target.value) }))}
                  />
                </label>
              </div>
              <label className={styles.textareaField}>
                <span>使用说明</span>
                <textarea
                  value={couponForm.description}
                  onChange={(event) => setCouponForm((prev) => ({ ...prev, description: event.target.value }))}
                />
              </label>
              <PrimaryButton disabled={createCouponMutation.isPending} onClick={() => createCouponMutation.mutate()}>
                创建活动
              </PrimaryButton>
            </div>

            {merchantCouponsQuery.data?.length ? (
              <div className={styles.tableCard}>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>活动</th>
                      <th>价格</th>
                      <th>库存</th>
                      <th>时间</th>
                      <th>状态</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    {merchantCouponsQuery.data.map((item) => (
                      <tr key={item.couponId}>
                        <td>
                          <strong>{item.title}</strong>
                          <p>{item.couponType}</p>
                        </td>
                        <td>
                          {formatCurrency(item.salePrice)}
                          <span>{formatCurrency(item.originPrice)}</span>
                        </td>
                        <td>{item.availableStock}</td>
                        <td>
                          <span>{item.startTime}</span>
                          <span>{item.endTime}</span>
                        </td>
                        <td><StatusChip status={item.status} /></td>
                        <td>
                          <div className={styles.inlineButtons}>
                            <button
                              type="button"
                              onClick={() => merchantCouponStatusMutation.mutate({ couponId: item.couponId, status: 'ONLINE' })}
                            >
                              上架
                            </button>
                            <button
                              type="button"
                              onClick={() => merchantCouponStatusMutation.mutate({ couponId: item.couponId, status: 'OFFLINE' })}
                            >
                              下架
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <EmptyStateCard title="暂无活动" description="先创建一张普通券或秒杀券，形成商家活动闭环。" />
            )}
          </PageSection>

          <PageSection
            title="商家核销"
            description="严格对齐 7.20 商家核销页：核销码输入、订单摘要与确认核销。"
          >
            <AdminVerifyPage />
          </PageSection>

          <PageSection title="评论查看" description="商家可查看最新评论、评分与状态，支撑差评处理与服务改进。">
            {merchantReviewsQuery.data?.length ? (
              <div className={styles.listGrid}>
                {merchantReviewsQuery.data.map((item) => (
                  <article key={item.reviewId} className={styles.infoCard}>
                    <header>
                      <strong>{item.userNickname}</strong>
                      <StatusChip status={item.status} />
                    </header>
                    <p>评分：{item.score}</p>
                    <p>{item.content}</p>
                    <span>{item.createdAt}</span>
                  </article>
                ))}
              </div>
            ) : (
              <EmptyStateCard title="暂无评论" description="当前商户还没有可展示的评论数据。" />
            )}
          </PageSection>

          <PageSection title="关联内容" description="查看认领到当前商户的笔记/攻略及互动表现。">
            {merchantPostsQuery.data?.length ? (
              <div className={styles.listGrid}>
                {merchantPostsQuery.data.map((item) => (
                  <article key={item.postId} className={styles.infoCard}>
                    <header>
                      <strong>{item.title}</strong>
                      <StatusChip status={item.status} />
                    </header>
                    <p>{item.postType} / {item.relationType}</p>
                    <p>作者：{item.authorName}</p>
                    <p>互动：赞 {item.likeCount} · 藏 {item.favoriteCount} · 评 {item.commentCount}</p>
                    <span>{item.publishedAt}</span>
                  </article>
                ))}
              </div>
            ) : (
              <EmptyStateCard title="暂无关联内容" description="内容认领与商户关联数据会在社区内容链路稳定后持续沉淀。" />
            )}
          </PageSection>

          <PageSection title="核销记录" description="展示已执行的核销结果与异常日志，满足审计和门店复盘。">
            {merchantVerifyRecordsQuery.data?.length ? (
              <div className={styles.tableCard}>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>订单号</th>
                      <th>核销码</th>
                      <th>结果</th>
                      <th>时间</th>
                    </tr>
                  </thead>
                  <tbody>
                    {merchantVerifyRecordsQuery.data.map((item) => (
                      <tr key={item.recordId}>
                        <td>{item.orderNo}</td>
                        <td>{item.verifyCode}</td>
                        <td><StatusChip status={item.verifyResult} /></td>
                        <td>{item.createdAt}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <EmptyStateCard title="暂无核销记录" description="产生真实核销后，这里会展示成功/失败日志。" />
            )}
          </PageSection>
        </>
      ) : (
        <>
          <PageSection title="用户管理" description="运营侧最小用户查询能力，展示用户状态与成长值。">
            {adminUsersQuery.data?.length ? (
              <div className={styles.tableCard}>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>用户</th>
                      <th>邮箱</th>
                      <th>状态</th>
                      <th>等级</th>
                      <th>成长值</th>
                    </tr>
                  </thead>
                  <tbody>
                    {adminUsersQuery.data.map((item) => (
                      <tr key={item.userId}>
                        <td>{item.nickname}</td>
                        <td>{item.email}</td>
                        <td><StatusChip status={item.status} /></td>
                        <td>{item.level ?? '-'}</td>
                        <td>{item.growthValue ?? '-'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <EmptyStateCard title="暂无用户数据" description="本地种子尚未提供更多运营用户样本。" />
            )}
          </PageSection>

          <PageSection title="活动管理" description="按 7.21 页面结构提供筛选结果、状态查看和上下架操作。">
            {adminCouponsQuery.data?.length ? (
              <div className={styles.tableCard}>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>商户 / 活动</th>
                      <th>类型</th>
                      <th>售价</th>
                      <th>库存</th>
                      <th>状态</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    {adminCouponsQuery.data.map((item) => (
                      <tr key={item.couponId}>
                        <td>
                          <strong>{item.title}</strong>
                          <p>{item.merchantName}</p>
                        </td>
                        <td>{item.couponType}</td>
                        <td>{formatCurrency(item.salePrice)}</td>
                        <td>{item.availableStock}</td>
                        <td><StatusChip status={item.status} /></td>
                        <td>
                          <div className={styles.inlineButtons}>
                            <button
                              type="button"
                              onClick={() => adminCouponStatusMutation.mutate({ couponId: item.couponId, status: 'APPROVED' })}
                            >
                              审核通过
                            </button>
                            <button
                              type="button"
                              onClick={() => adminCouponStatusMutation.mutate({ couponId: item.couponId, status: 'OFFLINE' })}
                            >
                              下线
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <EmptyStateCard title="暂无活动数据" description="当前没有可审核或可下架的活动。" />
            )}
          </PageSection>

          <PageSection title="评论审核" description="运营审核评论内容，支持通过/驳回并记录原因。">
            <div className={styles.auditToolbar}>
              <select
                value={reviewAuditForm.status}
                onChange={(event) => setReviewAuditForm((prev) => ({ ...prev, status: event.target.value }))}
              >
                <option value="APPROVED">通过</option>
                <option value="REJECTED">驳回</option>
              </select>
              <input
                value={reviewAuditForm.reason ?? ''}
                onChange={(event) => setReviewAuditForm((prev) => ({ ...prev, reason: event.target.value }))}
                placeholder="审核备注"
              />
            </div>
            {adminReviewsQuery.data?.length ? (
              <div className={styles.listGrid}>
                {adminReviewsQuery.data.map((item) => (
                  <article key={item.reviewId} className={styles.infoCard}>
                    <header>
                      <strong>{item.merchantName}</strong>
                      <StatusChip status={item.status} />
                    </header>
                    <p>{item.userNickname} · 评分 {item.score}</p>
                    <p>{item.content}</p>
                    <div className={styles.inlineButtons}>
                      <button type="button" onClick={() => reviewAuditMutation.mutate(item.reviewId)}>执行审核</button>
                    </div>
                  </article>
                ))}
              </div>
            ) : (
              <EmptyStateCard title="暂无评论审核项" description="当前评论数据已处理完毕。" />
            )}
          </PageSection>

          <PageSection title="内容审核" description="覆盖帖子、攻略、短视频、打卡内容的审核入口。">
            <div className={styles.auditToolbar}>
              <select
                value={postAuditForm.status}
                onChange={(event) => setPostAuditForm((prev) => ({ ...prev, status: event.target.value }))}
              >
                <option value="PUBLISHED">通过并公开</option>
                <option value="REJECTED">驳回</option>
                <option value="OFFLINE">下线</option>
              </select>
              <input
                value={postAuditForm.reason ?? ''}
                onChange={(event) => setPostAuditForm((prev) => ({ ...prev, reason: event.target.value }))}
                placeholder="审核说明"
              />
            </div>
            {adminPostsQuery.data?.length ? (
              <div className={styles.listGrid}>
                {adminPostsQuery.data.map((item) => (
                  <article key={item.postId} className={styles.infoCard}>
                    <header>
                      <strong>{item.title}</strong>
                      <StatusChip status={item.status} />
                    </header>
                    <p>{item.postType} · 作者 {item.authorName}</p>
                    <p>关联商户：{item.merchantName ?? '未关联'}</p>
                    <div className={styles.inlineButtons}>
                      <button type="button" onClick={() => postAuditMutation.mutate(item.postId)}>执行审核</button>
                    </div>
                  </article>
                ))}
              </div>
            ) : (
              <EmptyStateCard title="暂无内容审核项" description="当前没有待处理的帖子或攻略内容。" />
            )}
          </PageSection>

          <PageSection title="榜单配置" description="维护榜单头部信息与状态，榜单项刷新入口后续继续扩展。">
            {adminRankingsQuery.data?.length ? (
              <div className={styles.listGrid}>
                {adminRankingsQuery.data.map((item) => (
                  <article key={item.boardId} className={styles.infoCard}>
                    <header>
                      <strong>{item.title}</strong>
                      <StatusChip status={item.status} />
                    </header>
                    <p>{item.boardType}</p>
                    <p>{item.summary}</p>
                    <p>Top 商户：{item.topMerchantName ?? '待补充'}</p>
                    <div className={styles.inlineButtons}>
                      <button
                        type="button"
                        onClick={() =>
                          rankingMutation.mutate({
                            boardId: item.boardId,
                            title: item.title,
                            summary: item.summary,
                            status: item.status === 'ONLINE' ? 'OFFLINE' : 'ONLINE'
                          })
                        }
                      >
                        切换状态
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            ) : (
              <EmptyStateCard title="暂无榜单配置" description="榜单种子数据不足时，这里会为空态。" />
            )}
          </PageSection>

          <PageSection title="成长规则配置" description="配置成长值与徽章规则摘要，对齐 5.6 成长体系。">
            <div className={styles.formCard}>
              <div className={styles.formGrid}>
                <label>
                  <span>发布笔记</span>
                  <input
                    type="number"
                    value={growthForm.publishNoteGrowth}
                    onChange={(event) => setGrowthForm((prev) => ({ ...prev, publishNoteGrowth: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>发布攻略</span>
                  <input
                    type="number"
                    value={growthForm.publishGuideGrowth}
                    onChange={(event) => setGrowthForm((prev) => ({ ...prev, publishGuideGrowth: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>打卡</span>
                  <input
                    type="number"
                    value={growthForm.checkinGrowth}
                    onChange={(event) => setGrowthForm((prev) => ({ ...prev, checkinGrowth: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>被点赞</span>
                  <input
                    type="number"
                    value={growthForm.contentLikedGrowth}
                    onChange={(event) => setGrowthForm((prev) => ({ ...prev, contentLikedGrowth: Number(event.target.value) }))}
                  />
                </label>
                <label>
                  <span>被收藏</span>
                  <input
                    type="number"
                    value={growthForm.contentFavoritedGrowth}
                    onChange={(event) =>
                      setGrowthForm((prev) => ({ ...prev, contentFavoritedGrowth: Number(event.target.value) }))
                    }
                  />
                </label>
              </div>
              <label className={styles.textareaField}>
                <span>徽章规则摘要</span>
                <textarea
                  value={growthForm.badgeRuleSummary}
                  onChange={(event) => setGrowthForm((prev) => ({ ...prev, badgeRuleSummary: event.target.value }))}
                />
              </label>
              <div className={styles.formFootnote}>
                当前配置更新时间：{growthConfigQuery.data?.updatedAt ?? '未读取'}
              </div>
              <PrimaryButton disabled={growthMutation.isPending} onClick={() => growthMutation.mutate()}>
                保存成长规则
              </PrimaryButton>
            </div>
          </PageSection>

          <PageSection title="客服配置" description="配置 FAQ、敏感词与人工客服开关，支撑 5.7 AI 客服。">
            <div className={styles.formCard}>
              <label className={styles.textareaField}>
                <span>FAQ 兜底文案</span>
                <textarea
                  value={chatForm.faqText}
                  onChange={(event) => setChatForm((prev) => ({ ...prev, faqText: event.target.value }))}
                />
              </label>
              <label className={styles.textareaField}>
                <span>敏感词</span>
                <textarea
                  value={chatForm.sensitiveWords}
                  onChange={(event) => setChatForm((prev) => ({ ...prev, sensitiveWords: event.target.value }))}
                />
              </label>
              <div className={styles.switchGrid}>
                {Object.entries(chatForm.toolSwitches).map(([key, value]) => (
                  <label key={key} className={styles.switchItem}>
                    <span>{key}</span>
                    <input
                      type="checkbox"
                      checked={value}
                      onChange={(event) =>
                        setChatForm((prev) => ({
                          ...prev,
                          toolSwitches: {
                            ...prev.toolSwitches,
                            [key]: event.target.checked
                          }
                        }))
                      }
                    />
                  </label>
                ))}
                <label className={styles.switchItem}>
                  <span>人工客服</span>
                  <input
                    type="checkbox"
                    checked={chatForm.humanTransferEnabled}
                    onChange={(event) =>
                      setChatForm((prev) => ({ ...prev, humanTransferEnabled: event.target.checked }))
                    }
                  />
                </label>
              </div>
              <div className={styles.formFootnote}>
                当前配置更新时间：{chatConfigQuery.data?.updatedAt ?? '未读取'}
              </div>
              <PrimaryButton disabled={chatMutation.isPending} onClick={() => chatMutation.mutate()}>
                保存客服配置
              </PrimaryButton>
            </div>
          </PageSection>
        </>
      )}
    </AppShell>
  );
}
