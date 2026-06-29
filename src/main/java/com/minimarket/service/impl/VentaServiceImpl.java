package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.StockInsuficienteException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta findById(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada con id: " + id));
    }

    @Override
    @Transactional
    public Venta save(Venta venta) {
        validarVenta(venta);
        double total = 0.0;
        for (DetalleVenta detalle : venta.getDetalles()) {
            validarDetalle(detalle);
            Long productoId = detalle.getProducto().getId();
            Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + productoId));
            if (producto.getStock() < detalle.getCantidad()) {
                throw new StockInsuficienteException("Stock insuficiente para el producto id: " + productoId);
            }
            double subtotal = producto.getPrecio() * detalle.getCantidad();
            detalle.setProducto(producto);
            detalle.setPrecio(subtotal);
            detalle.setVenta(venta);
            total += subtotal;
        }

        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() - detalle.getCantidad());
            productoRepository.save(producto);
        }

        if (venta.getFecha() == null) {
            venta.setFecha(new Date());
        }
        venta.setTotal(total);
        return ventaRepository.save(venta);
    }

    @Override
    public List<Venta> findByUsuarioId(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    private void validarVenta(Venta venta) {
        if (venta == null) {
            throw new OperacionInvalidaException("La venta es obligatoria");
        }
        if (venta.getUsuario() == null) {
            throw new OperacionInvalidaException("El usuario de la venta es obligatorio");
        }
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new OperacionInvalidaException("La venta debe tener al menos un detalle");
        }
    }

    private void validarDetalle(DetalleVenta detalle) {
        if (detalle == null) {
            throw new OperacionInvalidaException("El detalle de venta es obligatorio");
        }
        if (detalle.getProducto() == null || detalle.getProducto().getId() == null) {
            throw new OperacionInvalidaException("El producto del detalle es obligatorio");
        }
        if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
            throw new OperacionInvalidaException("La cantidad del detalle debe ser mayor que cero");
        }
    }
}
