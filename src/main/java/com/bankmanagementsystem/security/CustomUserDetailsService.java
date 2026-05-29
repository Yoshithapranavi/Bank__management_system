package com.bankmanagementsystem.security;

import com.bankmanagementsystem.entity.Customer;
import com.bankmanagementsystem.exception.CustomerNotFoundException;
import com.bankmanagementsystem.repository.CustomerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    public CustomUserDetailsService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + username));
        return new CustomUserPrincipal(customer);
    }
}
