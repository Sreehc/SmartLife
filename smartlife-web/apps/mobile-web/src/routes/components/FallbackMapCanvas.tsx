import type { MapPoiItem } from '@smartlife/types';
import styles from './MapCanvas.module.scss';

type FallbackMapCanvasProps = {
  cityName: string;
  pois: MapPoiItem[];
  activeMerchantId: number | null;
  onMarkerSelect: (merchantId: number) => void;
};

const markerPositions = [
  { top: '18%', left: '23%' },
  { top: '31%', left: '58%' },
  { top: '48%', left: '42%' },
  { top: '62%', left: '70%' },
  { top: '70%', left: '26%' },
  { top: '38%', left: '78%' }
] as const;

export function FallbackMapCanvas({
  cityName,
  pois,
  activeMerchantId,
  onMarkerSelect
}: FallbackMapCanvasProps) {
  return (
    <div className={styles.fallbackCanvas}>
      <div className={styles.gridTexture} />
      <div className={styles.cityBadge}>{cityName} / 结构降级态</div>
      {pois.map((poi, index) => {
        const position = markerPositions[index % markerPositions.length]!;
        const active = poi.merchantId === activeMerchantId;
        return (
          <button
            key={poi.merchantId}
            type="button"
            className={[styles.marker, active ? styles.markerActive : ''].join(' ')}
            style={position}
            onClick={() => onMarkerSelect(poi.merchantId)}
          >
            <span>{poi.name}</span>
            <strong>{poi.score.toFixed(1)}</strong>
          </button>
        );
      })}
    </div>
  );
}
