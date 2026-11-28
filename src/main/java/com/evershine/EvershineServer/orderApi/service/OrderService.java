package com.evershine.EvershineServer.orderApi.service;

import com.evershine.EvershineServer.CartApi.repository.CartRepository;
import com.evershine.EvershineServer.blogApi.dto.PageResponseDto;
import com.evershine.EvershineServer.orderApi.dto.CartItemRequestDto;
import com.evershine.EvershineServer.orderApi.dto.OrderResponseDto;
import com.evershine.EvershineServer.orderApi.entity.CustomerOrder;
import com.evershine.EvershineServer.orderApi.repository.CustomerOrderRepository;
import com.evershine.EvershineServer.projectExceptionHandler.ResourceNotFoundException;
import com.evershine.EvershineServer.securityConf.entity.AppUser;
import com.evershine.EvershineServer.securityConf.repository.AppUserRepository;
import com.evershine.EvershineServer.securityConf.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class OrderService {
    private final CustomerOrderRepository orderRepository;
    private final AppUserRepository appUserRepository;
    private final CartRepository cartRepository;
    private final WhatsAppService whatsAppService;

    @Transactional
    public OrderResponseDto createOrder(String username, List<CartItemRequestDto> carts){
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("User does not exist"));

        List<UUID> productIds = carts.stream()
                .map(CartItemRequestDto::getProductId)
                .distinct()
                .toList();

        CustomerOrder order = new CustomerOrder();
        order.setProductIds(productIds);
        order.setAppUser(user);
        order = orderRepository.save(order);

        cartRepository.deleteByAppUser_UsernameAndProduct_IdIn(username,productIds);

        whatsAppService
                .sendOrderConfirmation(user.getPhoneNum(), user.getName(), order.getId().toString().substring(0, 8).toUpperCase(), carts);

        return toOrderResponseDto(order,user);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OrderResponseDto> getMyOrders(String username, int pageNo) {
        Page<CustomerOrder> orderPage = orderRepository
                .findByAppUser_UsernameOrderByCreatedAtDesc(
                    username,
                    PageRequest.of(Math.max(pageNo, 0), 10)
        );

        Page<OrderResponseDto> dtoPage = orderPage.map(order -> toOrderResponseDto(order, order.getAppUser()));

        return PageResponseDto.from(dtoPage);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OrderResponseDto> getAllOrder(int page){
        Page<CustomerOrder> orderPage =
                orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), 10));

        Page<OrderResponseDto>orders = orderPage.map(order-> toOrderResponseDto(order, order.getAppUser()));
        return PageResponseDto.from(orders);
    }

    @Transactional
    public Map<String, Boolean> deleteOrder(UUID orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        orderRepository.deleteById(orderId);
        return Map.of("deleted", true);
    }
    private OrderResponseDto toOrderResponseDto(CustomerOrder order, AppUser user){
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getId());
        dto.setProductIds(order.getProductIds());
        dto.setCustomerName(user.getName());
        dto.setPhone(user.getPhoneNum());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }
}
