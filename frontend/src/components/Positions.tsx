import React, { useState, useEffect } from 'react';
import { Position, PositionType } from '../types/position';
import { usePositions } from '../hooks/usePositions';
import { usePriceCache } from '../hooks/usePriceCache';
import * as apiService from '../services/api';
import './Positions.css';

const Positions: React.FC = () => {
  const { positions, loading, refresh } = usePositions();
  const { prices, getPrices, getCachedPrice } = usePriceCache();
  const [activeFilter, setActiveFilter] = useState<string>('All');
  const [filteredPositions, setFilteredPositions] = useState<Position[]>([]);
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingPosition, setEditingPosition] = useState<Position | null>(null);
  const [deletingPosition, setDeletingPosition] = useState<Position | null>(null);
  const [formData, setFormData] = useState({
    symbol: '',
    name: '',
    type: PositionType.STOCK,
    quantity: '',
    purchasePrice: '',
    purchaseCurrency: 'USD',
  });
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (positions.length > 0) {
      const uniqueSymbols = Array.from(new Set(positions.map((p) => p.symbol)));
      getPrices(uniqueSymbols);
    }
  }, [positions, getPrices]);

  useEffect(() => {
    if (activeFilter === 'All') {
      setFilteredPositions(positions);
    } else {
      setFilteredPositions(positions.filter((p) => p.type === activeFilter));
    }
  }, [positions, activeFilter]);

  const getTypeColor = (type: PositionType): string => {
    switch (type) {
      case PositionType.STOCK:
        return '#3b82f6';
      case PositionType.CRYPTO:
        return '#a855f7';
      case PositionType.COMMODITY:
        return '#f97316';
      case PositionType.CASH:
        return '#10b981';
      default:
        return '#6b7280';
    }
  };

  const calculateGainLoss = (position: Position): { amount: number; percent: number } => {
    const cachedPrice = getCachedPrice(position.symbol);
    const currentPrice = cachedPrice ?? position.purchasePrice;
    const totalValue = position.quantity * currentPrice;
    const costBasis = position.quantity * position.purchasePrice;
    const gainLoss = totalValue - costBasis;
    const percent = costBasis > 0 ? (gainLoss / costBasis) * 100 : 0;
    return { amount: gainLoss, percent };
  };

  const positionsByType = positions.reduce((acc, p) => {
    acc[p.type] = (acc[p.type] || 0) + 1;
    return acc;
  }, {} as Record<PositionType, number>);

  const filters = [
    { id: 'All', label: 'All', count: positions.length },
    { id: PositionType.STOCK, label: `Stock (${positionsByType[PositionType.STOCK] || 0})` },
    { id: PositionType.CRYPTO, label: `Crypto (${positionsByType[PositionType.CRYPTO] || 0})` },
    { id: PositionType.COMMODITY, label: `Commodity (${positionsByType[PositionType.COMMODITY] || 0})` },
    { id: PositionType.CASH, label: `Cash (${positionsByType[PositionType.CASH] || 0})` },
  ];

  if (loading) {
    return <div className="positions">Loading...</div>;
  }

  return (
    <div className="positions">
      <div className="positions-header">
        <div className="header-left">
          <span className="header-icon">📁</span>
          <h1>Your Positions</h1>
        </div>
        <button className="add-position-button" onClick={() => setShowAddModal(true)}>
          Add Position
        </button>
      </div>

      <div className="filter-tabs">
        {filters.map((filter) => (
          <button
            key={filter.id}
            className={`filter-tab ${activeFilter === filter.id ? 'active' : ''}`}
            onClick={() => setActiveFilter(filter.id)}
          >
            {filter.label}
          </button>
        ))}
      </div>

      <div className="positions-table-container">
        <table className="positions-table">
          <thead>
            <tr>
              <th>ASSET</th>
              <th>TYPE</th>
              <th>QUANTITY</th>
              <th>PURCHASE PRICE</th>
              <th>CURRENT PRICE</th>
              <th>TOTAL VALUE</th>
              <th>GAIN/LOSS</th>
              <th>ACTIONS</th>
            </tr>
          </thead>
          <tbody>
            {filteredPositions.length === 0 ? (
              <tr>
                <td colSpan={8} className="empty-state">
                  No positions found
                </td>
              </tr>
            ) : (
              filteredPositions.map((position) => {
                const cachedPrice = getCachedPrice(position.symbol);
                const currentPrice = cachedPrice ?? position.purchasePrice;
                const totalValue = position.quantity * currentPrice;
                const { amount, percent } = calculateGainLoss(position);
                const isGain = amount >= 0;

                return (
                  <tr key={position.id}>
                    <td>
                      <div className="asset-cell">
                        <strong>{position.symbol}</strong>
                        <span className="asset-name">{position.name}</span>
                      </div>
                    </td>
                    <td>
                      <span
                        className="type-badge"
                        style={{ backgroundColor: `${getTypeColor(position.type)}20`, color: getTypeColor(position.type) }}
                      >
                        {position.type.toLowerCase()}
                      </span>
                    </td>
                    <td>{position.quantity.toLocaleString()}</td>
                    <td>${position.purchasePrice.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</td>
                    <td>${currentPrice.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</td>
                    <td>${totalValue.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</td>
                    <td>
                      <div className={`gain-loss ${isGain ? 'positive' : 'negative'}`}>
                        <span>{isGain ? '↑' : '↓'}</span>
                        {isGain ? '+' : ''}
                        {percent.toFixed(2)}% ({isGain ? '+' : ''}
                        ${amount.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })})
                      </div>
                    </td>
                    <td>
                      <div className="actions">
                        <button
                          className="action-button edit"
                          title="Edit"
                          onClick={() => {
                            setEditingPosition(position);
                            setFormData({
                              symbol: position.symbol,
                              name: position.name,
                              type: position.type,
                              quantity: position.quantity.toString(),
                              purchasePrice: position.purchasePrice.toString(),
                              purchaseCurrency: position.purchaseCurrency,
                            });
                            setShowAddModal(true);
                          }}
                        >
                          ✏️
                        </button>
                        <button
                          className="action-button delete"
                          title="Delete"
                          onClick={() => setDeletingPosition(position)}
                        >
                          🗑️
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>

      {showAddModal && (
        <div className="modal-overlay" onClick={() => setShowAddModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{editingPosition ? 'Edit Position' : 'Add New Position'}</h2>
              <button
                className="modal-close"
                onClick={() => {
                  setShowAddModal(false);
                  setEditingPosition(null);
                  setFormData({
                    symbol: '',
                    name: '',
                    type: PositionType.STOCK,
                    quantity: '',
                    purchasePrice: '',
                    purchaseCurrency: 'USD',
                  });
                }}
              >
                ×
              </button>
            </div>
            <form
              className="add-position-form"
              onSubmit={async (e) => {
                e.preventDefault();
                setSubmitting(true);
                try {
                  const positionData = {
                    symbol: formData.symbol.toUpperCase(),
                    name: formData.name,
                    type: formData.type,
                    quantity: parseFloat(formData.quantity),
                    purchasePrice: parseFloat(formData.purchasePrice),
                    purchaseCurrency: formData.purchaseCurrency,
                  };

                  if (editingPosition) {
                    await apiService.api.updatePosition(editingPosition.id, positionData);
                  } else {
                    await apiService.api.createPosition(positionData);
                  }
                  await refresh();
                  // Refresh price for the newly added/updated position
                  await getPrices([formData.symbol.toUpperCase()]);
                  setShowAddModal(false);
                  setEditingPosition(null);
                  setFormData({
                    symbol: '',
                    name: '',
                    type: PositionType.STOCK,
                    quantity: '',
                    purchasePrice: '',
                    purchaseCurrency: 'USD',
                  });
                } catch (error) {
                  console.error(`Failed to ${editingPosition ? 'update' : 'create'} position:`, error);
                  const errorMessage = error instanceof Error ? error.message : `Failed to ${editingPosition ? 'update' : 'create'} position. Please try again.`;
                  alert(errorMessage);
                } finally {
                  setSubmitting(false);
                }
              }}
            >
              <div className="form-group">
                <label htmlFor="symbol">Symbol *</label>
                <input
                  type="text"
                  id="symbol"
                  required
                  disabled={!!editingPosition}
                  value={formData.symbol}
                  onChange={(e) => setFormData({ ...formData, symbol: e.target.value })}
                  placeholder="e.g., AAPL, BTC, GOLD"
                  style={editingPosition ? { opacity: 0.6, cursor: 'not-allowed' } : {}}
                />
                {editingPosition && (
                  <small style={{ color: '#b0b3c4', fontSize: '0.75rem', marginTop: '0.25rem', display: 'block' }}>
                    Symbol cannot be changed. Delete and create a new position to change the symbol.
                  </small>
                )}
              </div>
              <div className="form-group">
                <label htmlFor="name">Name *</label>
                <input
                  type="text"
                  id="name"
                  required
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="e.g., Apple Inc., Bitcoin, Gold"
                />
              </div>
              <div className="form-group">
                <label htmlFor="type">Type *</label>
                <select
                  id="type"
                  required
                  value={formData.type}
                  onChange={(e) => setFormData({ ...formData, type: e.target.value as PositionType })}
                >
                  <option value={PositionType.STOCK}>Stock</option>
                  <option value={PositionType.CRYPTO}>Crypto</option>
                  <option value={PositionType.COMMODITY}>Commodity</option>
                  <option value={PositionType.CASH}>Cash</option>
                </select>
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label htmlFor="quantity">Quantity *</label>
                  <input
                    type="number"
                    id="quantity"
                    required
                    min="0"
                    step="any"
                    value={formData.quantity}
                    onChange={(e) => setFormData({ ...formData, quantity: e.target.value })}
                    placeholder="0.00"
                  />
                </div>
                <div className="form-group">
                  <label htmlFor="purchasePrice">Purchase Price *</label>
                  <input
                    type="number"
                    id="purchasePrice"
                    required
                    min="0"
                    step="any"
                    value={formData.purchasePrice}
                    onChange={(e) => setFormData({ ...formData, purchasePrice: e.target.value })}
                    placeholder="0.00"
                  />
                </div>
              </div>
              <div className="form-group">
                <label htmlFor="purchaseCurrency">Currency *</label>
                <select
                  id="purchaseCurrency"
                  required
                  value={formData.purchaseCurrency}
                  onChange={(e) => setFormData({ ...formData, purchaseCurrency: e.target.value })}
                >
                  <option value="USD">USD</option>
                  <option value="EUR">EUR</option>
                  <option value="GBP">GBP</option>
                  <option value="BTC">BTC</option>
                </select>
              </div>
              <div className="form-actions">
                <button
                  type="button"
                  className="button-secondary"
                  onClick={() => {
                    setShowAddModal(false);
                    setEditingPosition(null);
                    setFormData({
                      symbol: '',
                      name: '',
                      type: PositionType.STOCK,
                      quantity: '',
                      purchasePrice: '',
                      purchaseCurrency: 'USD',
                    });
                  }}
                  disabled={submitting}
                >
                  Cancel
                </button>
                <button type="submit" className="button-primary" disabled={submitting}>
                  {submitting
                    ? editingPosition
                      ? 'Updating...'
                      : 'Adding...'
                    : editingPosition
                    ? 'Update Position'
                    : 'Add Position'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {deletingPosition && (
        <div className="modal-overlay" onClick={() => setDeletingPosition(null)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Delete Position</h2>
              <button className="modal-close" onClick={() => setDeletingPosition(null)}>
                ×
              </button>
            </div>
            <div className="delete-confirmation">
              <p>
                Are you sure you want to delete the position for <strong>{deletingPosition.symbol}</strong> ({deletingPosition.name})?
              </p>
              <p className="delete-warning">This action cannot be undone.</p>
              <div className="form-actions">
                <button
                  type="button"
                  className="button-secondary"
                  onClick={() => setDeletingPosition(null)}
                  disabled={submitting}
                >
                  Cancel
                </button>
                <button
                  type="button"
                  className="button-danger"
                  onClick={async () => {
                    setSubmitting(true);
                    try {
                      await apiService.api.deletePosition(deletingPosition.id);
                      await refresh();
                      setDeletingPosition(null);
                    } catch (error) {
                      console.error('Failed to delete position:', error);
                      const errorMessage = error instanceof Error ? error.message : 'Failed to delete position. Please try again.';
                      alert(errorMessage);
                    } finally {
                      setSubmitting(false);
                    }
                  }}
                  disabled={submitting}
                >
                  {submitting ? 'Deleting...' : 'Delete'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Positions;
