-- Rotates a refresh session (AUTH-02). Atomic: Redis runs a script without interleaving any other
-- command, so of two calls with the same current token exactly one rotates; the other then sees the
-- token as the previous one and gets RACE. Every value in ARGV comes from a verified token, the
-- verified user, or the prepared successor.
-- KEYS[1] session record, KEYS[2] the user's session index
-- ARGV: user id, presented version, presented hash, absolute end (epoch s), successor hash,
--       now (epoch ms), idle TTL (ms), grace (ms), session id
-- Returns { 'ROTATED', new version } or { reason }: UNKNOWN, MISMATCH, EXPIRED, RACE, REUSE
local s = redis.call('HMGET', KEYS[1], 'userId', 'version', 'currentHash', 'previousHash',
  'rotatedAt', 'absoluteExpiresAt')
if not s[1] then
  return { 'UNKNOWN' } -- never recreated from a token
end
if s[1] ~= ARGV[1] or s[6] ~= ARGV[4] then
  return { 'MISMATCH' } -- another owner or another session end
end
local now = tonumber(ARGV[6])
local endMs = tonumber(s[6]) * 1000
if now >= endMs then
  return { 'EXPIRED' }
end

local current = tonumber(s[2])
local presented = tonumber(ARGV[2])
if presented == current then
  if ARGV[3] ~= s[3] then
    return { 'MISMATCH' }
  end
  -- %d, not tostring: tostring writes large numbers in exponent form.
  local nextVersion = string.format('%d', current + 1)
  redis.call('HSET', KEYS[1], 'version', nextVersion, 'currentHash', ARGV[5], 'previousHash', s[3],
    'rotatedAt', ARGV[6])
  redis.call('PEXPIRE', KEYS[1], math.min(tonumber(ARGV[7]), endMs - now))
  return { 'ROTATED', nextVersion }
end
if presented > current then
  return { 'MISMATCH' }
end
if presented == current - 1 then
  if ARGV[3] ~= s[4] then
    return { 'MISMATCH' }
  end
  if now < tonumber(s[5]) + tonumber(ARGV[8]) then
    return { 'RACE' } -- no change at all, not even the TTL
  end
end

-- The previous token after the grace window, or any older version: a genuine copy came back.
redis.call('DEL', KEYS[1])
redis.call('ZREM', KEYS[2], ARGV[9])
if redis.call('ZCARD', KEYS[2]) == 0 then
  redis.call('DEL', KEYS[2])
end
return { 'REUSE' }
