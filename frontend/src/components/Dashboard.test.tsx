import React from 'react';
import { render, screen } from '@testing-library/react';
import Dashboard from './Dashboard';

test('renders dashboard header', () => {
  render(<Dashboard />);
  const header = screen.getByText(/Preview Investment Tracker/i);
  expect(header).toBeInTheDocument();
});

test('renders summary cards', () => {
  render(<Dashboard />);
  const netWorthCard = screen.getByText(/Net Worth \(USD\)/i);
  expect(netWorthCard).toBeInTheDocument();
});

test('renders portfolio allocation section', () => {
  render(<Dashboard />);
  const portfolioSection = screen.getByText(/Portfolio Allocation/i);
  expect(portfolioSection).toBeInTheDocument();
});

