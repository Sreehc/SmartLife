import { useQuery } from '@tanstack/react-query';
import { flashSaleApi, orderApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import styles from './FlashSaleTaskPage.module.scss';

export function FlashSaleTaskPage() {
  const navigate = useNavigate();
  const params = useParams();
  const taskNo = params.taskNo ?? '';

  const taskQuery = useQuery({
    queryKey: queryKeys.flashSale.task(taskNo),
    enabled: taskNo.length > 0,
    queryFn: () => flashSaleApi.getTaskResult(taskNo),
    refetchInterval: (query) => (query.state.data?.purchaseStatus === 'PROCESSING' ? 2000 : false)
  });

  useEffect(() => {
    if (taskQuery.data?.purchaseStatus === 'SUCCESS' && taskQuery.data.orderNo) {
      void orderApi.preview({ taskNo }).then((preview) => {
        void navigate('/orders/preview', {
          state: {
            preview,
            taskNo
          }
        });
      });
    }
  }, [navigate, taskNo, taskQuery.data]);

  if (taskQuery.isPending) {
    return <div className={styles.page}><div className={styles.waitCard}>抢购结果确认中...</div></div>;
  }

  if (taskQuery.isError || !taskQuery.data) {
    return (
      <div className={styles.page}>
        <EmptyStateCard title="抢购结果加载失败" description="请稍后重试，或回到商户页重新发起抢购。" />
      </div>
    );
  }

  const task = taskQuery.data;

  return (
    <div className={styles.page}>
      <section className={styles.waitCard}>
        <p>秒杀任务</p>
        <h1>{task.purchaseStatus === 'PROCESSING' ? '订单处理中' : task.purchaseStatus === 'SUCCESS' ? '抢购成功' : '抢购失败'}</h1>
        <span>{task.message}</span>
      </section>

      <footer className={styles.actionBar}>
        <Link to="/" className={styles.secondaryButton}>返回首页</Link>
        <PrimaryButton
          disabled={task.purchaseStatus === 'PROCESSING'}
          onClick={() => {
            if (task.orderNo) {
              void navigate(`/orders/${task.orderNo}`);
            }
          }}
        >
          {task.purchaseStatus === 'PROCESSING' ? '处理中...' : task.orderNo ? '查看订单' : '等待结果'}
        </PrimaryButton>
      </footer>
    </div>
  );
}
