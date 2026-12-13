package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.JedisShardInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * @program: sms-demo
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-10-20 15:08
 */
@Slf4j
public class RedisUtil {
    private static RedisTemplate<String,Object> redisTemplate = new RedisTemplate<>() ;
    private static Properties prop = new Properties() ;
    static {
        try {
            InputStream is = RedisUtil.class.getClassLoader().getResourceAsStream("redis.properties") ;
            prop.load(is);
            //获得 redis模板
            redisTemplate = getRedisTemplate() ;
        } catch (IOException e) {
            log.error("操作异常", e);
        }
    }

    /**
     * 获得 redis 连接池 配置信息
     * @return
     */
    private static JedisPoolConfig getConfig(){
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        jedisPoolConfig.setMaxIdle(Integer.parseInt(prop.getProperty("redis.maxIdle")));
        jedisPoolConfig.setMaxTotal(Integer.parseInt(prop.getProperty("redis.maxActive")));
        jedisPoolConfig.setMaxWaitMillis(Integer.parseInt(prop.getProperty("redis.maxWait")));
        jedisPoolConfig.setTestOnBorrow(Boolean.parseBoolean(prop.getProperty("redis.testOnBorrow")));
        return jedisPoolConfig ;
    }

    /**
     * 获得  redis 连接工厂
     * @return
     */
    private static JedisConnectionFactory getJedisConnectionFactory(){
        JedisConnectionFactory jedisConnectionFactory = new JedisConnectionFactory();
        JedisPoolConfig jedisPoolConfig = getConfig() ;
        jedisConnectionFactory.setPoolConfig(jedisPoolConfig);
        JedisShardInfo jedisShardInfo = new JedisShardInfo(prop.getProperty("redis.host"),Integer.parseInt(prop.getProperty("redis.port")));
        // 密码非空时启用认证；redis.properties 为本地敏感配置，不入库（参考 redis.properties.example）
        String redisPass = prop.getProperty("redis.pass");
        if (redisPass != null && !redisPass.isEmpty()) {
            jedisShardInfo.setPassword(redisPass);
        }
        jedisConnectionFactory.setShardInfo(jedisShardInfo);
        return jedisConnectionFactory ;
    }

    /**
     * 获得redis 模板 操作类
     * @return
     */
    private static RedisTemplate getRedisTemplate(){
        JedisConnectionFactory jedisConnectionFactory = getJedisConnectionFactory();
        redisTemplate.setConnectionFactory(jedisConnectionFactory);
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer();
        redisTemplate.setKeySerializer(stringRedisSerializer);
        redisTemplate.setValueSerializer(jsonRedisSerializer);
        redisTemplate.setHashKeySerializer(stringRedisSerializer);
        redisTemplate.setHashValueSerializer(jsonRedisSerializer);
        redisTemplate.setEnableTransactionSupport(true);
        /**必须执行这个函数,初始化RedisTemplate*/
        redisTemplate.afterPropertiesSet();
        return redisTemplate ;
    }

    /**
     * 根据 key 获得值
     * @param key
     * @return
     */
    public  static <T> T get(String key){
        try {
            return (T)redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            //忽略异常  key 不存在  直接返回null
            // log.error("操作异常", e);
            return null;
        }
    }

    /**
     * 设置 key ，value   会员的购物车 没有过期时间
     * @param key
     * @param value
     */
    public  static void set(String key,Object value){
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置key  value  游客购物车 默认 30 过期   自动从redis删除
     *                短信验证码  设置为5分钟 过期  自动从redis中删除
     * @param key
     * @param value
     * @param time
     */
    public  static void set(String key,Object value,int time){
        redisTemplate.opsForValue().set(key, value,time, TimeUnit.MINUTES);
    }
    /**
     * 根据 key 删除
     * @param key
     */
    public  static void delete(String key){
        redisTemplate.delete(key);
    }
}
