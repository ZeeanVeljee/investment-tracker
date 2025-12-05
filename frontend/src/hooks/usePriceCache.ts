import { useState, useCallback, useRef } from 'react';
import * as apiService from '../services/api';

interface PriceCacheEntry {
  price: number;
  timestamp: number;
}

// Cache duration: 5 minutes (300000 ms)
const CACHE_DURATION = 5 * 60 * 1000;

export const usePriceCache = () => {
  const [prices, setPrices] = useState<Record<string, number>>({});
  const cacheRef = useRef<Record<string, PriceCacheEntry>>({});

  const getPrice = useCallback(async (symbol: string): Promise<number | null> => {
    const now = Date.now();
    const cached = cacheRef.current[symbol];

    // Check if we have a valid cached price
    if (cached && (now - cached.timestamp) < CACHE_DURATION) {
      return cached.price;
    }

    // Fetch new price
    try {
      const priceData = await apiService.api.getPrice(symbol);
      if (priceData.status === 200) {
        const price = priceData.price;
        // Update cache
        cacheRef.current[symbol] = {
          price,
          timestamp: now,
        };
        // Update state
        setPrices((prev) => ({
          ...prev,
          [symbol]: price,
        }));
        return price;
      }
    } catch (error) {
      console.error(`Failed to fetch price for ${symbol}:`, error);
      // If we have a stale cache, use it
      if (cached) {
        return cached.price;
      }
    }

    return null;
  }, []);

  const getPrices = useCallback(async (symbols: string[]): Promise<Record<string, number>> => {
    const priceMap: Record<string, number> = {};
    const now = Date.now();
    const symbolsToFetch: string[] = [];

    // Check cache for each symbol
    for (const symbol of symbols) {
      const cached = cacheRef.current[symbol];
      if (cached && (now - cached.timestamp) < CACHE_DURATION) {
        priceMap[symbol] = cached.price;
      } else {
        symbolsToFetch.push(symbol);
      }
    }

    // Fetch prices for symbols not in cache
    if (symbolsToFetch.length > 0) {
      const fetchPromises = symbolsToFetch.map(async (symbol) => {
        try {
          const price = await getPrice(symbol);
          if (price !== null) {
            priceMap[symbol] = price;
          }
        } catch (error) {
          console.error(`Failed to fetch price for ${symbol}:`, error);
        }
      });

      await Promise.all(fetchPromises);
    }

    // Update state with all prices
    setPrices((prev) => ({
      ...prev,
      ...priceMap,
    }));

    return priceMap;
  }, [getPrice]);

  const getCachedPrice = useCallback((symbol: string): number | null => {
    const cached = cacheRef.current[symbol];
    if (cached) {
      return cached.price;
    }
    return prices[symbol] || null;
  }, [prices]);

  return {
    prices,
    getPrice,
    getPrices,
    getCachedPrice,
  };
};

