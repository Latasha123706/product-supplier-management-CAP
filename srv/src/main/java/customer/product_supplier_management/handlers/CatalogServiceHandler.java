package customer.product_supplier_management.handlers;

import customer.product_supplier_management.services.ExternalSupplierService;
import com.sap.cds.services.EventContext;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.On;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.sap.cds.services.persistence.PersistenceService;
import com.sap.cds.ql.Insert;
import com.sap.cds.ql.Update;
import com.sap.cds.ql.Select;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

@Component
public class CatalogServiceHandler implements EventHandler {

    @Autowired
    private ExternalSupplierService externalSupplierService;

    @Autowired
    PersistenceService db;

    @On(event = "fetchSupplies", service = "CatalogService")
    public String fetchSupplies(EventContext context) {
        return externalSupplierService.fetchSupplies();
    }

    @On(event = "createProduct", service = "CatalogService")
    public String createProduct(EventContext context) {
        String name = (String) context.get("name");
        Integer stock = (Integer) context.get("stock");

        Map<String, Object> product = new HashMap<>();
        product.put("ID", UUID.randomUUID().toString());
        product.put("name", name);
        product.put("stock", stock);

        db.run(Insert.into("my.store.Products").entry(product));

        return "Product created successfully";
    }

    @On(event = "addStock", service = "CatalogService")
    public String addStock(EventContext context) {

        String productId = (String) context.get("productId");
        Integer quantity = (Integer) context.get("quantity");

        if (productId == null || productId.isEmpty()) {
            throw new RuntimeException("Product ID is required");
        }

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }

        Map<String, Object> product = db.run(
        Select.from("my.store.Products").byId(productId)
        ).single();

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        Integer currentStock = (Integer) product.get("stock");
        if (currentStock == null) currentStock = 0;

        // 3. Update stock
        db.run(
            Update.entity("my.store.Products")
                .data("stock", currentStock + quantity)
                .where(p -> p.get("ID").eq(productId))
        );

        Map<String, Object> movement = new HashMap<>();
        movement.put("ID", UUID.randomUUID().toString());
        movement.put("quantity", quantity);
        movement.put("type", "ADD");
        movement.put("product_ID", productId);

        db.run(Insert.into("my.store.StockMovements").entry(movement));

        return "Stock added & movement recorded";
    }

    @On(event = "removeStock", service = "CatalogService")
    public String removeStock(EventContext context) {
        
        String productId = (String) context.get("productId");
        Integer quantity = (Integer) context.get("quantity");

        if (productId == null || productId.isEmpty()) {
            throw new RuntimeException("Product ID is required");
        }

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }

        Map<String, Object> product = db.run(
            Select.from("my.store.Products").byId(productId)
        ).single();

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        Integer currentStock = (Integer) product.get("stock");
        if (currentStock == null) currentStock = 0;

        if (quantity > currentStock) {
            throw new RuntimeException("Insufficient stock. Cannot go negative.");
        }

        db.run(
            Update.entity("my.store.Products")
                .data("stock", currentStock - quantity)
                .where(p -> p.get("ID").eq(productId))
        );

        Map<String, Object> movement = new HashMap<>();
        movement.put("ID", UUID.randomUUID().toString());
        movement.put("quantity", quantity);
        movement.put("type", "REMOVE");
        movement.put("product_ID", productId);

        db.run(Insert.into("my.store.StockMovements").entry(movement));

        return "Stock removed successfully";
    }
}