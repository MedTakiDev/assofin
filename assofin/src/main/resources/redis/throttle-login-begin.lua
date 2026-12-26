-- Starts a login attempt (SEC-06).
-- KEYS[1] failures of the email, KEYS[2] failures from the address.
-- ARGV[1] limit per email, ARGV[2] limit per address, ARGV[3] window in milliseconds.
-- Refused (returns the longest wait in milliseconds) when either counter has reached its limit.
-- Otherwise counts the attempt as a failure in advance on both and returns 0: parallel attempts can't
-- exceed a limit, and throttle-login-end.lua takes the count back when the attempt didn't fail.
local window = ARGV[3]
local wait = 0
for i = 1, 2 do
  local count = tonumber(redis.call('GET', KEYS[i]) or '0')
  if count >= tonumber(ARGV[i]) then
    local ttl = redis.call('PTTL', KEYS[i])
    if ttl < 1 then
      redis.call('PEXPIRE', KEYS[i], window)
      ttl = tonumber(window)
    end
    if ttl > wait then
      wait = ttl
    end
  end
end
if wait > 0 then
  return wait
end
for i = 1, 2 do
  if redis.call('INCR', KEYS[i]) == 1 then
    redis.call('PEXPIRE', KEYS[i], window)
  end
end
return 0
