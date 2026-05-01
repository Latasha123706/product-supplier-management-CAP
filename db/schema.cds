namespace my.store;

entity Suppliers {
    key ID       : UUID;
    name         : String;
    city         : String;
}

entity Products {
    key ID       : UUID;
    name         : String;
    stock        : Integer;
    supplier     : Association to Suppliers;
}

entity StockMovements {
    key ID       : UUID;
    product      : Association to Products;
    quantity     : Integer;
    type         : String; // ADD / REMOVE
}