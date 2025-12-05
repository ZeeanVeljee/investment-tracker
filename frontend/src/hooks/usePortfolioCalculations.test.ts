import { calculatePortfolioMetrics } from './usePortfolioCalculations';
import { Position, PositionType } from '../types/position';

describe('calculatePortfolioMetrics', () => {
  const mockPositions: Position[] = [
    {
      id: '1',
      symbol: 'AAPL',
      name: 'Apple Inc.',
      type: PositionType.STOCK,
      quantity: 50,
      purchasePrice: 150.00,
      purchaseCurrency: 'USD',
    },
    {
      id: '2',
      symbol: 'BTC',
      name: 'Bitcoin',
      type: PositionType.CRYPTO,
      quantity: 0.5,
      purchasePrice: 38000.00,
      purchaseCurrency: 'USD',
    },
  ];

  const mockPrices = {
    AAPL: 185.78,
    BTC: 41557.30,
  };

  it('should calculate total value correctly', () => {
    const metrics = calculatePortfolioMetrics(mockPositions, mockPrices);
    
    const expectedAAPL = 50 * 185.78;
    const expectedBTC = 0.5 * 41557.30;
    const expectedTotal = expectedAAPL + expectedBTC;
    
    expect(metrics.totalValue).toBeCloseTo(expectedTotal, 2);
  });

  it('should calculate gain/loss correctly', () => {
    const metrics = calculatePortfolioMetrics(mockPositions, mockPrices);
    
    const aaplCost = 50 * 150.00;
    const aaplValue = 50 * 185.78;
    const aaplGain = aaplValue - aaplCost;
    
    expect(metrics.positions[0].gainLoss).toBeCloseTo(aaplGain, 2);
    expect(metrics.positions[0].gainLossPercent).toBeCloseTo(
      (aaplGain / aaplCost) * 100,
      2
    );
  });

  it('should calculate allocation by type', () => {
    const metrics = calculatePortfolioMetrics(mockPositions, mockPrices);
    
    expect(metrics.allocation.STOCK).toBeGreaterThan(0);
    expect(metrics.allocation.CRYPTO).toBeGreaterThan(0);
  });
});

