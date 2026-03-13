package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.User;

public interface UserService extends IService<User> {
    User getUserByPhone(String phone);
    User getUserByEmail(String email);
    User getByUsername(String username);
}
