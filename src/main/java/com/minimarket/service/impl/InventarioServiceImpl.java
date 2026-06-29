package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.StockInsuficienteException;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.InventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Inventario> findAll() {
        return inventarioRepository.findAll();
    }

    @Override
    public Inventario findById(Long id) {
        return inventarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento de inventario no encontrado con id: " + id));
    }

    @Override
    @Transactional
    public Inventario save(Inventario inventario) {
        validarMovimiento(inventario);
        Long productoId = inventario.getProducto().getId();
        if ("ENTRADA".equalsIgnoreCase(inventario.getTipoMovimiento())) {
            return registrarEntrada(productoId, inventario.getCantidad());
        }
        if ("SALIDA".equalsIgnoreCase(inventario.getTipoMovimiento())) {
            return registrarSalida(productoId, inventario.getCantidad());
        }
        throw new OperacionInvalidaException("El tipo de movimiento debe ser ENTRADA o SALIDA");
    }

    @Override
    public void deleteById(Long id) {
        if (!inventarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Movimiento de inventario no encontrado con id: " + id);
        }
        inventarioRepository.deleteById(id);
    }

    @Override
    public List<Inventario> findByProductoId(Long productoId) {
        return inventarioRepository.findByProductoId(productoId);
    }

    @Override
    @Transactional
    public Inventario registrarEntrada(Long productoId, int cantidad) {
        validarCantidad(cantidad);
        Producto producto = obtenerProducto(productoId);
        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
        return inventarioRepository.save(crearMovimiento(producto, cantidad, "ENTRADA"));
    }

    @Override
    @Transactional
    public Inventario registrarSalida(Long productoId, int cantidad) {
        validarCantidad(cantidad);
        Producto producto = obtenerProducto(productoId);
        if (producto.getStock() < cantidad) {
            throw new StockInsuficienteException("Stock insuficiente para el producto id: " + productoId);
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
        return inventarioRepository.save(crearMovimiento(producto, cantidad, "SALIDA"));
    }

    private Producto obtenerProducto(Long productoId) {
        if (productoId == null) {
            throw new OperacionInvalidaException("El producto es obligatorio");
        }
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + productoId));
    }

    private void validarMovimiento(Inventario inventario) {
        if (inventario == null) {
            throw new OperacionInvalidaException("El movimiento de inventario es obligatorio");
        }
        if (inventario.getProducto() == null) {
            throw new OperacionInvalidaException("El producto del movimiento es obligatorio");
        }
        validarCantidad(inventario.getCantidad());
    }

    private void validarCantidad(Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new OperacionInvalidaException("La cantidad debe ser mayor que cero");
        }
    }

    private Inventario crearMovimiento(Producto producto, int cantidad, String tipoMovimiento) {
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(cantidad);
        inventario.setTipoMovimiento(tipoMovimiento);
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }
}
