import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { cityApi, contentApi, merchantApi, queryKeys, uploadApi } from '@smartlife/api';
import type {
  CheckinRequest,
  ContentStatus,
  MerchantSummary,
  PlaceMarkRequest,
  PostMediaItem,
  PostPublishRequest
} from '@smartlife/types';
import { EmptyStateCard, PrimaryButton } from '@smartlife/ui';
import { readStorage, removeStorage, storageKeys, writeStorage } from '@smartlife/utils';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useCity } from '../providers/CityProvider';
import styles from './PublishEditorPage.module.scss';

type PublishMode = 'note' | 'guide' | 'checkin' | 'place-mark';

type PublishDraftState = {
  mode: PublishMode;
  title: string;
  content: string;
  cityId?: number;
  districtId?: number;
  merchantIds: number[];
  topicIds: number[];
  mediaList: PostMediaItem[];
};

const defaultDraft: PublishDraftState = {
  mode: 'note',
  title: '',
  content: '',
  merchantIds: [],
  topicIds: [],
  mediaList: []
};

export function PublishEditorPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [searchParams] = useSearchParams();
  const { selectedCity, districtsByCity } = useCity();
  const initialMode = normalizeMode(searchParams.get('mode'));
  const storedDraft = readStorage<PublishDraftState>(storageKeys.publishDraft);
  const [draft, setDraft] = useState<PublishDraftState>(() => ({
    ...defaultDraft,
    cityId: selectedCity?.id,
    districtId: districtsByCity[0]?.id,
    ...storedDraft,
    mode: initialMode
  }));
  const [merchantKeyword, setMerchantKeyword] = useState('');
  const [submitResult, setSubmitResult] = useState<string | null>(null);

  const merchantQuery = useQuery({
    queryKey: queryKeys.merchant.list({ cityId: selectedCity?.id, keyword: merchantKeyword }),
    enabled: Boolean(selectedCity?.id),
    queryFn: () =>
      merchantApi.search({
        cityId: selectedCity!.id,
        keyword: merchantKeyword || undefined,
        pageNo: 1,
        pageSize: 8
      })
  });

  const uploadMutation = useMutation({
    mutationFn: (file: File) => uploadApi.uploadPostMedia(file),
    onSuccess: (result) => {
      setDraft((current) => {
        const next = {
          ...current,
          mediaList: [...current.mediaList, result]
        };
        writeStorage(storageKeys.publishDraft, next);
        return next;
      });
    }
  });

  const publishMutation = useMutation({
    mutationFn: (status: ContentStatus) => submitByMode(draft, status),
    onSuccess: (result) => {
      removeStorage(storageKeys.publishDraft);
      setSubmitResult(`内容已保存，状态：${result.status}`);
      void queryClient.invalidateQueries({ queryKey: queryKeys.content.feed.list() });
    }
  });

  const selectedMerchant = useMemo(
    () => merchantQuery.data?.find((item) => draft.merchantIds.includes(item.id)) ?? null,
    [draft.merchantIds, merchantQuery.data]
  );

  const topicOptions = [
    { id: 1, label: '周末吃什么' },
    { id: 2, label: '城市散步' },
    { id: 3, label: '氛围感餐厅' },
    { id: 4, label: '夜游灵感' },
    { id: 5, label: '咖啡探店' },
    { id: 6, label: '情侣约会' }
  ] as const;

  return (
    <div className={styles.page}>
      <header className={styles.header}>
        <div>
          <p className={styles.eyebrow}>内容发布</p>
          <h1>{resolveTitle(draft.mode)}</h1>
        </div>
        <Link to="/publish" className={styles.backLink}>
          返回发布中心
        </Link>
      </header>

      <section className={styles.modeRow}>
        {(['note', 'guide', 'checkin', 'place-mark'] as PublishMode[]).map((mode) => (
          <button
            key={mode}
            type="button"
            className={[styles.modeChip, draft.mode === mode ? styles.modeChipActive : ''].join(' ')}
            onClick={() => {
              const next = { ...draft, mode };
              setDraft(next);
              writeStorage(storageKeys.publishDraft, next);
            }}
          >
            {resolveModeLabel(mode)}
          </button>
        ))}
      </section>

      <section className={styles.formSection}>
        <label className={styles.field}>
          <span>标题</span>
          <input
            value={draft.title}
            placeholder="为这条内容起一个能让人想点开的标题"
            onChange={(event) => updateDraft({ title: event.target.value })}
          />
        </label>

        <label className={styles.field}>
          <span>正文</span>
          <textarea
            rows={7}
            value={draft.content}
            placeholder="写下你的真实体验、路线、推荐理由或一句打卡说明"
            onChange={(event) => updateDraft({ content: event.target.value })}
          />
        </label>
      </section>

      <section className={styles.formSection}>
        <div className={styles.fieldGroup}>
          <label className={styles.field}>
            <span>城市</span>
            <select value={draft.cityId ?? selectedCity?.id ?? 0} onChange={(event) => updateDraft({ cityId: Number(event.target.value) })}>
              {[selectedCity].filter(Boolean).map((city) => (
                <option key={city!.id} value={city!.id}>
                  {city!.name}
                </option>
              ))}
            </select>
          </label>

          <label className={styles.field}>
            <span>商圈</span>
            <select value={draft.districtId ?? 0} onChange={(event) => updateDraft({ districtId: Number(event.target.value) })}>
              <option value={0}>暂不选择</option>
              {districtsByCity.map((district) => (
                <option key={district.id} value={district.id}>
                  {district.name}
                </option>
              ))}
            </select>
          </label>
        </div>

        <label className={styles.field}>
          <span>关联商户</span>
          <input
            value={merchantKeyword}
            placeholder="搜索商户名称"
            onChange={(event) => setMerchantKeyword(event.target.value)}
          />
        </label>

        <div className={styles.merchantGrid}>
          {merchantQuery.data?.map((merchant) => (
            <button
              key={merchant.id}
              type="button"
              className={[styles.merchantCard, draft.merchantIds.includes(merchant.id) ? styles.merchantCardActive : ''].join(' ')}
              onClick={() => {
                const merchantIds = draft.merchantIds.includes(merchant.id) ? [] : [merchant.id];
                updateDraft({ merchantIds });
              }}
            >
              <strong>{merchant.name}</strong>
              <span>¥{merchant.avgPrice} · {merchant.rating.toFixed(1)}</span>
            </button>
          ))}
        </div>

        {!merchantQuery.isPending && !merchantQuery.data?.length ? (
          <EmptyStateCard title="暂无可选商户" description="先切城市或调整搜索词，再试一次。" />
        ) : null}
      </section>

      <section className={styles.formSection}>
        <div className={styles.field}>
          <span>话题</span>
          <div className={styles.topicWrap}>
            {topicOptions.map((topic) => (
              <button
                key={topic.id}
                type="button"
                className={[styles.topicChip, draft.topicIds.includes(topic.id) ? styles.topicChipActive : ''].join(' ')}
                onClick={() => {
                  const topicIds = draft.topicIds.includes(topic.id)
                    ? draft.topicIds.filter((item) => item !== topic.id)
                    : [...draft.topicIds, topic.id];
                  updateDraft({ topicIds });
                }}
              >
                #{topic.label}
              </button>
            ))}
          </div>
        </div>
      </section>

      <section className={styles.formSection}>
        <div className={styles.field}>
          <span>媒体上传</span>
          <label className={styles.uploadBox}>
            <input
              type="file"
              accept="image/*,video/*"
              onChange={(event) => {
                const file = event.target.files?.[0];
                if (file) {
                  uploadMutation.mutate(file);
                }
              }}
            />
            <strong>{uploadMutation.isPending ? '上传中...' : '选择图片或视频'}</strong>
            <small>支持本地上传到 `/media/**`，短视频按封面占位处理。</small>
          </label>
        </div>

        <div className={styles.mediaPreviewGrid}>
          {draft.mediaList.map((media) => (
            <div key={media.mediaUrl} className={styles.mediaPreview}>
              <img src={media.coverUrl ?? media.mediaUrl} alt="上传内容" />
              <span>{media.mediaType}</span>
            </div>
          ))}
        </div>
      </section>

      {selectedMerchant ? (
        <section className={styles.summaryCard}>
          <p className={styles.eyebrow}>当前关联商户</p>
          <h2>{selectedMerchant.name}</h2>
          <p>{selectedMerchant.couponBrief}</p>
        </section>
      ) : null}

      {submitResult ? (
        <section className={styles.successNotice}>
          <strong>{submitResult}</strong>
          <button type="button" onClick={() => setSubmitResult(null)}>
            收起
          </button>
        </section>
      ) : null}

      <footer className={styles.actionBar}>
        <button
          type="button"
          className={styles.secondaryAction}
          onClick={() => publishMutation.mutate('DRAFT')}
          disabled={publishMutation.isPending}
        >
          保存草稿
        </button>
        <PrimaryButton
          onClick={() => publishMutation.mutate('PENDING_REVIEW')}
          disabled={publishMutation.isPending || !canSubmit(draft)}
        >
          {publishMutation.isPending ? '提交中...' : '提交审核'}
        </PrimaryButton>
      </footer>
    </div>
  );

  function updateDraft(patch: Partial<PublishDraftState>) {
    setDraft((current) => {
      const next = { ...current, ...patch };
      writeStorage(storageKeys.publishDraft, next);
      return next;
    });
  }

  async function submitByMode(currentDraft: PublishDraftState, status: ContentStatus) {
    if (!currentDraft.cityId) {
      throw new Error('请选择城市');
    }

    if (currentDraft.mode === 'checkin') {
      const payload: CheckinRequest = {
        merchantId: currentDraft.merchantIds[0] ?? 0,
        cityId: currentDraft.cityId,
        districtId: currentDraft.districtId || undefined,
        content: currentDraft.content,
        mediaList: currentDraft.mediaList
      };
      return contentApi.checkin(payload);
    }

    if (currentDraft.mode === 'place-mark') {
      const payload: PlaceMarkRequest = {
        merchantId: currentDraft.merchantIds[0] ?? 0,
        cityId: currentDraft.cityId,
        districtId: currentDraft.districtId || undefined,
        title: currentDraft.title,
        content: currentDraft.content,
        mediaList: currentDraft.mediaList
      };
      return contentApi.markPlace(payload);
    }

    const payload: PostPublishRequest = {
      postType: currentDraft.mode === 'guide' ? 'GUIDE' : 'NOTE',
      title: currentDraft.title,
      content: currentDraft.content,
      cityId: currentDraft.cityId,
      districtId: currentDraft.districtId || undefined,
      status,
      mediaList: currentDraft.mediaList,
      merchantIds: currentDraft.merchantIds,
      topicIds: currentDraft.topicIds
    };
    return contentApi.createPost(payload);
  }
}

function normalizeMode(value: string | null): PublishMode {
  if (value === 'guide' || value === 'checkin' || value === 'place-mark') {
    return value;
  }
  return 'note';
}

function resolveTitle(mode: PublishMode) {
  switch (mode) {
    case 'guide':
      return '发布攻略';
    case 'checkin':
      return '轻量打卡';
    case 'place-mark':
      return '标记好去处';
    default:
      return '发布笔记';
  }
}

function resolveModeLabel(mode: PublishMode) {
  switch (mode) {
    case 'guide':
      return '攻略';
    case 'checkin':
      return '打卡';
    case 'place-mark':
      return '好去处';
    default:
      return '笔记';
  }
}

function canSubmit(draft: PublishDraftState) {
  if (!draft.content.trim()) {
    return false;
  }
  if (draft.mode === 'checkin') {
    return draft.merchantIds.length > 0;
  }
  if (draft.mode === 'place-mark') {
    return Boolean(draft.title.trim()) && draft.merchantIds.length > 0;
  }
  return Boolean(draft.title.trim());
}
