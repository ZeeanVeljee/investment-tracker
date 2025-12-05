import React from 'react';
import { render, screen } from '@testing-library/react';
import Positions from './Positions';

test('renders positions header', () => {
  render(<Positions />);
  const header = screen.getByText(/Your Positions/i);
  expect(header).toBeInTheDocument();
});

test('renders add position button', () => {
  render(<Positions />);
  const button = screen.getByText(/Add Position/i);
  expect(button).toBeInTheDocument();
});

test('renders filter tabs', () => {
  render(<Positions />);
  const allTab = screen.getByText(/All/i);
  expect(allTab).toBeInTheDocument();
});

