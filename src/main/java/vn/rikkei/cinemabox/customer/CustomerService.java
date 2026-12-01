package vn.rikkei.cinemabox.customer;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.PageResponse;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse customerResponse(CreateCustomerRequest req){
        String normalizedEmail = req.email().trim();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email đã tồn tại: " + normalizedEmail);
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
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng id=" + id));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomerByEmail(String email) {
        int page;
        int size;
        try{
            page = (pageStr == null || pageStr.isBlank()) ? 0 : Integer.parseInt(pageStr);
            size = (sizeStr == null || sizeStr.isBlank()) ? 10 : Integer.parseInt(sizeStr);
        }catch (NumberFormatException e){
            throw new IllegalArgumentException("Tham số page hoặc size không hợp lệ");
        }
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Tham số page phải >= 0 và size phải > 0");
        }
    }
}
