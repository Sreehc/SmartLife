type AMapLngLat = [number, number];

type AMapMarkerLike = {
  setMap: (map: unknown | null) => void;
  on: (eventName: string, handler: () => void) => void;
  setContent?: (content: string) => void;
};

type AMapInstanceLike = {
  add: (marker: unknown) => void;
  setCenter: (lnglat: AMapLngLat) => void;
  setFitView: () => void;
  destroy: () => void;
};

type AMapGlobal = {
  Map: new (
    container: HTMLElement,
    options: {
      viewMode?: string;
      zoom?: number;
      center?: AMapLngLat;
      mapStyle?: string;
    }
  ) => AMapInstanceLike;
  Marker: new (options: {
    position: AMapLngLat;
    content?: string;
    offset?: [number, number];
  }) => AMapMarkerLike;
};

declare global {
  interface Window {
    AMap?: AMapGlobal;
    __smartlifeAmapLoader__?: Promise<AMapGlobal>;
  }
}

export async function loadAmapSdk(amapKey: string) {
  if (window.AMap) {
    return window.AMap;
  }

  if (window.__smartlifeAmapLoader__) {
    return window.__smartlifeAmapLoader__;
  }

  window.__smartlifeAmapLoader__ = new Promise<AMapGlobal>((resolve, reject) => {
    const existing = document.querySelector<HTMLScriptElement>('script[data-smartlife-amap]');
    if (existing) {
      existing.addEventListener('load', () => {
        if (window.AMap) {
          resolve(window.AMap);
        }
      });
      existing.addEventListener('error', () => reject(new Error('高德地图 SDK 加载失败')));
      return;
    }

    const script = document.createElement('script');
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(amapKey)}`;
    script.async = true;
    script.defer = true;
    script.dataset.smartlifeAmap = 'true';
    script.onload = () => {
      if (window.AMap) {
        resolve(window.AMap);
        return;
      }
      reject(new Error('高德地图 SDK 未正确挂载'));
    };
    script.onerror = () => reject(new Error('高德地图 SDK 加载失败'));
    document.head.appendChild(script);
  });

  return window.__smartlifeAmapLoader__;
}
