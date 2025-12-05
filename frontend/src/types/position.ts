export enum PositionType {
  STOCK = 'STOCK',
  CRYPTO = 'CRYPTO',
  COMMODITY = 'COMMODITY',
  CASH = 'CASH'
}

export interface Position {
  id: string;
  symbol: string;
  name: string;
  type: PositionType;
  quantity: number;
  purchasePrice: number;
  purchaseCurrency: string;
}

export interface Price {
  symbol: string;
  price: number;
  status: number;
}
