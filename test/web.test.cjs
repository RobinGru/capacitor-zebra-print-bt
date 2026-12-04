const assert = require('node:assert/strict');
const test = require('node:test');
const { CapacitorZebraPrinterBT } = require('..');

test('das veröffentlichte Paket registriert das Plugin im Browser', async () => {
  assert.deepEqual(await CapacitorZebraPrinterBT.echo({ value: 'Test' }), { value: 'Test' });
  assert.deepEqual(await CapacitorZebraPrinterBT.isConnected(), { connected: false });
  assert.deepEqual(await CapacitorZebraPrinterBT.printerStatus(), { connected: false });
  await CapacitorZebraPrinterBT.disconnect();
});

test('der Browser täuscht weder Drucker noch erfolgreiches Drucken vor', async () => {
  const unavailable = { code: 'UNAVAILABLE' };
  await assert.rejects(CapacitorZebraPrinterBT.discover(), unavailable);
  await assert.rejects(CapacitorZebraPrinterBT.connect({ MACAddress: '01:23:45:67:89:AB' }), unavailable);
  await assert.rejects(CapacitorZebraPrinterBT.print({ cpcl: 'PRINT' }), unavailable);
});
