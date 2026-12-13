package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;


@Slf4j
public class RequestUtil {
    public static <T> T parseRequest(HttpServletRequest request, Class<T> cls){
        try {
            //获得用户所有的请求
            Map<String, String[]> parameterMap = request.getParameterMap();
            Object instance = cls.newInstance();
            BeanUtils.populate(instance,parameterMap);
            return (T) instance;
        } catch (Exception e) {
            log.error("操作异常", e);
            return null ;
        }
    }
}
