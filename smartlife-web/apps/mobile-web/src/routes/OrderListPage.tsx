import { useQuery } from '@tanstack/react-query';
import { orderApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard } from '@smartlife/ui';
import { Link, useNavigate } from 'react-router-dom';
import styles from './OrderListPage.module.scss';

export function OrderListPage() {
  const navigate = useNavigate();
  const orderQuery = useQuery({
    queryKey: queryKeys.order.list(),
    queryFn: () => orderApi.list()
  });

  if (orderQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeleton} /></div>;
  }

  if (orderQuery.isError || !orderQuery.data) {
    return (
      <div className={styles.page}>
        <EmptyStateCard title="订单列表加载失败" description="请稍后重试。" />
      </div>
    );
  }

  return (
    <div className={styles.page}>
      <Link to="/profile" className={styles.backLink}>返回我的主页</Link>
      <section className={styles.header}>
        <p>交易中心</p>
        <h1>我的订单</h1>
      </section>
      <div className={styles.list}>
        {orderQuery.data.length === 0 ? (
          <EmptyStateCard title="还没有订单" description="从商户详情领取优惠券或参与秒杀后，订单会出现在这里。" />
        ) : (
          orderQuery.data.map((order) => (
            <button
              key={order.orderNo}
              type="button"
              className={styles.orderCard}
              onClick={() => void navigate(`/orders/${order.orderNo}`)}
            >
              <div>
                <p>{order.status}</p>
                <h2>{order.merchant.name}</h2>
                <span>{order.coupon.title}</span>
              </div>
              <strong>¥{order.payAmount}</strong>
            </button>
          ))
        )}
      </div>
    </div>
  );
}
