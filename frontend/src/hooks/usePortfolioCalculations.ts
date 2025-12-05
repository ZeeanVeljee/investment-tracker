import { Position, PositionType } from '../types/position';

export interface PositionWithMetrics extends Position {
  currentPrice: number;
  totalValue: number;
  gainLoss: number;
  gainLossPercent: number;
}

export interface PortfolioMetrics {
  positions: PositionWithMetrics[];
  totalValue: number;
  totalGainLoss: number;
  totalGainLossPercent: number;
  allocation: Record<PositionType, number>;
}

export function usePortfolioCalculations(
  positions: Position[],
  prices: Record<string, number>
): PortfolioMetrics {
  return calculatePortfolioMetrics(positions, prices);
}

export const calculatePortfolioMetrics = (
  positions: Position[],
  prices: Record<string, number>
): PortfolioMetrics => {
  const positionsWithMetrics: PositionWithMetrics[] = positions.map((position) => {
    const currentPrice = prices[position.symbol] || position.purchasePrice;
    const totalValue = position.quantity * currentPrice;
    const costBasis = position.quantity * position.purchasePrice;
    const gainLoss = totalValue - costBasis;
    const gainLossPercent = costBasis > 0 ? (gainLoss / costBasis) * 100 : 0;

    return {
      ...position,
      currentPrice,
      totalValue,
      gainLoss,
      gainLossPercent,
    };
  });

  const totalValue = positionsWithMetrics.reduce((sum, p) => sum + p.totalValue, 0);
  const totalCostBasis = positions.reduce(
    (sum, p) => sum + p.quantity * p.purchasePrice,
    0
  );
  const totalGainLoss = totalValue - totalCostBasis;
  const totalGainLossPercent =
    totalCostBasis > 0 ? (totalGainLoss / totalCostBasis) * 100 : 0;

  const allocation: Record<PositionType, number> = {
    [PositionType.STOCK]: 0,
    [PositionType.CRYPTO]: 0,
    [PositionType.COMMODITY]: 0,
    [PositionType.CASH]: 0,
  };

  positionsWithMetrics.forEach((position) => {
    if (totalValue > 0) {
      allocation[position.type] += (position.totalValue / totalValue) * 100;
    }
  });

  return {
    positions: positionsWithMetrics,
    totalValue,
    totalGainLoss,
    totalGainLossPercent,
    allocation,
  };
};

