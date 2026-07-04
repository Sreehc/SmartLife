import { useMutation } from '@tanstack/react-query';
import { orderApi } from '@smartlife/api';
import { PrimaryButton } from '@smartlife/ui';
import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import styles from './AfterSalePage.module.scss';

export function AfterSalePage() {
  const navigate = useNavigate();
  const params = useParams();
  const orderNo = params.orderNo ?? '';
  const [reason, setReason] = useState('');

  const mutation = useMutation({
    mutationFn: () => orderApi.afterSale(orderNo, { reason }),
    onSuccess: () => {
      void navigate(`/orders/${orderNo}`);
    }
  });

  return (
    <div className={styles.page}>
      <Link to={`/orders/${orderNo}`} className={styles.backLink}>返回订单</Link>
      <section className={styles.card}>
        <p>售后申请</p>
        <h1>填写售后原因</h1>
        <textarea
          value={reason}
          onChange={(event) => setReason(event.target.value)}
          placeholder="例如：临时行程变更，无法到店使用。"
        />
      </section>
      <PrimaryButton disabled={reason.trim().length === 0 || mutation.isPending} onClick={() => mutation.mutate()}>
        提交售后申请
      </PrimaryButton>
    </div>
  );
}
