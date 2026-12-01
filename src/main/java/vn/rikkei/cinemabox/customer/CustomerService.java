package vn.rikkei.cinemabox.customer;


import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

import vn.rikkei.cinemabox.common.DuplicateException;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req){
        String normalizedEmail = req.email().trim();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateException("Email đã tồn tại: " + normalizedEmail);
        }

        String phone = (req.phone() == null || req.phone().isBlank()) ? null : req.phone().trim();
        String level = (req.memberLevel() == null || req.memberLevel().isBlank()) ? "STANDARD" : req.memberLevel().trim();

        Customer customer = new Customer();
        customer.setFullName(req.fullName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(phone);
        customer.setMemberLevel(level);

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> list(int page, int size, String memberLevel) {
        var pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        var result = memberLevel == null
                ? customerRepository.findAll(pageable)
                : customerRepository.findByMemberLevel(memberLevel, pageable);
        return PageResponse.from(result.map(this::toResponse));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getMemberLevel(),
                customer.getCreatedAt());
    }
}
