import { WebPlugin } from '@capacitor/core';
import type {
  CapacitorZebraPrinterBTPlugin,
  ZebraDiscoveryResult,
  ZebraPrinterStatus,
} from './definitions';

export class CapacitorZebraPrinterBTWeb extends WebPlugin implements CapacitorZebraPrinterBTPlugin {
  async echo({ value }: { value: string }): Promise<{ value: string }> {
    return { value };
  }

  async discover(): Promise<ZebraDiscoveryResult> {
    throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
  }

  async printerStatus(): Promise<ZebraPrinterStatus> {
    return { connected: false };
  }

  async print(): Promise<void> {
    throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
  }

  async isConnected(): Promise<{ connected: boolean }> {
    return { connected: false };
  }

  async connect(): Promise<{ success: boolean }> {
    throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
  }

  async disconnect(): Promise<void> {
    // Im Browser gibt es keine native Verbindung.
  }
}
