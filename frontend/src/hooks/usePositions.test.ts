import { renderHook, waitFor } from '@testing-library/react';
import { usePositions } from './usePositions';
import * as api from '../services/api';
import { Position, PositionType } from '../types/position';

jest.mock('../services/api');

describe('usePositions', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('should fetch and return all positions', async () => {
    const mockPositions: Position[] = [
      {
        id: '1',
        symbol: 'AAPL',
        name: 'Apple Inc.',
        type: PositionType.STOCK,
        quantity: 10,
        purchasePrice: 150.00,
        purchaseCurrency: 'USD',
      },
    ];

    (api.api.getPositions as jest.Mock).mockResolvedValue(mockPositions);

    const { result } = renderHook(() => usePositions());

    await waitFor(() => {
      expect(result.current.positions).toEqual(mockPositions);
      expect(result.current.loading).toBe(false);
    });
  });

  it('should handle loading state', () => {
    (api.api.getPositions as jest.Mock).mockImplementation(
      () => new Promise(() => {}) // Never resolves
    );

    const { result } = renderHook(() => usePositions());

    expect(result.current.loading).toBe(true);
    expect(result.current.positions).toEqual([]);
  });

  it('should handle errors', async () => {
    const error = new Error('Failed to fetch');
    (api.api.getPositions as jest.Mock).mockRejectedValue(error);

    const { result } = renderHook(() => usePositions());

    await waitFor(() => {
      expect(result.current.error).toBe(error);
      expect(result.current.loading).toBe(false);
    });
  });
});

