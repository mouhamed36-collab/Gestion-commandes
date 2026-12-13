package com.gestion.service;

import com.gestion.dao.ProductDAO;
import com.gestion.model.Product;
import com.gestion.util.ApiException;

import java.sql.SQLException;
import java.util.List;

public class ProductService {
    private final ProductDAO productDAO;

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public List<Product> findAll() throws SQLException {
        return productDAO.findAll();
    }

    public Product findById(long id) throws SQLException {
        return productDAO.findById(id).orElseThrow(() -> ApiException.notFound("Produit introuvable."));
    }

    public Product create(Product product) throws SQLException {
        validate(product);
        return productDAO.create(product);
    }

    public Product update(long id, Product product) throws SQLException {
        validate(product);
        findById(id);
        productDAO.update(id, product);
        product.setId(id);
        return product;
    }

    public void delete(long id) throws SQLException {
        findById(id);
        if (!productDAO.delete(id)) {
            throw ApiException.notFound("Produit introuvable.");
        }
    }

    private void validate(Product product) {
        if (product == null) {
            throw ApiException.badRequest("Le corps JSON est obligatoire.");
        }
        product.setName(Validation.requiredText(product.getName(), "name", 150));
        product.setPrice(Validation.nonNegativeAmount(product.getPrice(), "price"));
    }
}