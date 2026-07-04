import { Link, useNavigate } from 'react-router-dom';
import { PrimaryButton } from '@smartlife/ui';
import styles from './PublishCenterPage.module.scss';

const publishOptions = [
  {
    key: 'checkin',
    title: '打卡',
    subtitle: '快速记录到店体验',
    mode: 'checkin',
    featured: false
  },
  {
    key: 'review',
    title: '写评价',
    subtitle: '从内容化入口写真实感受',
    mode: 'note',
    featured: false
  },
  {
    key: 'note',
    title: '发笔记',
    subtitle: '图文种草或店铺体验分享',
    mode: 'note',
    featured: true
  },
  {
    key: 'inspiration',
    title: '创作灵感',
    subtitle: '先沉淀标题与主题，后续继续完善',
    mode: 'guide',
    featured: false
  },
  {
    key: 'mark',
    title: '标记好去处',
    subtitle: '收藏想去的店并附一句说明',
    mode: 'place-mark',
    featured: false
  }
] as const;

export function PublishCenterPage() {
  const navigate = useNavigate();

  return (
    <div className={styles.overlay}>
      <div className={styles.backdrop} onClick={() => void navigate('/')} />
      <section className={styles.sheet}>
        <header className={styles.header}>
          <div>
            <p className={styles.eyebrow}>发布中心</p>
            <h1>今天想发点什么？</h1>
          </div>
          <Link to="/" className={styles.closeButton}>
            关闭
          </Link>
        </header>

        <div className={styles.optionGrid}>
          {publishOptions.map((option) => (
            <button
              key={option.key}
              type="button"
              className={[styles.optionCard, option.featured ? styles.optionCardFeatured : ''].join(' ')}
              onClick={() => void navigate(`/publish/editor?mode=${option.mode}`)}
            >
              <span className={styles.optionBadge}>{option.key.toUpperCase()}</span>
              <h2>{option.title}</h2>
              <p>{option.subtitle}</p>
            </button>
          ))}
        </div>

        <div className={styles.footer}>
          <PrimaryButton onClick={() => void navigate('/publish/editor?mode=note')}>开始创作</PrimaryButton>
        </div>
      </section>
    </div>
  );
}
