package com.devon.building.controller.admin.customer;

import com.devon.building.constant.SystemConstant;
import com.devon.building.entity.User;
import com.devon.building.enums.Status;
import com.devon.building.enums.Transaction;
import com.devon.building.model.dto.CustomerDTO;
import com.devon.building.model.request.CustomerSearchRequest;
import com.devon.building.model.response.CustomerResponseDTO;
import com.devon.building.pagination.PaginationResult;
import com.devon.building.service.CustomerService;
import com.devon.building.service.TransactionService;
import com.devon.building.service.UserService;
import com.devon.building.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/{api.prefix}/customers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerController {
    CustomerService customerService;
    UserService userService;
    TransactionService transactionService;
    private static final String CUSTOMER = "customer";
    private static final String STATUS = "status";
    private static final String CSKH = "CSKH";
    private static final String DDX = "DDX";


    @GetMapping("/list")
    public String listCustomers(@RequestParam(value = "page", defaultValue = "1") String pagetr, @ModelAttribute CustomerSearchRequest customerSearchRequest, Model model) {
        int page = 1;
        try {
            page = Integer.parseInt(pagetr);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        CustomerSearchRequest customerSearchRequest1 = new CustomerSearchRequest();
        model.addAttribute(CUSTOMER, customerSearchRequest1);
        model.addAttribute(STATUS, Status.getStatus());
        model.addAttribute("staffs", userService.getStaffs());
        if (SecurityUtils.getAuthorities().contains(SystemConstant.STAFF_ROLE)) {
            User user = userService.getUserInfo(SecurityUtils.getCurrentUsername());
            customerSearchRequest.setStaffId(user.getId());
        }
        PaginationResult<CustomerResponseDTO> customerResponse = customerService.getCustomers(customerSearchRequest, page, SystemConstant.MAX_RESULT, SystemConstant.MAX_NAVIGATION_PAGE);
        model.addAttribute("result", customerResponse);
        return "admin/customer/customerList"; // Return the view name for listing customers
    }

    @GetMapping
    public ResponseEntity<Object> getStaff(@RequestParam(value = "customerId", required = false) Long customerId) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.loadStaffs(customerId));
    }

    @GetMapping("/edit")
    public String editCustomer(@ModelAttribute CustomerResponseDTO customerResponseDTO, Model model) {
        CustomerResponseDTO customer = new CustomerResponseDTO();
        model.addAttribute(CUSTOMER, customer);
        model.addAttribute(STATUS, Status.getStatus());
        return "/admin/customer/customerEdit";
    }

    @GetMapping("{id}/update")
    public String updateCustomer(@PathVariable Long id,  Model model) {
        if (SecurityUtils.getAuthorities().contains(SystemConstant.STAFF_ROLE)) {
            User user = userService.getUserInfo(SecurityUtils.getCurrentUsername());
            boolean isAssigned = user.getCustomers().stream().anyMatch(customer -> customer.getId().equals(id));
            if (!isAssigned) {
                return "404";
            }
        }
        CustomerDTO customer = customerService.getCustomerById(id);
        model.addAttribute(CUSTOMER, customer);
        model.addAttribute(STATUS, Status.getStatus());
        model.addAttribute("transaction", Transaction.getStatus());
        model.addAttribute("transactionCSKH", transactionService.getTransactions(id, CSKH));
        model.addAttribute("transactionDDX", transactionService.getTransactions(id, DDX));
        return "/admin/customer/customerEdit";
    }
}
