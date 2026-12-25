-- Logout (AUTH-01): ends the family of a token, whichever token of the family it is.
-- KEYS[1] token key; ARGV[1] key prefix
local family = redis.call('HGET', KEYS[1], 'family')
if not family then
  return 0
end
local user = redis.call('HGET', KEYS[1], 'user')
redis.call('DEL', ARGV[1] .. 'family:' .. family)
redis.call('SREM', ARGV[1] .. 'user:' .. user, family)
return 1
