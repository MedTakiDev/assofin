/** The correlation header, the back end's RequestCorrelationFilter.HEADER (LOG-01). */
export const REQUEST_ID_HEADER = 'X-Request-Id';

/**
 * A new request id: a random UUID, which the back end accepts ([A-Za-z0-9-]{8,64}).
 * `crypto.randomUUID` exists only in secure contexts (HTTPS, localhost); elsewhere the same format
 * is built from `crypto.getRandomValues`, which exists everywhere.
 */
export function newRequestId(
  source: Pick<Crypto, 'getRandomValues'> & Partial<Crypto> = crypto,
): string {
  if (typeof source.randomUUID === 'function') {
    return source.randomUUID();
  }
  const bytes = source.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6]! & 0x0f) | 0x40; // version 4
  bytes[8] = (bytes[8]! & 0x3f) | 0x80; // RFC 4122 variant
  const hex = [...bytes].map((b) => b.toString(16).padStart(2, '0')).join('');
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}
