package no.nav.syfo.api.cache

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import redis.clients.jedis.RedisClient
import redis.clients.jedis.exceptions.JedisConnectionException
import redis.clients.jedis.params.SetParams

class ValkeyStore(private val jedisClient: RedisClient) : IValkeyStore {

    private val log: Logger = LoggerFactory.getLogger("no.nav.syfo.application.cache")

    override fun get(key: String): String? {
        try {
            return jedisClient.get(key)
        } catch (e: JedisConnectionException) {
            log.warn("Got connection error when fetching from redis! Continuing without cached value", e)
            return null
        }
    }

    override fun set(key: String, value: String, expireSeconds: Long) {
        try {
            jedisClient.set(key, value, SetParams.setParams().ex(expireSeconds))
        } catch (e: JedisConnectionException) {
            log.warn("Got connection error when storing in redis! Continue without caching", e)
        }
    }
}
