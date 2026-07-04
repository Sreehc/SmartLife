import { Outlet } from 'react-router-dom';
import { AppShell, EmptyStateCard, PageSection, PrimaryButton } from '@smartlife/ui';
import { useAuth } from '../providers/AuthProvider';
import { useCity } from '../providers/CityProvider';

type ShellPageProps = {
  title?: string;
  description?: string;
};

export function ShellPage({
  title = 'SmartLife Mobile Web',
  description = '当前仅初始化应用壳层，业务页面由后续线程接入。'
}: ShellPageProps) {
  const { authStatus, currentUser, signOut } = useAuth();
  const { hotCities, selectedCity, locateCity, locationStatus, cityError, selectCity } = useCity();

  return (
    <AppShell
      brand="SmartLife"
      title={title}
      subtitle="首页 / 地图 / 中央发布 / 消息 / 我的"
      navItems={['首页', '地图', '发布', '消息', '我的']}
    >
      <PageSection
        title="认证与城市状态"
        description="5.2 当前接入邮箱验证码登录、登录态恢复、城市切换和浏览器定位降级。"
        aside={
          authStatus === 'authenticated' ? (
            <PrimaryButton onClick={() => void signOut()}>退出登录</PrimaryButton>
          ) : (
            <PrimaryButton onClick={() => void locateCity()}>
              {locationStatus === 'locating' ? '定位中...' : '定位当前城市'}
            </PrimaryButton>
          )
        }
      >
        <EmptyStateCard
          title={currentUser ? `当前用户：${currentUser.nickname}` : '当前未登录'}
          description={
            currentUser
              ? `邮箱：${currentUser.emailMasked ?? '未提供'}；城市：${selectedCity?.name ?? '未选择'}`
              : `定位状态：${locationStatus}；当前城市：${selectedCity?.name ?? '未选择'}`
          }
        />
        <div>
          {hotCities.map((city) => (
            <button
              key={city.id}
              type="button"
              onClick={() => void selectCity(city)}
              style={{ marginRight: 8, marginBottom: 8 }}
            >
              {city.name}
            </button>
          ))}
        </div>
        {cityError ? <p>{cityError}</p> : null}
      </PageSection>
      <PageSection
        title="C 端应用职责"
        description="mobile-web 只负责移动优先 Web 的一级路由壳层、Provider 装配和页面编排，不在 app 内重复实现共享请求层、公共类型和基础 UI。"
        aside={<PrimaryButton disabled>等待业务模块接入</PrimaryButton>}
      >
        <EmptyStateCard title={title} description={description} />
      </PageSection>
      <Outlet />
    </AppShell>
  );
}
