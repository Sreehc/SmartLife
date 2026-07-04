import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { chatApi, orderApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useNavigate, useParams } from 'react-router-dom';
import styles from './OrderDetailPage.module.scss';

export function OrderDetailPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const params = useParams();
  const orderNo = params.orderNo ?? '';

  const detailQuery = useQuery({
    queryKey: queryKeys.order.detail(orderNo),
    enabled: orderNo.length > 0,
    queryFn: () => orderApi.detail(orderNo)
  });

  const payMutation = useMutation({
    mutationFn: () => orderApi.pay(orderNo),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.order.detail(orderNo) });
      await queryClient.invalidateQueries({ queryKey: queryKeys.order.list() });
    }
  });

  const cancelMutation = useMutation({
    mutationFn: () => orderApi.cancel(orderNo),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.order.detail(orderNo) });
      await queryClient.invalidateQueries({ queryKey: queryKeys.order.list() });
    }
  });

  const chatMutation = useMutation({
    mutationFn: () => chatApi.createSession({ orderId: order.orderId, sourcePage: 'ORDER_DETAIL' }),
    onSuccess: (session) => {
      void navigate(`/chat/sessions/${session.sessionId}`);
    }
  });

  if (detailQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeleton} /></div>;
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <div className={styles.page}>
        <EmptyStateCard title="订单详情加载失败" description="请稍后重试。" />
      </div>
    );
  }

  const order = detailQuery.data;
  const canPay = order.status === 'PENDING_PAYMENT';
  const canAfterSale = order.status === 'PAID' && !order.afterSaleStatus;

  return (
    <div className={styles.page}>
      <Link to="/orders" className={styles.backLink}>返回订单列表</Link>
      <section className={styles.hero}>
        <p>{order.status}</p>
        <h1>{order.merchant.name}</h1>
        <strong>¥{order.payAmount}</strong>
        <span>{order.coupon.title}</span>
      </section>

      <section className={styles.panel}>
        <h2>核销信息</h2>
        <p>核销码：{order.verifyCode || '支付后生成'}</p>
        <p>支付时间：{order.payTime ?? '待支付'}</p>
        <p>核销时间：{order.verifiedAt ?? '待核销'}</p>
      </section>

      {order.afterSaleStatus ? (
        <section className={styles.panel}>
          <h2>售后状态</h2>
          <p>{order.afterSaleStatus}</p>
          <span>{order.afterSaleReason ?? '暂无备注'}</span>
        </section>
      ) : null}

      <footer className={styles.actionBar}>
        {canPay ? (
          <>
            <button type="button" className={styles.secondaryButton} onClick={() => cancelMutation.mutate()}>
              取消订单
            </button>
            <PrimaryButton disabled={payMutation.isPending} onClick={() => payMutation.mutate()}>
              模拟支付
            </PrimaryButton>
          </>
        ) : canAfterSale ? (
          <>
            <button type="button" className={styles.secondaryButton} onClick={() => void navigate('/orders')}>
              返回列表
            </button>
            <PrimaryButton onClick={() => void navigate(`/orders/${order.orderNo}/after-sale`)}>
              申请售后
            </PrimaryButton>
          </>
        ) : (
          <>
            <button type="button" className={styles.secondaryButton} onClick={() => chatMutation.mutate()}>
              {chatMutation.isPending ? '连接客服...' : '联系客服'}
            </button>
            <PrimaryButton onClick={() => void navigate(`/merchants/${order.merchant.id}`)}>
              再去看看
            </PrimaryButton>
          </>
        )}
      </footer>
    </div>
  );
}
