package com.hotelshare.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.dto.PasswordChangeDTO;
import com.hotelshare.dto.PasswordResetDTO;
import com.hotelshare.dto.UserLoginDTO;
import com.hotelshare.dto.UserRegisterDTO;
import com.hotelshare.dto.UserTagDTO;
import com.hotelshare.dto.UserUpdateDTO;
import com.hotelshare.entity.InterestTag;
import com.hotelshare.entity.SharePost;
import com.hotelshare.entity.User;
import com.hotelshare.entity.UserTag;
import com.hotelshare.service.InterestTagService;
import com.hotelshare.service.PostFavoriteService;
import com.hotelshare.service.UserService;
import com.hotelshare.service.UserTagService;
import com.hotelshare.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserTagService userTagService;

    @Autowired
    private InterestTagService interestTagService;

    @Autowired
    private PostFavoriteService postFavoriteService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Integer getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        return (userIdObj != null) ? Integer.parseInt(userIdObj.toString()) : 1;
    }

    private Character convertToCharacter(String gender) {
        if (gender == null || gender.isEmpty()) {
            return null;
        }
        return gender.charAt(0);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        if (userService.getByUsername(registerDTO.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        if (registerDTO.getPhone() != null && userService.getUserByPhone(registerDTO.getPhone()) != null) {
            return Result.error("手机号已被注册");
        }

        if (registerDTO.getEmail() != null && userService.getUserByEmail(registerDTO.getEmail()) != null) {
            return Result.error("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setGender(convertToCharacter(registerDTO.getGender()));
        user.setAge(registerDTO.getAge());
        user.setRole(0);
        user.setStatus(1);
        user.setCreditScore(80); // 设置初始信用分

        boolean saved = userService.save(user);
        if (!saved) {
            return Result.error("注册失败");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole());

        return Result.success(result);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        User user = userService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("账户已被禁用，请联系管理员");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole());
        result.put("avatar", user.getAvatar());

        return Result.success(result);
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody PasswordResetDTO resetDTO) {
        User user = userService.getUserByPhone(resetDTO.getPhone());
        if (user == null) {
            return Result.error("该手机号未注册");
        }

        user.setPassword(passwordEncoder.encode(resetDTO.getNewPassword()));
        boolean updated = userService.updateById(user);

        return updated ? Result.success() : Result.error("密码重置失败");
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        User user = userService.getById(userId);

        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setPassword(null);

        List<UserTag> userTags = userTagService.getTagsByUserId(userId);
        List<Integer> tagIds = userTags.stream()
                .map(UserTag::getTagId)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("tagIds", tagIds);

        return Result.success(result);
    }

    @PutMapping("/info")
    public Result<Void> updateUserInfo(@Valid @RequestBody UserUpdateDTO updateDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        User user = userService.getById(userId);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (updateDTO.getPhone() != null && !updateDTO.getPhone().equals(user.getPhone())) {
            User existUser = userService.getUserByPhone(updateDTO.getPhone());
            if (existUser != null && !existUser.getUserId().equals(userId)) {
                return Result.error("手机号已被其他用户使用");
            }
        }

        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equals(user.getEmail())) {
            User existUser = userService.getUserByEmail(updateDTO.getEmail());
            if (existUser != null && !existUser.getUserId().equals(userId)) {
                return Result.error("邮箱已被其他用户使用");
            }
        }

        if (updateDTO.getUsername() != null) user.setUsername(updateDTO.getUsername());
        if (updateDTO.getPhone() != null) user.setPhone(updateDTO.getPhone());
        if (updateDTO.getEmail() != null) user.setEmail(updateDTO.getEmail());
        if (updateDTO.getGender() != null) user.setGender(convertToCharacter(updateDTO.getGender()));
        if (updateDTO.getAge() != null) user.setAge(updateDTO.getAge());
        if (updateDTO.getAvatar() != null) user.setAvatar(updateDTO.getAvatar());

        boolean updated = userService.updateById(user);
        return updated ? Result.success() : Result.error("更新失败");
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeDTO changeDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        User user = userService.getById(userId);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(changeDTO.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(changeDTO.getNewPassword()));
        boolean updated = userService.updateById(user);

        return updated ? Result.success() : Result.error("密码修改失败");
    }

    @GetMapping("/tags")
    public Result<List<InterestTag>> getAllTags() {
        List<InterestTag> tags = interestTagService.list();
        return Result.success(tags);
    }

    @PostMapping("/tags")
    public Result<Void> updateUserTags(@Valid @RequestBody UserTagDTO tagDTO, HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);

        userTagService.removeByUserId(userId);

        for (Integer tagId : tagDTO.getTagIds()) {
            UserTag userTag = new UserTag();
            userTag.setUserId(userId);
            userTag.setTagId(tagId);
            userTagService.save(userTag);
        }

        return Result.success();
    }

    @GetMapping("/favorites")
    public Result<PageResult<SharePost>> getUserFavorites(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Integer userId = getCurrentUserId(request);
        PageResult<SharePost> result = postFavoriteService.getUserFavorites(userId, current, size);
        return Result.success(result);
    }
}
