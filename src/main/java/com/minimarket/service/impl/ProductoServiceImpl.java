package com.minimarket.service.impl;

import com.minimarket.entity.Producto;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Producto findById(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
    }

    @Override
    public Producto save(Producto producto) {
        validarProducto(producto);
        if (producto.getId() != null && !productoRepository.existsById(producto.getId())) {
            throw new RecursoNoEncontradoException("Producto no encontrado con id: " + producto.getId());
        }
        return productoRepository.save(producto);
    }

    @Override
    public void deleteById(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> findByCategoriaId(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new OperacionInvalidaException("El producto es obligatorio");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new OperacionInvalidaException("El nombre del producto es obligatorio");
        }
        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            throw new OperacionInvalidaException("El precio del producto debe ser mayor que cero");
        }
        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new OperacionInvalidaException("El stock del producto no puede ser negativo");
        }
        if (producto.getCategoria() == null) {
            throw new OperacionInvalidaException("La categoria del producto es obligatoria");
        }
    }
}
