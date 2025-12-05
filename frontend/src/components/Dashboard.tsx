import React, { useEffect, useState } from 'react';
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts';
import { usePositions } from '../hooks/usePositions';
import { usePriceCache } from '../hooks/usePriceCache';
import { calculatePortfolioMetrics, PortfolioMetrics } from '../hooks/usePortfolioCalculations';
import { PositionType } from '../types/position';
import './Dashboard.css';

const Dashboard: React.FC = () => {
  const { positions, loading } = usePositions();
  const { prices, getPrices } = usePriceCache();
  const [metrics, setMetrics] = useState<PortfolioMetrics | null>(null);

  useEffect(() => {
    if (positions.length > 0) {
      const uniqueSymbols = Array.from(new Set(positions.map((p) => p.symbol)));
      getPrices(uniqueSymbols);
    }
  }, [positions, getPrices]);

  useEffect(() => {
    if (positions.length > 0 && Object.keys(prices).length > 0) {
      const calculated = calculatePortfolioMetrics(positions, prices);
      setMetrics(calculated);
    }
  }, [positions, prices]);

  if (loading) {
    return <div className="dashboard">Loading...</div>;
  }

  const pieData = metrics
    ? [
        { name: 'Crypto', value: metrics.allocation[PositionType.CRYPTO], color: '#f97316' },
        { name: 'Commodity', value: metrics.allocation[PositionType.COMMODITY], color: '#eab308' },
        { name: 'Stock', value: metrics.allocation[PositionType.STOCK], color: '#3b82f6' },
        { name: 'Cash', value: metrics.allocation[PositionType.CASH], color: '#10b981' },
      ].filter((item) => item.value > 0)
    : [];

  const totalPositions = positions.length;
  const positionsByType = positions.reduce((acc, p) => {
    acc[p.type] = (acc[p.type] || 0) + 1;
    return acc;
  }, {} as Record<PositionType, number>);

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Preview Investment Tracker</h1>
        <p className="subtitle">Track your portfolio across all asset classes</p>
      </div>

      <div className="summary-cards">
        <SummaryCard
          title="Net Worth (BTC)"
          value={metrics ? `${(metrics.totalValue / (prices['BTC'] || 42500)).toFixed(6)} BTC` : '0 BTC'}
          subtitle={`BTC @ $${(prices['BTC'] || 42500).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
          icon="₿"
          iconColor="#f97316"
        />
        <SummaryCard
          title="Net Worth (Gold)"
          value={metrics ? `${(metrics.totalValue / 2054.80).toFixed(3)} oz` : '0 oz'}
          subtitle="Gold @ $2,054.80/oz"
          icon="🪙"
          iconColor="#eab308"
        />
        <SummaryCard
          title="Net Worth (USD)"
          value={metrics ? `$${metrics.totalValue.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}` : '$0.00'}
          subtitle={metrics ? `+${metrics.totalGainLossPercent.toFixed(2)}% ($${metrics.totalGainLoss.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })})` : '0% ($0.00)'}
          icon="$"
          iconColor="#10b981"
          trend="up"
        />
        <SummaryCard
          title="Total Positions"
          value={totalPositions.toString()}
          subtitle={`${positionsByType[PositionType.STOCK] || 0} stocks · ${positionsByType[PositionType.CRYPTO] || 0} crypto · ${positionsByType[PositionType.COMMODITY] || 0} commodities · ${positionsByType[PositionType.CASH] || 0} cash`}
          icon="📊"
          iconColor="#3b82f6"
        />
      </div>

      <div className="portfolio-section">
        <div className="section-header">
          <h2>Portfolio Allocation</h2>
          <button className="customize-button">
            <span>🎨</span> Customize Colors
          </button>
        </div>
        <div className="chart-container">
          {pieData.length > 0 ? (
            <>
              <ResponsiveContainer width="100%" height={400}>
                <PieChart>
                  <Pie
                    data={pieData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name}: ${((percent ?? 0) * 100).toFixed(1)}%`}
                    outerRadius={120}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {pieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
              <div className="chart-legend">
                {pieData.map((item, index) => (
                  <div key={index} className="legend-item">
                    <div className="legend-color" style={{ backgroundColor: item.color }}></div>
                    <span>{item.name}</span>
                  </div>
                ))}
              </div>
            </>
          ) : (
            <p>No positions to display</p>
          )}
        </div>
      </div>
    </div>
  );
};

interface SummaryCardProps {
  title: string;
  value: string;
  subtitle: string;
  icon: string;
  iconColor: string;
  trend?: 'up' | 'down';
}

const SummaryCard: React.FC<SummaryCardProps> = ({
  title,
  value,
  subtitle,
  icon,
  iconColor,
  trend,
}) => {
  return (
    <div className="summary-card">
      <div className="card-header">
        <h3>{title}</h3>
        <span className="card-menu">⋯</span>
      </div>
      <div className="card-content">
        <div className="card-icon" style={{ backgroundColor: `${iconColor}20`, color: iconColor }}>
          {icon}
        </div>
        <div className="card-value">{value}</div>
        <div className={`card-subtitle ${trend === 'up' ? 'trend-up' : ''}`}>
          {subtitle}
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
