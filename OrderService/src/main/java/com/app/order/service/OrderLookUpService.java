package com.app.order.service;

import com.app.order.client.ProductClient;
import com.app.order.dto.response.ProductDTO;
import com.app.order.exception.OrderNotFoundException;
import com.app.order.model.Order;
import com.app.order.service.dao.OrderDao;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderLookUpService {

    @Autowired
    private OrderDao dao;
    @Autowired
    private ProductClient productInterface;


    @Transactional
    public Order findPaymentIncompleteOrder(long orderId) {
        Optional<Order> optionalOrder = dao.findPaymentIncompleteOrder(orderId);
        if (optionalOrder.isPresent()) {
            return optionalOrder.get();
        }
        throw new OrderNotFoundException("order id is not correct: " + orderId);
    }

    public ProductDTO getProductById(long id) {
        try {
            return productInterface.getProductById(id);
        } catch (Exception exception) {

            throw exception;

        }

    }
}
