package com.storeflow.backend.customer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Test
    void shouldCreateCustomer() {

        // Arrange: preparar os dados
        CustomerRequest request = new CustomerRequest();
        request.setPersonType("PF");
        request.setName("Helio Lima");
        request.setDocument("529.982.247-25");

        Customer customer = new Customer();
        customer.setPersonType("PF");
        customer.setName("Helio Lima");
        customer.setDocument("52998224725");

        CustomerResponse response = new CustomerResponse();
        response.setName("Helio Lima");

        // Simular o comportamento das dependências
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(customerRepository.existsByDocument("52998224725"))
                .thenReturn(false);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        // Act: executar o cadastro
        CustomerResponse result = customerService.create(request);

        // Assert: verificar o resultado
        assertEquals("Helio Lima", result.getName());

        verify(customerRepository).save(customer);
    }

    @Test
    void shouldNotCreateCustomerWithDuplicateDocument() {

        // Arrange: preparar os dados
        CustomerRequest request = new CustomerRequest();
        request.setPersonType("PF");
        request.setName("Helio Lima");
        request.setDocument("529.982.247-25");

        Customer customer = new Customer();
        customer.setPersonType("PF");
        customer.setName("Helio Lima");
        customer.setDocument("52998224725");

        when(customerMapper.toEntity(request)).thenReturn(customer);

        when(customerRepository.existsByDocument("52998224725"))
                .thenReturn(true);

        // Act e Assert: verificar a exceção
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> customerService.create(request)
        );

        assertEquals(
                HttpStatus.CONFLICT.value(),
                exception.getStatusCode().value()
        );

        // Verificar que não houve tentativa de salvar
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldFindCustomerById() {

        // Arrange: preparar os dados
        Long customerId = 1L;

        Customer customer = new Customer();
        customer.setName("Helio Lima");

        CustomerResponse response = new CustomerResponse();
        response.setId(customerId);
        response.setName("Helio Lima");

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.of(customer));

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        // Act: buscar o cliente
        CustomerResponse result = customerService.findById(customerId);

        // Assert: verificar o resultado
        assertEquals(customerId, result.getId());
        assertEquals("Helio Lima", result.getName());

        verify(customerRepository).findById(customerId);
    }

    @Test
    void shouldThrowNotFoundWhenCustomerDoesNotExist() {

        // Arrange: preparar um ID inexistente
        Long customerId = 9999L;

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.empty());

        // Act e Assert: verificar a exceção
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> customerService.findById(customerId)
        );

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                exception.getStatusCode().value()
        );

        assertEquals(
                "Cliente não encontrado",
                exception.getReason()
        );

        verify(customerRepository).findById(customerId);
    }

    @Test
    void shouldUpdateCustomer() {

        // Arrange: preparar o cliente existente
        Long customerId = 1L;

        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setPersonType("PF");
        customer.setName("Nome Antigo");

        CustomerRequest request = new CustomerRequest();
        request.setPersonType("PF");
        request.setName("Nome Atualizado");

        CustomerResponse response = new CustomerResponse();
        response.setId(customerId);
        response.setName("Nome Atualizado");

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        // Act: atualizar o cliente
        CustomerResponse result = customerService.update(customerId, request);

        // Assert: verificar a atualização
        assertEquals("Nome Atualizado", result.getName());
        assertEquals("Nome Atualizado", customer.getName());

        verify(customerRepository).save(customer);
        verify(customerMapper).toResponse(customer);
        verify(customerMapper).toResponse(customer);
    }

    @Test
    void shouldNotUpdateCustomerWithDuplicateDocument() {

        // Arrange: preparar dois clientes
        Long customerId = 1L;

        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setPersonType("PF");
        customer.setName("Cliente Antigo");

        CustomerRequest request = new CustomerRequest();
        request.setPersonType("PF");
        request.setName("Cliente Atualizado");
        request.setDocument("529.982.247-25");

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.of(customer));

        when(customerRepository.existsByDocumentAndIdNot(
                "52998224725", customerId
        )).thenReturn(true);

        // Act e Assert: verificar o conflito
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> customerService.update(customerId, request)
        );

        assertEquals(
                HttpStatus.CONFLICT.value(),
                exception.getStatusCode().value()
        );

        // Garantir que não salvou a atualização
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldDeactivateCustomer() {

        // Arrange: preparar um cliente ativo
        Long customerId = 1L;

        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Helio Lima");
        customer.setActive(true);

        CustomerResponse response = new CustomerResponse();
        response.setId(customerId);
        response.setName("Helio Lima");
        response.setActive(false);

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        // Act: desativar o cliente
        CustomerResponse result = customerService.deactivate(customerId);

        // Assert: verificar a desativação
        assertFalse(customer.getActive());
        assertFalse(result.getActive());

        verify(customerRepository).save(customer);
    }

    @Test
    void shouldActivateCustomer() {

        // Arrange: preparar um cliente desativado
        Long customerId = 1L;

        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Helio Lima");
        customer.setActive(false);

        CustomerResponse response = new CustomerResponse();
        response.setId(customerId);
        response.setName("Helio Lima");
        response.setActive(true);

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        // Act: reativar o cliente
        CustomerResponse result = customerService.activate(customerId);

        // Assert: verificar a reativação
        assertTrue(customer.getActive());
        assertTrue(result.getActive());
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldFindAllActiveCustomers() {

        // Arrange: preparar clientes ativos
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setName("Cliente Um");

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Cliente Dois");

        CustomerResponse response1 = new CustomerResponse();
        response1.setId(1L);
        response1.setName("Cliente Um");

        CustomerResponse response2 = new CustomerResponse();
        response2.setId(2L);
        response2.setName("Cliente Dois");

        when(customerRepository.findByActiveTrue())
                .thenReturn(java.util.List.of(customer1, customer2));

        when(customerMapper.toResponse(customer1))
                .thenReturn(response1);

        when(customerMapper.toResponse(customer2))
                .thenReturn(response2);

        // Act: listar clientes ativos
        java.util.List<CustomerResponse> result = customerService.findAll();

        // Assert: verificar a lista
        assertEquals(2, result.size());
        assertEquals("Cliente Um", result.get(0).getName());
        assertEquals("Cliente Dois", result.get(1).getName());

        verify(customerRepository).findByActiveTrue();
    }

    @Test
    void shouldFindAllInactiveCustomers() {

        // Arrange: preparar clientes inativos
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setName("Cliente Inativo Um");

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Cliente Inativo Dois");

        CustomerResponse response1 = new CustomerResponse();
        response1.setId(1L);
        response1.setName("Cliente Inativo Um");

        CustomerResponse response2 = new CustomerResponse();
        response2.setId(2L);
        response2.setName("Cliente Inativo Dois");

        when(customerRepository.findByActiveFalse())
                .thenReturn(java.util.List.of(customer1, customer2));

        when(customerMapper.toResponse(customer1))
                .thenReturn(response1);

        when(customerMapper.toResponse(customer2))
                .thenReturn(response2);

        // Act: listar clientes inativos
        java.util.List<CustomerResponse> result =
                customerService.findAllInactive();

        // Assert: verificar a lista
        assertEquals(2, result.size());
        assertEquals("Cliente Inativo Um", result.get(0).getName());
        assertEquals("Cliente Inativo Dois", result.get(1).getName());

        verify(customerRepository).findByActiveFalse();
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingCustomerDoesNotExist() {

        // Arrange: preparar um ID inexistente
        Long customerId = 9999L;

        CustomerRequest request = new CustomerRequest();
        request.setPersonType("PF");
        request.setName("Cliente Novo");

        when(customerRepository.findById(customerId))
                .thenReturn(java.util.Optional.empty());

        // Act e Assert: verificar a exceção
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> customerService.update(customerId, request)
        );

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                exception.getStatusCode().value()
        );

        assertEquals(
                "Cliente não encontrado",
                exception.getReason()
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

}