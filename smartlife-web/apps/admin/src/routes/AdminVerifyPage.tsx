import { useMutation } from '@tanstack/react-query';
import { merchantAdminApi } from '@smartlife/api';
import { PrimaryButton } from '@smartlife/ui';
import { useState } from 'react';
import styles from './AdminVerifyPage.module.scss';

export function AdminVerifyPage() {
  const [verifyCode, setVerifyCode] = useState('');
  const mutation = useMutation({
    mutationFn: () => merchantAdminApi.verifyOrder({ verifyCode })
  });

  return (
    <section className={styles.page}>
      <header className={styles.hero}>
        <p>商家核销</p>
        <h1>到店核销台</h1>
        <span>输入用户订单核销码，完成到店核销。</span>
      </header>

      <section className={styles.panel}>
        <label>
          <span>核销码</span>
          <input
            value={verifyCode}
            onChange={(event) => setVerifyCode(event.target.value)}
            placeholder="例如：SL202605100001"
          />
        </label>
        <PrimaryButton disabled={verifyCode.trim().length === 0 || mutation.isPending} onClick={() => mutation.mutate()}>
          立即核销
        </PrimaryButton>
        {mutation.data ? (
          <div className={styles.resultCard}>
            <strong>{mutation.data.message}</strong>
            <p>订单号：{mutation.data.orderNo}</p>
            <span>状态：{mutation.data.status}</span>
          </div>
        ) : null}
      </section>
    </section>
  );
}
