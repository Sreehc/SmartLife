import { useEffect, useRef, useState } from 'react';
import type { MapPoiItem } from '@smartlife/types';
import { loadAmapSdk } from './amap';
import styles from './MapCanvas.module.scss';

type AmapCanvasProps = {
  amapKey: string;
  pois: MapPoiItem[];
  activeMerchantId: number | null;
  onMarkerSelect: (merchantId: number) => void;
};

type MarkerStoreItem = {
  merchantId: number;
  marker: {
    setMap: (map: unknown | null) => void;
    setContent?: (content: string) => void;
  };
};

export function AmapCanvas({ amapKey, pois, activeMerchantId, onMarkerSelect }: AmapCanvasProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<{ setFitView: () => void; destroy: () => void } | null>(null);
  const markersRef = useRef<MarkerStoreItem[]>([]);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    let disposed = false;

    async function mountMap() {
      if (!containerRef.current) {
        return;
      }

      try {
        const AMap = await loadAmapSdk(amapKey);
        if (disposed || !containerRef.current) {
          return;
        }

        const center = resolveCenter(pois);
        const map = new AMap.Map(containerRef.current, {
          viewMode: '3D',
          zoom: 12,
          center,
          mapStyle: 'amap://styles/whitesmoke'
        });

        mapRef.current = map;
        markersRef.current = pois.map((poi) => {
          const marker = new AMap.Marker({
            position: [poi.lng, poi.lat],
            content: markerContent(poi.name, poi.merchantId === activeMerchantId)
          });
          marker.on('click', () => onMarkerSelect(poi.merchantId));
          map.add(marker);
          return { merchantId: poi.merchantId, marker };
        });

        map.setFitView();
      } catch (error) {
        setErrorMessage(error instanceof Error ? error.message : '高德地图初始化失败');
      }
    }

    void mountMap();

    return () => {
      disposed = true;
      markersRef.current.forEach((item) => item.marker.setMap(null));
      markersRef.current = [];
      mapRef.current?.destroy();
      mapRef.current = null;
    };
  }, [amapKey, onMarkerSelect, pois]);

  useEffect(() => {
    markersRef.current.forEach((item) => {
      item.marker.setContent?.(markerContent(String(item.merchantId), item.merchantId === activeMerchantId));
    });
  }, [activeMerchantId]);

  if (errorMessage) {
    return (
      <div className={styles.errorSurface}>
        <strong>地图 SDK 初始化失败</strong>
        <span>{errorMessage}</span>
      </div>
    );
  }

  return <div ref={containerRef} className={styles.canvas} />;
}

function resolveCenter(pois: MapPoiItem[]) {
  if (pois[0]) {
    return [pois[0].lng, pois[0].lat] as [number, number];
  }
  return [121.4737, 31.2304] as [number, number];
}

function markerContent(label: string, active: boolean) {
  return `
    <div style="
      min-width:56px;
      padding:8px 10px;
      border-radius:18px;
      background:${active ? '#1f1a17' : 'rgba(255,255,255,0.92)'};
      color:${active ? '#fff7ef' : '#1f1a17'};
      box-shadow:0 10px 18px rgba(60,44,26,0.14);
      border:1px solid rgba(31,26,23,0.08);
      font-size:12px;
      font-weight:700;
      text-align:center;
    ">${label}</div>
  `;
}
