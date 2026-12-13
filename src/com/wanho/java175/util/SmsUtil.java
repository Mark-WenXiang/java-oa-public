package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.*;
import com.aliyun.teaopenapi.models.*;

/**
 * @program: sms-demo
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-10-20 13:52
 */
@Slf4j
public class SmsUtil {
    private static String endpoint = "dysmsapi.aliyuncs.com";
    private static String accessKeyId = AliyunConfig.get("aliyun.sms.accessKeyId");
    private static String accessKeySecret = AliyunConfig.get("aliyun.sms.accessKeySecret");
    private static String signName = "阿里云短信测试";
    private static String templateCode = "SMS_154950909";

    /**
     * 发送短信验证码：
     * 由于：阿里云需要 绑定已备案 可被访问的网址  并且必须审核通过后  才能使用
     *    故：此处使用测试 签名 模板 【但必须在阿里云后台填写手机号码 最多5个 并且需要手机号短信验证码进行确认】
     * @param phone
     * @param code
     */
    public static boolean isDebugEnabled() {
        return "true".equalsIgnoreCase(AliyunConfig.get("sms.debug"));
    }

    public static boolean sendValidateCode(String phone, String code){
        try {
            Config config = new Config()
                    //这里修改为我们上面生成自己的AccessKey ID
                    .setAccessKeyId(accessKeyId)

                    //这里修改为我们上面生成自己的AccessKey Secret
                    .setAccessKeySecret(accessKeySecret);
            // 访问的域名
            config.endpoint = endpoint;
            Client client = new Client(config);
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setSignName(signName)//短信签名
                    .setTemplateCode(templateCode)//短信模板
                    .setPhoneNumbers(phone)//这里填写接受短信的手机号码
                    .setTemplateParam("{\"code\":\""+code+"\"}");//验证码
            // 复制代码运行请自行打印 API 的返回值
            client.sendSms(sendSmsRequest);
            return true;
        } catch (Exception e) {
            log.error("短信发送失败", e);
            return false;
        }
    }
}
