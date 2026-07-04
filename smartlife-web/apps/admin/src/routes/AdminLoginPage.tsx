import { useMutation } from '@tanstack/react-query';
import { adminApi, merchantAdminApi } from '@smartlife/api';
import { PrimaryButton } from '@smartlife/ui';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAdminAuth } from '../providers/AdminAuthProvider';
import styles from './AdminLoginPage.module.scss';

export function AdminLoginPage() {
  const navigate = useNavigate();
  const { signIn } = useAdminAuth();
  const [loginMode, setLoginMode] = useState<'merchant' | 'operations'>('merchant');
  const [email, setEmail] = useState('user1@smartlife.local');
  const [code, setCode] = useState('');
  const [debugCode, setDebugCode] = useState<string | null>(null);

  const sendCodeMutation = useMutation({
    mutationFn: () =>
      loginMode === 'merchant'
        ? merchantAdminApi.sendCode({ email })
        : adminApi.sendCode({ email }),
    onSuccess: (result) => {
      setDebugCode(result.debugCode ?? null);
    }
  });

  const loginMutation = useMutation({
    mutationFn: () =>
      loginMode === 'merchant'
        ? merchantAdminApi.login({ email, code })
        : adminApi.login({ email, code }),
    onSuccess: (result) => {
      signIn(result);
      void navigate('/', { replace: true });
    }
  });

  return (
    <div className={styles.page}>
      <section className={styles.card}>
        <div className={styles.modeSwitch}>
          <button
            type="button"
            className={loginMode === 'merchant' ? styles.modeButtonActive : styles.modeButton}
            onClick={() => setLoginMode('merchant')}
          >
            商家端
          </button>
          <button
            type="button"
            className={loginMode === 'operations' ? styles.modeButtonActive : styles.modeButton}
            onClick={() => setLoginMode('operations')}
          >
            运营后台
          </button>
        </div>
        <p>{loginMode === 'merchant' ? '商家端登录' : '运营后台登录'}</p>
        <h1>{loginMode === 'merchant' ? 'SmartLife Merchant Console' : 'SmartLife Operations Console'}</h1>
        <label>
          <span>邮箱</span>
          <input value={email} onChange={(event) => setEmail(event.target.value)} />
        </label>
        <div className={styles.codeRow}>
          <label>
            <span>验证码</span>
            <input value={code} onChange={(event) => setCode(event.target.value)} />
          </label>
          <button type="button" onClick={() => sendCodeMutation.mutate()}>
            发送验证码
          </button>
        </div>
        {debugCode ? <small>开发验证码：{debugCode}</small> : null}
        <PrimaryButton disabled={loginMutation.isPending} onClick={() => loginMutation.mutate()}>
          登录工作台
        </PrimaryButton>
      </section>
    </div>
  );
}
