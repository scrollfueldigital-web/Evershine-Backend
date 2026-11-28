package com.evershine.EvershineServer.orderApi.repository;

import com.evershine.EvershineServer.orderApi.entity.CustomerOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, UUID> {

    // User fetches his own orders (page size 10)
    @EntityGraph(attributePaths = {"appUser"})
    Page<CustomerOrder> findByAppUser_UsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    // Admin fetches all orders (page size 10)
    @EntityGraph(attributePaths = {"appUser"})
    Page<CustomerOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Cascade delete when user deletes account
    int deleteByAppUser_Username(String username);
}
