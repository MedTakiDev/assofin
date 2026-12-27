import { newRequestId } from './request-id';

/** The back end keeps an incoming id only if it matches this (RequestCorrelationFilter). */
const ACCEPTED_BY_THE_API = /^[A-Za-z0-9-]{8,64}$/;
const UUID_V4 = /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/;

describe('newRequestId (LOG-01)', () => {
  it('a random UUID the API accepts, new each time', () => {
    const ids = new Set(Array.from({ length: 50 }, () => newRequestId()));
    expect(ids.size).toBe(50);
    for (const id of ids) {
      expect(id).toMatch(ACCEPTED_BY_THE_API);
      expect(id).toMatch(UUID_V4);
    }
  });

  it('the same format without crypto.randomUUID (plain HTTP outside localhost)', () => {
    // Only getRandomValues, as in an insecure context.
    const insecure: Pick<Crypto, 'getRandomValues'> = {
      getRandomValues: crypto.getRandomValues.bind(crypto),
    };
    const id = newRequestId(insecure);
    expect(id).toMatch(UUID_V4);
    expect(id).toMatch(ACCEPTED_BY_THE_API);
  });
});
