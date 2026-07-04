import { useMutation } from '@tanstack/react-query';
import { orderApi } from '@smartlife/api';
import type { OrderPreview } from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import styles from './OrderPreviewPage.module.scss';

type PreviewState = {
  preview?: OrderPreview;
  claimId?: number;
  taskNo?: string;
};

export function OrderPreviewPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const state = (location.state as PreviewState | null) ?? null;

  const createMutation = useMutation({
    mutationFn: () => {
      if (!state?.claimId) {
        throw new Error('missing claimId');
      }
      return orderApi.create({ claimId: state.claimId });
    },
    onSuccess: (result) => {
      void navigate(`/orders/${result.orderNo}`);
    }
  });

  if (!state?.preview) {
    return (
      <div className={styles.page}>
        <EmptyStateCard title="订单预览缺失" description="请从券详情重新进入下单流程。" />
      </div>
    );
  }

  const { preview } = state;

  return (
    <div className={styles.page}>
      <Link to={`/merchants/${preview.merchant.id}`} className={styles.backLink}>返回商户</Link>
      <section className={styles.card}>
        <p>{preview.sourceType === 'FLASH_SALE' ? '秒杀订单' : '普通团购'}</p>
        <h1>{preview.merchant.name}</h1>
        <strong>¥{preview.payAmount}</strong>
        <span>{preview.notice}</span>
      </section>

      <section className={styles.card}>
        <h2>券信息</h2>
        <p>{preview.coupon.title}</p>
        <small>{preview.coupon.startTime} - {preview.coupon.endTime}</small>
      </section>

      <footer className={styles.actionBar}>
        <button
          type="button"
          className={styles.secondaryButton}
          onClick={() => void navigate(-1)}
        >
          返回
        </button>
        <PrimaryButton
          disabled={createMutation.isPending || preview.sourceType === 'FLASH_SALE'}
          onClick={() => {
            if (preview.sourceType === 'FLASH_SALE' && preview.existingOrderNo) {
              void navigate(`/orders/${preview.existingOrderNo}`);
              return;
            }
            createMutation.mutate();
          }}
        >
          {preview.sourceType === 'FLASH_SALE' ? '前往支付' : '创建订单'}
        </PrimaryButton>
      </footer>
    </div>
  );
}
