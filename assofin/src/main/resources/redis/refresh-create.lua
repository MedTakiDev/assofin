-- Starts a refresh session at version 1 and lists it for its user (AUTH-02). Atomic.
-- KEYS[1] session record, KEYS[2] the user's session index (sorted set, score = absolute end)
-- ARGV: user id, token hash, absolute end (epoch s), now (epoch ms), idle TTL (ms), session id
-- Returns 1, or 0 when the session already exists (never overwritten), or -1 when already over.
if redis.call('EXISTS', KEYS[1]) == 1 then
  return 0
end
local now = tonumber(ARGV[4])
local endMs = tonumber(ARGV[3]) * 1000
if endMs <= now then
  return -1
end
redis.call('HSET', KEYS[1], 'userId', ARGV[1], 'version', '1', 'currentHash', ARGV[2],
  'rotatedAt', ARGV[4], 'absoluteExpiresAt', ARGV[3])
-- Idle limit, never beyond the absolute end.
redis.call('PEXPIRE', KEYS[1], math.min(tonumber(ARGV[5]), endMs - now))

-- The index: drop sessions past their absolute end, add this one, and keep the key as long as
-- the latest session (a login never shortens it below a live session's end).
redis.call('ZREMRANGEBYSCORE', KEYS[2], '-inf', math.floor(now / 1000))
redis.call('ZADD', KEYS[2], ARGV[3], ARGV[6])
local latest = redis.call('ZRANGE', KEYS[2], -1, -1, 'WITHSCORES')
redis.call('PEXPIRE', KEYS[2], tonumber(latest[2]) * 1000 - now)
return 1
