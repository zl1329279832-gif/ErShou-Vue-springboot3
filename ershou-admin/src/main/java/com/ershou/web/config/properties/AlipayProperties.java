package com.ershou.web.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝沙箱配置（私钥勿提交仓库，请用环境变量或本地 application-local.yml）
 */
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayProperties
{
    private boolean enabled;
    private String serverUrl;
    private String appId;
    private String privateKey;
    private String publicKey;
    private String signType = "RSA2";
    private String encryptKey;
    private String encryptType = "AES";
    private String charset = "UTF-8";
    private String format = "json";
    private String notifyUrl;
    private String returnUrl;

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getServerUrl()
    {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl)
    {
        this.serverUrl = serverUrl;
    }

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getPrivateKey()
    {
        return privateKey;
    }

    public void setPrivateKey(String privateKey)
    {
        this.privateKey = privateKey;
    }

    public String getPublicKey()
    {
        return publicKey;
    }

    public void setPublicKey(String publicKey)
    {
        this.publicKey = publicKey;
    }

    public String getSignType()
    {
        return signType;
    }

    public void setSignType(String signType)
    {
        this.signType = signType;
    }

    public String getEncryptKey()
    {
        return encryptKey;
    }

    public void setEncryptKey(String encryptKey)
    {
        this.encryptKey = encryptKey;
    }

    public String getEncryptType()
    {
        return encryptType;
    }

    public void setEncryptType(String encryptType)
    {
        this.encryptType = encryptType;
    }

    public String getCharset()
    {
        return charset;
    }

    public void setCharset(String charset)
    {
        this.charset = charset;
    }

    public String getFormat()
    {
        return format;
    }

    public void setFormat(String format)
    {
        this.format = format;
    }

    public String getNotifyUrl()
    {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl)
    {
        this.notifyUrl = notifyUrl;
    }

    public String getReturnUrl()
    {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl)
    {
        this.returnUrl = returnUrl;
    }
}