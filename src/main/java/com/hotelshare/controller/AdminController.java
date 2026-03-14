package com.hotelshare.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.hotelshare.common.PageResult;
import com.hotelshare.common.Result;
import com.hotelshare.entity.Hotel;
import com.hotelshare.entity.Order;
import com.hotelshare.entity.Room;
import com.hotelshare.entity.SharePost;
import com.hotelshare.entity.User;
import com.hotelshare.dto.ReportHandleDTO;
import com.hotelshare.service.AdminStatsService;
import com.hotelshare.service.HotelService;
import com.hotelshare.service.OrderService;
import com.hotelshare.service.ReportService;
import com.hotelshare.service.RoomService;
import com.hotelshare.service.SharePostService;
import com.hotelshare.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private SharePostService sharePostService;

    @Autowired
    private ReportService reportService;
    
    @Autowired
    private AdminStatsService adminStatsService;

    @PostMapping("/reset-admin-password")
    public Result<String> resetAdminPassword() {
        User admin = userService.getByUsername("admin");
        if (admin == null) {
            User newAdmin = new User();
            newAdmin.setUsername("admin");
            newAdmin.setPassword(passwordEncoder.encode("123456"));
            newAdmin.setPhone("13800138000");
            newAdmin.setEmail("admin@hotelshare.com");
            newAdmin.setGender('M');
            newAdmin.setAge(30);
            newAdmin.setRole(1);
            boolean saved = userService.save(newAdmin);
            return saved ? Result.success("管理员账户创建成功，密码: 123456") : Result.error("创建失败");
        }
        
        admin.setPassword(passwordEncoder.encode("123456"));
        boolean updated = userService.updateById(admin);
        
        return updated ? Result.success("管理员密码已重置为: 123456") : Result.error("重置失败");
    }

    @GetMapping("/check")
    public Result<String> checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        return Result.success("管理员权限验证通过");
    }

    @GetMapping("/stats/dashboard")
    public Result<Map<String, Object>> getDashboardStats(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        Map<String, Object> stats = adminStatsService.getDashboardStats();
        return Result.success(stats);
    }

    @GetMapping("/stats/users")
    public Result<Map<String, Object>> getUserStats(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        Map<String, Object> stats = adminStatsService.getUserStats();
        return Result.success(stats);
    }

    @GetMapping("/stats/orders")
    public Result<Map<String, Object>> getOrderStats(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        Map<String, Object> stats = adminStatsService.getOrderStats();
        return Result.success(stats);
    }

    @GetMapping("/stats/revenue")
    public Result<Map<String, Object>> getRevenueStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        Map<String, Object> stats = adminStatsService.getRevenueStats(startDate, endDate);
        return Result.success(stats);
    }

    @GetMapping("/stats/posts")
    public Result<Map<String, Object>> getPostStats(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权访问");
        }
        Map<String, Object> stats = adminStatsService.getPostStats();
        return Result.success(stats);
    }

    @GetMapping("/user/list")
    public Result<List<User>> getUserList() {
        List<User> users = userService.list();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    @PutMapping("/user/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) {
            return Result.error("无权限");
        }
        
        Integer status = body.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }
        
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getRole() == 1) {
            return Result.error("不能修改管理员状态");
        }
        
        user.setStatus(status);
        boolean updated = userService.updateById(user);
        return updated ? Result.success() : Result.error("更新失败");
    }

    @GetMapping("/hotel/list")
    public Result<List<Hotel>> getHotelList() {
        List<Hotel> hotels = hotelService.list();
        return Result.success(hotels);
    }

    @PostMapping("/hotel")
    public Result<Hotel> addHotel(@RequestBody Hotel hotel) {
        boolean saved = hotelService.save(hotel);
        return saved ? Result.success(hotel) : Result.error("添加失败");
    }

    @PutMapping("/hotel/{id}")
    public Result<Void> updateHotel(@PathVariable Integer id, @RequestBody Hotel hotel) {
        hotel.setHotelId(id);
        boolean updated = hotelService.updateById(hotel);
        return updated ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/hotel/{id}")
    public Result<Void> deleteHotel(@PathVariable Integer id) {
        boolean deleted = hotelService.removeById(id);
        return deleted ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/room/list")
    public Result<List<Room>> getRoomList(@RequestParam(required = false) Integer hotelId) {
        List<Room> rooms;
        if (hotelId != null) {
            PageResult<Room> result = roomService.getRoomPage(1L, 100L, hotelId);
            rooms = result.getRecords();
        } else {
            PageResult<Room> result = roomService.getRoomPage(1L, 100L, null);
            rooms = result.getRecords();
        }
        return Result.success(rooms);
    }

    @PostMapping("/room")
    public Result<Room> addRoom(@RequestBody Room room) {
        boolean saved = roomService.save(room);
        return saved ? Result.success(room) : Result.error("添加失败");
    }

    @PutMapping("/room/{id}")
    public Result<Void> updateRoom(@PathVariable Integer id, @RequestBody Room room) {
        room.setRoomId(id);
        boolean updated = roomService.updateById(room);
        return updated ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/room/{id}")
    public Result<Void> deleteRoom(@PathVariable Integer id) {
        boolean deleted = roomService.removeById(id);
        return deleted ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/order/list")
    public Result<PageResult<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        
        logger.info("[排查日志-后端] 收到获取订单列表请求, current={}, size={}, status={}", current, size, status);
        
        try {
            PageResult<Order> result = orderService.getAllOrderPage(current, size, status);
            
            logger.info("[排查日志-后端] 查到的订单数量: {}", result != null && result.getRecords() != null ? result.getRecords().size() : 0);
            logger.info("[排查日志-后端] 总记录数: {}", result != null ? result.getTotal() : 0);
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("[排查日志-后端] 获取订单列表失败", e);
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/order/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }
        
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        order.setStatus(status);
        boolean updated = orderService.updateById(order);
        return updated ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/order/{id}")
    public Result<Void> deleteOrder(@PathVariable Integer id) {
        boolean deleted = orderService.removeById(id);
        return deleted ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/post/list")
    public Result<PageResult<SharePost>> getPostList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer hotelId) {
        PageResult<SharePost> result = sharePostService.getPostPage(current, size, hotelId);
        return Result.success(result);
    }

    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Integer id) {
        boolean deleted = sharePostService.removeById(id);
        return deleted ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/report/list")
    public Result<PageResult<Map<String, Object>>> getReportList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        PageResult<Map<String, Object>> result = reportService.getReportPage(current, size, status);
        return Result.success(result);
    }

    @PutMapping("/report/{id}/handle")
    public Result<Void> handleReport(
            @PathVariable Integer id,
            @RequestBody ReportHandleDTO handleDTO,
            HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        
        boolean success = reportService.handleReport(
            id, 
            handleDTO.getStatus(), 
            handleDTO.getHandleResult(), 
            userId
        );
        
        return success ? Result.success() : Result.error("处理失败");
    }
}
