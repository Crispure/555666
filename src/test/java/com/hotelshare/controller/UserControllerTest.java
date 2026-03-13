package com.hotelshare.controller;

import com.hotelshare.dto.UserLoginDTO;
import com.hotelshare.dto.UserRegisterDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private UserRegisterDTO registerDTO;
    private UserLoginDTO loginDTO;

    @BeforeEach
    public void setUp() {
        long timestamp = System.currentTimeMillis();
        // 准备注册数据
        registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("test" + timestamp); // 确保用户名长度符合要求
        registerDTO.setPassword("123456");
        // 确保手机号是11位
        String phone = "139" + String.format("%08d", timestamp % 100000000);
        registerDTO.setPhone(phone);
        registerDTO.setEmail("test" + timestamp + "@example.com"); // 确保邮箱唯一

        // 准备登录数据
        loginDTO = new UserLoginDTO();
        loginDTO.setUsername(registerDTO.getUsername());
        loginDTO.setPassword(registerDTO.getPassword());
    }

    @Test
    public void testRegister() throws Exception {
        // 测试注册接口
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\": \"" + registerDTO.getUsername() + "\", " +
                        "\"password\": \"" + registerDTO.getPassword() + "\", " +
                        "\"phone\": \"" + registerDTO.getPhone() + "\", " +
                        "\"email\": \"" + registerDTO.getEmail() + "\" " +
                        "}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("success"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.token").exists())
                .andDo(print());
    }

    @Test
    public void testLogin() throws Exception {
        // 先注册一个用户
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\": \"" + registerDTO.getUsername() + "\", " +
                        "\"password\": \"" + registerDTO.getPassword() + "\", " +
                        "\"phone\": \"" + registerDTO.getPhone() + "\", " +
                        "\"email\": \"" + registerDTO.getEmail() + "\" " +
                        "}"));

        // 测试登录接口
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\": \"" + loginDTO.getUsername() + "\", " +
                        "\"password\": \"" + loginDTO.getPassword() + "\" " +
                        "}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("success"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.token").exists())
                .andDo(print());
    }

    @Test
    public void testRegisterWithExistingUsername() throws Exception {
        // 先注册一个用户
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\": \"" + registerDTO.getUsername() + "\", " +
                        "\"password\": \"" + registerDTO.getPassword() + "\", " +
                        "\"phone\": \"" + registerDTO.getPhone() + "\", " +
                        "\"email\": \"" + registerDTO.getEmail() + "\" " +
                        "}"));

        // 再次使用相同的用户名注册
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\": \"" + registerDTO.getUsername() + "\", " +
                        "\"password\": \"123456\", " +
                        "\"phone\": \"13800138009\", " +
                        "\"email\": \"test999@example.com\" " +
                        "}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(500))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("用户名已存在"))
                .andDo(print());
    }
}
