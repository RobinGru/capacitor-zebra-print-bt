import { WebPlugin } from '@capacitor/core';
import type { CapacitorZebraPrinterBTPlugin, ZebraDiscoveryResult, ZebraPrinterStatus } from './definitions';
export declare class CapacitorZebraPrinterBTWeb extends WebPlugin implements CapacitorZebraPrinterBTPlugin {
    echo({ value }: {
        value: string;
    }): Promise<{
        value: string;
    }>;
    discover(): Promise<ZebraDiscoveryResult>;
    printerStatus(): Promise<ZebraPrinterStatus>;
    print(): Promise<void>;
    isConnected(): Promise<{
        connected: boolean;
    }>;
    connect(): Promise<{
        success: boolean;
    }>;
    disconnect(): Promise<void>;
}
