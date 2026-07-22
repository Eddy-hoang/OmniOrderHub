package com.intern.omniorderhub.domain.customer.service;

import com.intern.omniorderhub.domain.customer.dto.CustomerRequest;
import com.intern.omniorderhub.domain.customer.dto.CustomerResponse;
import com.intern.omniorderhub.domain.customer.entity.Customer;
import com.intern.omniorderhub.domain.customer.repository.CustomerRepository;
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
        //kiÃ¡Â»Æ’m tra sÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i Ã„â€˜ÃƒÂ£ cÃƒÂ³ chÃ†Â°a
        if(customerRepository.existsByPhone(request.getPhone())){
            throw new RuntimeException("SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c sÃ¡Â»Â­ dÃ¡Â»Â¥ng");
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
                .orElseThrow(()->new RuntimeException("KhÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i"));
        // NÃ¡ÂºÂ¿u Ã„â€˜Ã¡Â»â€¢i sÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i, kiÃ¡Â»Æ’m tra trÃƒÂ¹ng
        if (!customer.getPhone().equals(request.getPhone()) &&
                customerRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c sÃ¡Â»Â­ dÃ¡Â»Â¥ng");
        }
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());

        Customer updated  = customerRepository.save(customer);
        return mapToResponse(updated);
    }

    // LÃ¡ÂºÂ¥y tÃ¡ÂºÂ¥t cÃ¡ÂºÂ£ khÃƒÂ¡ch hÃƒÂ ng (cÃƒÂ³ phÃƒÂ¢n trang, tÃƒÂ¬m kiÃ¡ÂºÂ¿m)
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

    // LÃ¡ÂºÂ¥y khÃƒÂ¡ch hÃƒÂ ng theo ID
    public CustomerResponse getCustomerById(UUID id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("KhÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i"));
        return mapToResponse(customer);
    }

    @Transactional
    public void deleteCustomer(UUID id) {
        log.info("Deleting customer: {}", id);
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("KhÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i");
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
