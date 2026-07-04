import { useMemo, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '@smartlife/api';
import { AppShell, PageSection, PrimaryButton } from '@smartlife/ui';
import { useAuth } from '../providers/AuthProvider';
import styles from './LoginPage.module.scss';

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { signIn } = useAuth();
  const [email, setEmail] = useState('');
  const [code, setCode] = useState('');
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [infoMessage, setInfoMessage] = useState<string | null>(null);
  const [countdown, setCountdown] = useState(0);
  const [submitting, setSubmitting] = useState(false);

  const redirect = useMemo(() => {
    const searchParams = new URLSearchParams(location.search);
    return searchParams.get('redirect') || '/';
  }, [location.search]);

  async function handleSendCode() {
    setErrorMessage(null);
    setInfoMessage(null);

    try {
      const response = await authApi.sendCode({ email });
      setInfoMessage(response.debugCode ? `开发验证码：${response.debugCode}` : '验证码已发送，请检查邮箱');
      setCountdown(60);
      startCountdown();
    } catch (error) {
      setErrorMessage(resolveErrorMessage(error));
    }
  }

  async function handleLogin() {
    setSubmitting(true);
    setErrorMessage(null);

    try {
      const response = await authApi.login({ email, code });
      signIn(response);
      navigate(redirect, { replace: true });
    } catch (error) {
      setErrorMessage(resolveErrorMessage(error));
    } finally {
      setSubmitting(false);
    }
  }

  function startCountdown() {
    const timer = window.setInterval(() => {
      setCountdown((current) => {
        if (current <= 1) {
          window.clearInterval(timer);
          return 0;
        }
        return current - 1;
      });
    }, 1000);
  }

  return (
    <AppShell brand="SmartLife" title="邮箱验证码登录" subtitle="用于恢复登录态、收藏、评价与交易能力">
      <PageSection title="登录" description="未登录状态下可浏览，涉及交易、评价和个性化能力时需登录。">
        <div className={styles.form}>
          <label className={styles.field}>
            <span>邮箱</span>
            <input
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="user@example.com"
              className={styles.input}
            />
          </label>
          <div className={styles.inlineRow}>
            <label className={styles.field}>
              <span>验证码</span>
              <input
                value={code}
                onChange={(event) => setCode(event.target.value)}
                placeholder="6位验证码"
                className={styles.input}
              />
            </label>
            <PrimaryButton disabled={!email || countdown > 0} onClick={() => void handleSendCode()}>
              {countdown > 0 ? `${countdown}s` : '发送验证码'}
            </PrimaryButton>
          </div>
          {infoMessage ? <p className={styles.info}>{infoMessage}</p> : null}
          {errorMessage ? <p className={styles.error}>{errorMessage}</p> : null}
          <PrimaryButton disabled={!email || !code || submitting} onClick={() => void handleLogin()}>
            {submitting ? '登录中...' : '登录'}
          </PrimaryButton>
        </div>
      </PageSection>
    </AppShell>
  );
}

function resolveErrorMessage(error: unknown) {
  if (error instanceof Error) {
    return error.message;
  }
  return '服务异常，请稍后重试';
}
