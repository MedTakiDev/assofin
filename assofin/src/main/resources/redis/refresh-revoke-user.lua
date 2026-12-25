-- Ends every session of a user (AUTH-01): password changed, user disabled.
-- KEYS[1] user's family set; ARGV[1] key prefix
local families = redis.call('SMEMBERS', KEYS[1])
for _, family in ipairs(families) do
  redis.call('DEL', ARGV[1] .. 'family:' .. family)
end
redis.call('DEL', KEYS[1])
return #families
