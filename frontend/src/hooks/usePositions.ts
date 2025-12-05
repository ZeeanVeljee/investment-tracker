import { useState, useEffect } from 'react';
import { Position } from '../types/position';
import * as apiService from '../services/api';

export const usePositions = () => {
  const [positions, setPositions] = useState<Position[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const fetchPositions = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await apiService.api.getPositions();
      setPositions(data);
    } catch (err) {
      setError(err instanceof Error ? err : new Error('Unknown error'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPositions();
  }, []);

  return { positions, loading, error, refresh: fetchPositions };
};

