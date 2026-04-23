package com.wordlearning.WordCCB.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordlearning.WordCCB.entity.Admin;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 管理员Mapper接口
 */
@Repository
public interface AdminMapper extends BaseMapper<Admin> {
    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员对象
     */
    Admin findByUsername(@Param("username") String username);
    
    /**
     * 更新管理员最后登录信息
     * @param adminId 管理员ID
     * @param loginIp 登录IP
     */
    void updateLoginInfo(@Param("adminId") Long adminId, @Param("lastLoginIp") String loginIp);
}
