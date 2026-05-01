using { my.store as db } from '../db/schema';

service CatalogService {
    entity Products as projection on db.Products;
    entity Suppliers as projection on db.Suppliers;

    action createProduct(
        name : String,
        stock : Integer
    ) returns String;

    action fetchSupplies() returns String;

    action addStock(
        productId : UUID,
        quantity : Integer
    ) returns String;

    action removeStock(
        productId : UUID,
        quantity : Integer
    ) returns String;
}