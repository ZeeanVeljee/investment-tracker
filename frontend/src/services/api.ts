import { Position, Price } from '../types/position';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

export const api = {
  async getPositions(): Promise<Position[]> {
    const response = await fetch(`${API_BASE_URL}/api/positions`);
    if (!response.ok) {
      throw new Error('Failed to fetch positions');
    }
    return response.json();
  },

  async getPosition(id: string): Promise<Position> {
    const response = await fetch(`${API_BASE_URL}/api/positions/${id}`);
    if (!response.ok) {
      throw new Error('Failed to fetch position');
    }
    return response.json();
  },

  async getPositionsByType(type: string): Promise<Position[]> {
    const response = await fetch(`${API_BASE_URL}/api/positions/type/${type}`);
    if (!response.ok) {
      throw new Error('Failed to fetch positions by type');
    }
    return response.json();
  },

  async createPosition(position: Omit<Position, 'id'>): Promise<Position> {
    const response = await fetch(`${API_BASE_URL}/api/positions`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(position),
    });
    if (!response.ok) {
      let errorMessage = 'Failed to create position';
      try {
        const errorData = await response.json();
        if (errorData.error) {
          errorMessage = errorData.error;
        }
      } catch (e) {
        // If response is not JSON, use default message
      }
      throw new Error(errorMessage);
    }
    return response.json();
  },

  async updatePosition(id: string, position: Omit<Position, 'id'>): Promise<Position> {
    const response = await fetch(`${API_BASE_URL}/api/positions/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(position),
    });
    if (!response.ok) {
      throw new Error('Failed to update position');
    }
    return response.json();
  },

  async deletePosition(id: string): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/api/positions/${id}`, {
      method: 'DELETE',
    });
    if (!response.ok) {
      throw new Error('Failed to delete position');
    }
  },

  async getPrice(symbol: string): Promise<Price> {
    const response = await fetch(`${API_BASE_URL}/api/prices/${symbol}`);
    if (!response.ok) {
      throw new Error('Failed to fetch price');
    }
    return response.json();
  },
};

