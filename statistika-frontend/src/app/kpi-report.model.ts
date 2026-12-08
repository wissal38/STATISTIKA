export interface KpiReport {
  global: KpiGlobal;
  columns: Record<string, KpiColumnReport>;
}

export interface KpiGlobal {
  totalRows: number;
  rowsAfterCleaning: number;
  duplicatesRemoved: number;
  completenessRate: number;
  qualityScore: number;
  columnsByType: {
    numeric: number;
    text: number;
    date: number;
    [key: string]: number;
  };
}

export interface KpiColumnReport {
  type: string;
  min: number;
  max: number;
  mean: number;
  median: number;
  ecartType: number;
  missingPercent: number;
  outliersPercent: number;
}

export interface KpiDonutSlice {
  name: string;
  value: number;
  color?: string;
}
