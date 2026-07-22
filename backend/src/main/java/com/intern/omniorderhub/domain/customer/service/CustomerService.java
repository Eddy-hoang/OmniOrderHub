package com.intern.omniorderhub.service;

import com.intern.omniorderhub.dto.CustomerRequest;
import com.intern.omniorderhub.dto.CustomerResponse;
import com.intern.omniorderhub.entity.Customer;
import com.intern.omniorderhub.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request){
        log.info("Create customer with phone: {}", request.getPhone());
        //kiểm tra số điện thoại đã có chưa
        if(customerRepository.existsByPhone(request.getPhone())){
            throw new RuntimeException("Số điện thoại đã được sử dụng");
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .build();

        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(UUID id, CustomerRequest request){
        log.info("Updating customer: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Khách hàng không tồn tại"));
        // Nếu đổi số điện thoại, kiểm tra trùng
        if (!customer.getPhone().equals(request.getPhone()) &&
                customerRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Số điện thoại đã được sử dụng");
        }
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());

        Customer updated  = customerRepository.save(customer);
        return mapToResponse(updated);
    }

    // Lấy tất cả khách hàng (có phân trang, tìm kiếm)
    public Page<CustomerResponse> getCustomers(String search, Pageable pageable) {
        log.info("Fetching customers with search: {}", search);
        Page<Customer> customers;
        if (search != null && !search.isEmpty()) {
            customers = customerRepository.findByNameContainingIgnoreCaseOrPhoneContaining(search, search, pageable);
        } else {
            customers = customerRepository.findAll(pageable);
        }
        return customers.map(this::mapToResponse);
    }

    // Lấy khách hàng theo ID
    public CustomerResponse getCustomerById(UUID id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Khách hàng không tồn tại"));
        return mapToResponse(customer);
    }

    @Transactional
    public void deleteCustomer(UUID id) {
        log.info("Deleting customer: {}", id);
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Khách hàng không tồn tại");
        }
        customerRepository.deleteById(id);
    }

    //Map entity -> DTO
    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .address(customer.getAddress())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}
