package com.gizwits.lease.cabinet2.log.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-07-19 23:51:22
 */
@TableName("cabinet_host")
public class CabinetHost {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String ip;

    private Integer port;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date ctime;

    public Integer getId() {

        return id;
    }

    public void setId(Integer id) {

        this.id = id;
    }

    public String getIp() {

        return ip;
    }

    public void setIp(String ip) {

        this.ip = ip;
    }

    public Integer getPort() {

        return port;
    }

    public void setPort(Integer port) {

        this.port = port;
    }

    public Integer getStatus() {

        return status;
    }

    public void setStatus(Integer status) {

        this.status = status;
    }

    public Date getCtime() {

        return ctime;
    }

    public void setCtime(Date ctime) {

        this.ctime = ctime;
    }

}
