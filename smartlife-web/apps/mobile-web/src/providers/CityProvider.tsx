import {
  type PropsWithChildren,
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState
} from 'react';
import { cityApi } from '@smartlife/api';
import type { CityInfo, DistrictInfo, LocationStatus } from '@smartlife/types';
import { removeStorage, storageKeys, writeStorage } from '@smartlife/utils';

type CityContextValue = {
  hotCities: CityInfo[];
  selectedCity: CityInfo | null;
  locatedCity: CityInfo | null;
  districtsByCity: DistrictInfo[];
  locationStatus: LocationStatus;
  cityError: string | null;
  selectCity: (city: CityInfo) => Promise<void>;
  locateCity: () => Promise<void>;
};

const CityContext = createContext<CityContextValue | null>(null);

export function CityProvider({ children }: PropsWithChildren) {
  const [hotCities, setHotCities] = useState<CityInfo[]>([]);
  const [selectedCity, setSelectedCity] = useState<CityInfo | null>(null);
  const [locatedCity, setLocatedCity] = useState<CityInfo | null>(null);
  const [districtsByCity, setDistrictsByCity] = useState<DistrictInfo[]>([]);
  const [locationStatus, setLocationStatus] = useState<LocationStatus>('idle');
  const [cityError, setCityError] = useState<string | null>(null);

  useEffect(() => {
    void bootstrapCityState();
  }, []);

  const value = useMemo<CityContextValue>(
    () => ({
      hotCities,
      selectedCity,
      locatedCity,
      districtsByCity,
      locationStatus,
      cityError,
      selectCity,
      locateCity
    }),
    [cityError, districtsByCity, hotCities, locatedCity, locationStatus, selectedCity]
  );

  async function bootstrapCityState() {
    try {
      const cities = await cityApi.getHotCities();
      setHotCities(cities);
      const storedCode = window.localStorage.getItem(storageKeys.lastCityCode);
      const initialCity = cities.find((item) => item.code === storedCode) ?? cities[0] ?? null;
      if (initialCity) {
        await applySelectedCity(initialCity);
      }
    } catch (error) {
      setCityError(resolveErrorMessage(error, '城市数据加载失败'));
    }
  }

  async function applySelectedCity(city: CityInfo) {
    const districts = await cityApi.getDistrictsByCity(city.id);
    setSelectedCity(city);
    setDistrictsByCity(districts);
    window.localStorage.setItem(storageKeys.lastCityCode, city.code);
  }

  async function selectCity(city: CityInfo) {
    setCityError(null);
    try {
      await applySelectedCity(city);
    } catch (error) {
      setCityError(resolveErrorMessage(error, '商圈加载失败'));
    }
  }

  async function locateCity() {
    setCityError(null);
    if (!navigator.geolocation) {
      setLocationStatus('failed');
      return;
    }

    setLocationStatus('locating');
    await new Promise<void>((resolve) => {
      navigator.geolocation.getCurrentPosition(
        async (position) => {
          try {
            const city = await cityApi.getCurrentCity(position.coords.latitude, position.coords.longitude);
            setLocatedCity(city);
            setLocationStatus('success');
            await applySelectedCity(city);
          } catch (error) {
            setLocationStatus('failed');
            setCityError(resolveErrorMessage(error, '当前城市暂未开放或无访问权限'));
          } finally {
            resolve();
          }
        },
        () => {
          setLocationStatus('denied');
          resolve();
        },
        {
          enableHighAccuracy: false,
          timeout: 6_000
        }
      );
    });
  }

  return <CityContext.Provider value={value}>{children}</CityContext.Provider>;
}

export function useCity() {
  const context = useContext(CityContext);
  if (!context) {
    throw new Error('useCity must be used within CityProvider');
  }
  return context;
}

function resolveErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error) {
    return error.message;
  }
  return fallback;
}
