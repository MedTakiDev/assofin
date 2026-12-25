-- Starts a session family with its first refresh token (AUTH-01). Atomic: Redis runs a script alone.
-- KEYS[1] token key, KEYS[2] family key, KEYS[3] user's family set
-- ARGV: family id, user id, email, absolute expiry (epoch ms), token TTL (ms), family TTL (ms)
redis.call('HSET', KEYS[2], 'user', ARGV[2], 'email', ARGV[3], 'abs', ARGV[4])
redis.call('PEXPIRE', KEYS[2], ARGV[6])
redis.call('HSET', KEYS[1], 'family', ARGV[1], 'user', ARGV[2], 'email', ARGV[3], 'abs', ARGV[4], 'state', 'active')
redis.call('PEXPIRE', KEYS[1], ARGV[5])
redis.call('SADD', KEYS[3], ARGV[1])
-- The set lives as long as the user's longest session.
if redis.call('PTTL', KEYS[3]) < tonumber(ARGV[6]) then
  redis.call('PEXPIRE', KEYS[3], ARGV[6])
end
return 1
