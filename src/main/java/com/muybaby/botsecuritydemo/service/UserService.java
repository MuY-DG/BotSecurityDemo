package com.muybaby.botsecuritydemo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.muybaby.botsecuritydemo.dto.UserDTO;
import com.muybaby.botsecuritydemo.entity.User;
import com.muybaby.botsecuritydemo.vo.UserVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
    
    /**
     * 根据ID查询用户
     */
    User getUserById(Long id);
    
    /**
     * 获取用户详细信息
     */
    UserVO getUserDetail(Long id);
    
    /**
     * 分页查询用户列表
     */
    Page<UserVO> getUserPage(Integer pageNum, Integer pageSize, String keyword);
    
    /**
     * 创建用户
     */
    Long createUser(UserDTO userDTO);
    
    /**
     * 更新用户
     */
    void updateUser(Long id, UserDTO userDTO);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 获取用户的角色列表
     */
    List<String> getUserRoles(Long userId);
    
    /**
     * 获取用户的权限列表
     */
    List<String> getUserPermissions(Long userId);
    
    /**
     * 分配用户角色
     */
    void assignRoles(Long userId, List<Long> roleIds);
}
