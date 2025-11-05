package edu.icet.service.customer.impl;

import edu.icet.dto.customer.Customer;
import edu.icet.entity.customer.CustomerEntity;
import edu.icet.repository.customer.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ModelMapper modelMapper;

    private CustomerServiceImpl customerService;

    private Customer testCustomer;
    private CustomerEntity testCustomerEntity;

    @BeforeEach
    void setUp() {
        customerService = new CustomerServiceImpl(customerRepository, modelMapper);

        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setFirstName("John");
        testCustomer.setLastName("Doe");
        testCustomer.setEmail("john.doe@example.com");
        testCustomer.setPassword("Password@123");
        testCustomer.setContactNumber("1234567890");
        testCustomer.setProfileImageUrl("/images/profile.jpg");
        testCustomer.setAddress("123 Main St");

        testCustomerEntity = new CustomerEntity();
        testCustomerEntity.setId(1L);
        testCustomerEntity.setFirstName("John");
        testCustomerEntity.setLastName("Doe");
        testCustomerEntity.setEmail("john.doe@example.com");
        testCustomerEntity.setPassword("Password@123");
        testCustomerEntity.setContactNumber("1234567890");
        testCustomerEntity.setProfileImageUrl("/images/profile.jpg");
        testCustomerEntity.setAddress("123 Main St");
    }

    @Test
    void addCustomer_withValidCustomer_returnsTrue() {
        when(modelMapper.map(testCustomer, CustomerEntity.class)).thenReturn(testCustomerEntity);
        when(customerRepository.save(any(CustomerEntity.class))).thenReturn(testCustomerEntity);

        boolean result = customerService.addCustomer(testCustomer);

        assertTrue(result);
        verify(customerRepository, times(1)).save(any(CustomerEntity.class));
        verify(modelMapper, times(1)).map(testCustomer, CustomerEntity.class);
    }

    @Test
    void addCustomer_withNullCustomer_returnsFalse() {
        boolean result = customerService.addCustomer(null);

        assertFalse(result);
        verify(customerRepository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void addCustomer_withDifferentEmail_returnsFalse() {
        CustomerEntity entityWithDifferentEmail = new CustomerEntity();
        entityWithDifferentEmail.setEmail("different@example.com");

        when(modelMapper.map(testCustomer, CustomerEntity.class)).thenReturn(testCustomerEntity);
        when(customerRepository.save(any(CustomerEntity.class))).thenReturn(entityWithDifferentEmail);

        boolean result = customerService.addCustomer(testCustomer);

        assertFalse(result);
    }

    @Test
    void deleteCustomer_withValidId_returnsTrue() {
        Long customerId = 1L;
        doNothing().when(customerRepository).deleteById(customerId);

        boolean result = customerService.deleteCustomer(customerId);

        assertTrue(result);
        verify(customerRepository, times(1)).deleteById(customerId);
    }

    @Test
    void deleteCustomer_withNullId_returnsFalse() {
        boolean result = customerService.deleteCustomer(null);

        assertFalse(result);
        verify(customerRepository, never()).deleteById(any());
    }

    @Test
    void updateCustomer_withValidData_returnsTrue() {
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(modelMapper.map(testCustomer, CustomerEntity.class)).thenReturn(testCustomerEntity);
        when(customerRepository.save(any(CustomerEntity.class))).thenReturn(testCustomerEntity);

        boolean result = customerService.updateCustomer(customerId, testCustomer);

        assertTrue(result);
        verify(customerRepository, times(1)).existsById(customerId);
        verify(customerRepository, times(1)).save(any(CustomerEntity.class));
    }

    @Test
    void updateCustomer_withNullId_returnsFalse() {
        boolean result = customerService.updateCustomer(null, testCustomer);

        assertFalse(result);
        verify(customerRepository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void updateCustomer_withNullCustomer_returnsFalse() {
        boolean result = customerService.updateCustomer(1L, null);

        assertFalse(result);
        verify(customerRepository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void updateCustomer_withNonExistentCustomer_returnsFalse() {
        Long customerId = 1L;
        when(customerRepository.existsById(customerId)).thenReturn(false);

        boolean result = customerService.updateCustomer(customerId, testCustomer);

        assertFalse(result);
        verify(customerRepository, times(1)).existsById(customerId);
        verify(customerRepository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void updateCustomer_withMismatchedId_returnsFalse() {
        Long customerId = 1L;
        testCustomer.setId(2L);
        when(customerRepository.existsById(customerId)).thenReturn(true);

        boolean result = customerService.updateCustomer(customerId, testCustomer);

        assertFalse(result);
        verify(customerRepository, never()).save(any(CustomerEntity.class));
    }

    @Test
    void getCustomerById_withExistingId_returnsCustomer() {
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomerEntity));
        when(modelMapper.map(testCustomerEntity, Customer.class)).thenReturn(testCustomer);

        Customer result = customerService.getCustomerById(customerId);

        assertNotNull(result);
        assertEquals(testCustomer.getId(), result.getId());
        assertEquals(testCustomer.getEmail(), result.getEmail());
        assertEquals(testCustomer.getFirstName(), result.getFirstName());
        verify(customerRepository, times(1)).findById(customerId);
    }

    @Test
    void getCustomerById_withNonExistentId_returnsNull() {
        Long customerId = 999L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        Customer result = customerService.getCustomerById(customerId);

        assertNull(result);
        verify(customerRepository, times(1)).findById(customerId);
    }

    @Test
    void getAllCustomers_returnsListOfCustomers() {
        CustomerEntity entity2 = new CustomerEntity();
        entity2.setId(2L);
        entity2.setEmail("jane@example.com");
        entity2.setFirstName("Jane");

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setEmail("jane@example.com");
        customer2.setFirstName("Jane");

        List<CustomerEntity> entities = Arrays.asList(testCustomerEntity, entity2);

        when(customerRepository.findAll()).thenReturn(entities);
        when(modelMapper.map(testCustomerEntity, Customer.class)).thenReturn(testCustomer);
        when(modelMapper.map(entity2, Customer.class)).thenReturn(customer2);

        List<Customer> result = customerService.getAllCustomers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("john.doe@example.com", result.get(0).getEmail());
        assertEquals("jane@example.com", result.get(1).getEmail());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void getAllCustomers_withNoCustomers_returnsEmptyList() {
        when(customerRepository.findAll()).thenReturn(Collections.emptyList());

        List<Customer> result = customerService.getAllCustomers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void existsByEmail_withExistingEmail_returnsTrue() {
        String email = "john.doe@example.com";
        when(customerRepository.existsByEmail(email)).thenReturn(true);

        boolean result = customerService.existsByEmail(email);

        assertTrue(result);
        verify(customerRepository, times(1)).existsByEmail(email);
    }

    @Test
    void existsByEmail_withNonExistingEmail_returnsFalse() {
        String email = "nonexistent@example.com";
        when(customerRepository.existsByEmail(email)).thenReturn(false);

        boolean result = customerService.existsByEmail(email);

        assertFalse(result);
        verify(customerRepository, times(1)).existsByEmail(email);
    }

    @Test
    void existsByEmail_withException_returnsFalse() {
        String email = "error@example.com";
        when(customerRepository.existsByEmail(email)).thenThrow(new RuntimeException("Database error"));

        boolean result = customerService.existsByEmail(email);

        assertFalse(result);
        verify(customerRepository, times(1)).existsByEmail(email);
    }

    @Test
    void loadUserByUsername_withExistingEmail_returnsUserDetails() {
        String email = "john.doe@example.com";
        when(customerRepository.findByEmail(email)).thenReturn(Optional.of(testCustomerEntity));

        UserDetails result = customerService.loadUserByUsername(email);

        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertEquals(testCustomerEntity.getPassword(), result.getPassword());
        assertTrue(result.getAuthorities().isEmpty());
        verify(customerRepository, times(1)).findByEmail(email);
    }

    @Test
    void loadUserByUsername_withNonExistingEmail_throwsException() {
        String email = "nonexistent@example.com";
        when(customerRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> customerService.loadUserByUsername(email));

        verify(customerRepository, times(1)).findByEmail(email);
    }

    @Test
    void isCustomerExist_withExistingEmail_returnsTrue() {
        String email = "john.doe@example.com";
        when(customerRepository.existsByEmail(email)).thenReturn(true);

        boolean result = customerService.isCustomerExist(email);

        assertTrue(result);
        verify(customerRepository, times(1)).existsByEmail(email);
    }

    @Test
    void isCustomerExist_withNonExistingEmail_returnsFalse() {
        String email = "nonexistent@example.com";
        when(customerRepository.existsByEmail(email)).thenReturn(false);

        boolean result = customerService.isCustomerExist(email);

        assertFalse(result);
        verify(customerRepository, times(1)).existsByEmail(email);
    }

    @Test
    void getCustomerByEmail_withExistingEmail_returnsCustomer() {
        String email = "john.doe@example.com";
        when(customerRepository.findByEmail(email)).thenReturn(Optional.of(testCustomerEntity));
        when(modelMapper.map(Optional.of(testCustomerEntity), Customer.class)).thenReturn(testCustomer);

        Customer result = customerService.getCustomerByEmail(email);

        assertNotNull(result);
        assertEquals(testCustomer.getEmail(), result.getEmail());
        assertEquals(testCustomer.getFirstName(), result.getFirstName());
        verify(customerRepository, times(1)).findByEmail(email);
        verify(modelMapper, times(1)).map(Optional.of(testCustomerEntity), Customer.class);
    }
}