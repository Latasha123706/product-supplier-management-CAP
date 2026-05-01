package customer.product_supplier_management.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalSupplierService {

    public String fetchSupplies() {
        RestTemplate restTemplate = new RestTemplate();

        return restTemplate.getForObject(
            "https://services.odata.org/v4/northwind/northwind.svc/Products",
            String.class
        );
    }
}