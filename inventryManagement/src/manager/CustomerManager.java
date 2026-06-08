package manager;

import model.Customer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerManager {

    private static CustomerManager instance;

    private final ArrayList<Customer> customers;
    private int nextCustomerId = 2001;

    private CustomerManager() {
        customers = new ArrayList<>();
    }

    public static synchronized CustomerManager getInstance() {
        if (instance == null) {
            instance = new CustomerManager();
        }
        return instance;
    }

    public Customer addCustomer(String name, String phone, String email) {
        Customer customer = new Customer(nextCustomerId++, name.trim(), phone.trim(), email.trim());
        customers.add(customer);
        return customer;
    }

    public Customer addCustomerWithId(int id, String name, String phone, String email) {
        Customer customer = new Customer(id, name.trim(), phone.trim(), email.trim());
        customers.add(customer);
        if (id >= nextCustomerId) {
            nextCustomerId = id + 1;
        }
        return customer;
    }

    public void updateCustomer(int id, String name, String phone, String email) {
        Customer customer = findCustomerById(id);
        customer.setName(name.trim());
        customer.setPhone(phone.trim());
        customer.setEmail(email.trim());
    }

    public void deleteCustomer(int id) {
        customers.removeIf(c -> c.getId() == id);
    }

    public Customer findCustomerById(int id) {
        return customers.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Customer> searchCustomers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllCustomers();
        }
        String lower = query.trim().toLowerCase();
        return customers.stream()
                .filter(c -> c.getName().toLowerCase().contains(lower)
                        || c.getPhone().contains(lower)
                        || c.getEmail().toLowerCase().contains(lower)
                        || String.valueOf(c.getId()).contains(lower))
                .sorted(Comparator.comparing(Customer::getId))
                .collect(Collectors.toList());
    }

    public List<Customer> getAllCustomers() {
        return customers.stream()
                .sorted(Comparator.comparing(Customer::getId))
                .collect(Collectors.toList());
    }

    public void setCustomers(List<Customer> loadedCustomers) {
        customers.clear();
        customers.addAll(loadedCustomers);
        for (Customer c : loadedCustomers) {
            if (c.getId() >= nextCustomerId) {
                nextCustomerId = c.getId() + 1;
            }
        }
    }

    public int getTotalCustomerCount() {
        return customers.size();
    }
}
