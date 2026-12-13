package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 阿里云敏感配置（AccessKey 等）统一读取。
 * 从 classpath 的 aliyun.properties 加载；该文件为本地敏感配置，不入库
 * （参考 src/aliyun.properties.example 模板），避免将密钥硬编码进源码与 git 历史。
 */
@Slf4j
public class AliyunConfig {
    private static final Properties prop = new Properties();

    static {
        try (InputStream is = AliyunConfig.class.getClassLoader().getResourceAsStream("aliyun.properties")) {
            if (is != null) {
                prop.load(is);
            } else {
                log.warn("未找到 aliyun.properties，阿里云短信/OSS 功能不可用（请参考 aliyun.properties.example 配置）");
            }
        } catch (IOException e) {
            log.error("加载 aliyun.properties 失败", e);
        }
    }

    public static String get(String key) {
        return prop.getProperty(key);
    }
}
