package com.gizwits.lease.util;

import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import org.springframework.stereotype.Component;

/**
 * Created by zhl on 2017/2/8.
 */
@Component
public class TencentUtil {

    private static final String UserInfoUrl = "https://graph.qq.com/user/get_user_info?access_token=YOUR_ACCESS_TOKEN&oauth_consumer_key=YOUR_APP_ID&openid=YOUR_OPENID&format=json";

    public static String getUserInfoByToken(String openid, String accessToken) {
        String tencentAppId = SysConfigUtils.get(CommonSystemConfig.class).getTencentAppId();
        String url = UserInfoUrl.replace("YOUR_APP_ID", tencentAppId).replace("YOUR_OPENID", openid).replace("YOUR_ACCESS_TOKEN", accessToken);
        System.out.println("====getUserInfo URL===:"+url);
        return HttpUtil.executeGet(url);
    }

}