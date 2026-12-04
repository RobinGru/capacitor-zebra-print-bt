import { CapacitorZebraPrinterBT as zebra } from 'capacitor-zebra-print-bt';
import '../css/style.css';

const get = id => document.getElementById(id);
const result = get('result');

function onClick(id, action) {
  get(id).addEventListener('click', async event => {
    const button = event.currentTarget;
    button.disabled = true;
    try {
      const value = await action();
      result.textContent = typeof value === 'string' ? value : JSON.stringify(value, null, 2);
    } catch (error) {
      result.textContent = error instanceof Error ? error.message : String(error?.message ?? error);
    } finally {
      button.disabled = false;
    }
  });
}

onClick('discover', async () => {
  const { printers } = await zebra.discover();
  get('printers').replaceChildren(...printers.map(({ address, name }) => {
    const option = document.createElement('option');
    option.value = address;
    option.label = name;
    return option;
  }));
  return printers.length ? printers : 'Keine gekoppelten Geräte gefunden.';
});
onClick('connect', async () => {
  const { success } = await zebra.connect({ MACAddress: get('printer').value.trim() });
  return success ? 'Verbunden.' : 'Verbindung fehlgeschlagen.';
});
onClick('status', () => zebra.printerStatus());
onClick('disconnect', async () => {
  await zebra.disconnect();
  return 'Getrennt.';
});
onClick('print', async () => {
  await zebra.print({ cpcl: get('cpcl').value });
  return 'Druckdaten übertragen.';
});
