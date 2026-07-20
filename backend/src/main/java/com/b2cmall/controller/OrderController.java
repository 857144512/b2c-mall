package com.b2cmall.controller;

import com.b2cmall.common.PageResult;
import com.b2cmall.common.Result;
import com.b2cmall.dto.OrderCreateDTO;
import com.b2cmall.security.JwtUtils;
import com.b2cmall.service.OrderService;
import com.b2cmall.vo.OrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtUtils jwtUtils;

    @PostMapping("/create")
    public Result<OrderVO> create(@RequestHeader("Authorization") String authHeader,
                                   @Valid @RequestBody OrderCreateDTO dto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        OrderVO vo = orderService.create(userId, dto);
        return Result.success(vo);
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        OrderVO vo = orderService.detail(id);
        return Result.success(vo);
    }

    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(@RequestHeader("Authorization") String authHeader,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) Integer status) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        PageResult<OrderVO> page = orderService.listByUser(userId, pageNum, pageSize, status);
        return Result.success(page);
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@RequestHeader("Authorization") String authHeader,
                             @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        orderService.pay(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@RequestHeader("Authorization") String authHeader,
                                @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        orderService.cancel(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtils.getUserIdFromToken(token);
        orderService.confirm(userId, id);
        return Result.success();
    }
}
