package com.gizwits.lease.packages.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.packages.dao.TimePackageOrderBlockedDao;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.util.AreaUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 月卡冻结 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2018-12-28
 */
@Service
@Slf4j
public class TimePackageOrderBlockedServiceImpl extends ServiceImpl<TimePackageOrderBlockedDao, TimePackageBlocked> implements TimePackageOrderBlockedService {

    @Override
    public TimePackageBlocked getTimePackageBlocked(Integer userId, String city) {
        return selectOne(new EntityWrapper<TimePackageBlocked>()
                .eq("user_id",userId)
//                .eq("activity_id",activityId)
                .like("city",city)
                .eq("is_blocked",PackageBlockedType.BLOCKED.getCode())
                .last("limit 1")
        );
    }

    @Override
    public Integer getCount(Integer userId, Integer activityId, String city) {
        return selectCount(new EntityWrapper<TimePackageBlocked>()
                .eq("user_id",userId)
                .eq("activity_id",activityId)
                .like("city",city)
        );
    }

    @Override
    public TimePackageBlocked getBlocked(Integer userId,String province,String city) {
        Wrapper<TimePackageBlocked> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId).eq("is_blocked",PackageBlockedType.BLOCKED.getCode());
        return selectOne(AreaUtil.wrapLike(wrapper, province, city)
                .orderBy("ctime",false).last("limit 1")
        );
    }
}
