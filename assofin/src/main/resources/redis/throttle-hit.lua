-- Counts one request in a fixed window (SEC-06).
-- KEYS[1] the counter. ARGV[1] the limit, ARGV[2] the window in milliseconds.
-- Returns 0 when the request is allowed, otherwise the milliseconds until the window ends.
local count = redis.call('INCR', KEYS[1])
if count == 1 then
  redis.call('PEXPIRE', KEYS[1], ARGV[2])
end
if count <= tonumber(ARGV[1]) then
  return 0
end
local ttl = redis.call('PTTL', KEYS[1])
if ttl < 1 then
  -- A counter without an expiry would block forever: give it the window again.
  redis.call('PEXPIRE', KEYS[1], ARGV[2])
  ttl = tonumber(ARGV[2])
end
return ttl
