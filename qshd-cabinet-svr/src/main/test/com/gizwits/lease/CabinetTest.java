package com.gizwits.lease;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-07-03 14:07:23
 */
public class CabinetTest {

    /**
     * channelRead|柜子/223.104.254.76:59974上报的消息CabinetAndrProtocol{type=13, data={"borrowBarCode":"0HGW481821B815488","borrowOrderNo":"1015937554316799028","cmdDescription":"二维码订单结果上报(IP:10.51.148.134:52438):还：归还成功:借：租借成功","returnBarCode":"ESRD481944C615016","returnOrderNo":"1015937554181646914","borrowDoorNo":12,"order_ts":1593755431700,"borrowType":1104,"is_online":true,"opt_type":2,"returnDoorNo":6,"returnType":2105,"validTime":true}, ts=1593755457353, mac='221da9d4e317316b', from=0, ack=false}
     * @throws Exception
     */

    @Test
    public void test1() throws Exception {

        String s = "2020-07-03 13:50:18";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long time = simpleDateFormat.parse(s).getTime();
        System.err.println(time);
        System.err.println(1593755457353L - time);
        System.err.println((double) 1593755431700L / 1000 / 60 - (double) time / 1000 / 60);
        System.err.println((1593755431700L - time) / 1000.0 / 60);
    }

    @Test
    public void test2() {

        Date now = new Date();
        System.err.println(now.getTime());
        System.err.println(System.currentTimeMillis());
    }
}
