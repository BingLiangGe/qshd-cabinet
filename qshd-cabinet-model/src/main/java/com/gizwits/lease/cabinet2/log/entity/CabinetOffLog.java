package com.gizwits.lease.cabinet2.log.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-07-08 15:10:30
 */
@TableName("cabinet_off_log")
public class CabinetOffLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String mac;

    private String sno;

    private String name;

    @TableField("mac_version")
    private String macVersion;

    @TableField("mac_desc")
    private String macDesc;

    @TableField("create_time")
    private Date createTime;

    public Long getId() {

        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public String getMac() {

        return mac;
    }

    public void setMac(String mac) {

        this.mac = mac;
    }

    public String getSno() {

        return sno;
    }

    public void setSno(String sno) {

        this.sno = sno;
    }

    public String getName() {

        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public String getMacVersion() {

        return macVersion;
    }

    public void setMacVersion(String macVersion) {

        this.macVersion = macVersion;
    }

    public String getMacDesc() {

        return macDesc;
    }

    public void setMacDesc(String macDesc) {

        this.macDesc = macDesc;
    }

    public Date getCreateTime() {

        return createTime;
    }

    public void setCreateTime(Date createTime) {

        this.createTime = createTime;
    }

}
