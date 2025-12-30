package com.gizwits.lease.cabinet2log.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  * 记录柜子和netty server 的通讯日志，此日志保存三天 Mapper 接口
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-04-03
 */
public interface Cabinet2LogDao extends BaseMapper<Cabinet2Log> {

    @Insert("INSERT INTO ${tableName} (cabinet_mac,ctx,ctime,type,from_type,msg_type) VALUES(#{cabinet2Log.cabinetMac},#{cabinet2Log.ctx},#{cabinet2Log.ctime},#{cabinet2Log.type},#{cabinet2Log.fromType},#{cabinet2Log.msgType})")
    Integer insert(@Param("tableName")String tableName, @Param("cabinet2Log")Cabinet2Log cabinet2Log);

}