package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.io.Serializable;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-09 16:37
 * @Description: ${Description}
 */
@Data
public class RebootTypeDto implements Serializable {

    private static final long serialVersionUID = 206164630101728123L;

    private Integer reboot_type; // RebootType.java  1:重启程序 2 重启系统 3 断电重启 4 断电
}
