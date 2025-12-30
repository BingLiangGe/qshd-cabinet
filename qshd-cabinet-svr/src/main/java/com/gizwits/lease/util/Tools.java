package com.gizwits.lease.util;

        import java.util.Objects;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-06-07 09:40:39
 */
public final class Tools {

    public static boolean isNotEmpty(String str) {

        return Objects.nonNull(str) && !"".equals(str.trim());
    }
}
