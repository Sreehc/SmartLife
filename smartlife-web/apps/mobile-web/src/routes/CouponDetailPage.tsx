import { useMutation, useQuery } from '@tanstack/react-query';
import { couponApi, flashSaleApi, merchantApi, orderApi, queryKeys } from '@smartlife/api';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../providers/AuthProvider';
import styles from './CouponDetailPage.module.scss';

export function CouponDetailPage() {
  const navigate = useNavigate();
  const { authStatus } = useAuth();
  const params = useParams();
  const couponId = Number(params.couponId);

  const detailQuery = useQuery({
    queryKey: queryKeys.coupon.detail(couponId),
    enabled: Number.isFinite(couponId),
    queryFn: () => couponApi.getDetail(couponId)
  });

  const stockQuery = useQuery({
    queryKey: queryKeys.flashSale.stock(couponId),
    enabled: Number.isFinite(couponId) && detailQuery.data?.couponType === 'FLASH_SALE',
    queryFn: () => flashSaleApi.getStock(couponId),
    refetchInterval: 5000
  });

  const claimMutation = useMutation({
    mutationFn: () => couponApi.claim(couponId),
    onSuccess: async (result) => {
      const preview = await orderApi.preview({ claimId: result.claimId });
      void navigate('/orders/preview', {
        state: {
          preview,
          claimId: result.claimId
        }
      });
    }
  });

  const purchaseMutation = useMutation({
    mutationFn: () => flashSaleApi.purchase(couponId),
    onSuccess: async (result) => {
      void navigate(`/flash-sale/tasks/${result.taskNo}`);
    }
  });

  useEffect(() => {
    if (detailQuery.data?.merchantId) {
      void merchantApi.getCoupons(detailQuery.data.merchantId);
    }
  }, [detailQuery.data?.merchantId]);

  if (detailQuery.isPending) {
    return <div className={styles.page}><div className={styles.skeleton} /></div>;
  }

  if (detailQuery.isError || !detailQuery.data) {
    return (
      <div className={styles.page}>
        <Link to="/" className={styles.backLink}>返回首页</Link>
        <EmptyStateCard title="券详情加载失败" description="请稍后重试，或回到商户详情重新进入。" />
      </div>
    );
  }

  const coupon = detailQuery.data;
  const isFlashSale = coupon.couponType === 'FLASH_SALE';
  const isBusy = claimMutation.isPending || purchaseMutation.isPending;

  return (
    <div className={styles.page}>
      <Link to={`/merchants/${coupon.merchantId}`} className={styles.backLink}>返回商户</Link>
      <section className={styles.hero}>
        <p>{coupon.couponType}</p>
        <h1>{coupon.title}</h1>
        <div className={styles.priceRow}>
          <strong>¥{coupon.salePrice}</strong>
          <span>¥{coupon.originPrice}</span>
        </div>
        <small>{coupon.startTime} - {coupon.endTime}</small>
      </section>

      <section className={styles.panel}>
        <h2>活动说明</h2>
        <p>{coupon.description}</p>
        <ul className={styles.metaList}>
          <li>库存：{coupon.availableStock} / {coupon.totalStock}</li>
          <li>限购：每人 {coupon.limitPerUser} 份</li>
          <li>状态：{coupon.status}</li>
          {isFlashSale && stockQuery.data ? <li>抢购状态：{stockQuery.data.status}</li> : null}
        </ul>
      </section>

      {isFlashSale && stockQuery.data ? (
        <section className={styles.panel}>
          <h2>秒杀状态</h2>
          <p>剩余库存：{stockQuery.data.availableStock}</p>
          <p>{stockQuery.data.userPurchased ? '你已参与过本场秒杀' : '可参与抢购'}</p>
        </section>
      ) : null}

      <footer className={styles.actionBar}>
        <button
          type="button"
          className={styles.secondaryButton}
          onClick={() => void navigate(`/merchants/${coupon.merchantId}`)}
        >
          返回商户
        </button>
        <PrimaryButton
          disabled={isBusy}
          onClick={() => {
            if (authStatus !== 'authenticated') {
              void navigate(`/login?redirect=${encodeURIComponent(window.location.pathname)}`);
              return;
            }
            if (isFlashSale) {
              purchaseMutation.mutate();
              return;
            }
            claimMutation.mutate();
          }}
        >
          {isFlashSale ? '立即抢购' : '领券并下单'}
        </PrimaryButton>
      </footer>
    </div>
  );
}
