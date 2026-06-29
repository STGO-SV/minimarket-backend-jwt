package com.minimarket;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.StockInsuficienteException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {
    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    @Test
    void generaVentaValida() {
        Producto producto = producto(1L, 10, 1000.0);
        Venta venta = venta(detalle(1L, 2));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.save(venta)).thenReturn(venta);

        Venta resultado = ventaService.save(venta);

        assertSame(venta, resultado);
        assertEquals(2000.0, venta.getTotal());
        verify(ventaRepository).save(venta);
    }

    @Test
    void calculaCorrectamenteElTotal() {
        Producto producto = producto(1L, 10, 1500.0);
        Venta venta = venta(detalle(1L, 3));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.save(venta)).thenReturn(venta);

        ventaService.save(venta);

        assertEquals(4500.0, venta.getTotal());
        assertEquals(4500.0, venta.getDetalles().get(0).getPrecio());
    }

    @Test
    void descuentaCorrectamenteElStock() {
        Producto producto = producto(1L, 10, 1000.0);
        Venta venta = venta(detalle(1L, 4));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.save(venta)).thenReturn(venta);

        ventaService.save(venta);

        assertEquals(6, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void rechazaVentaNula() {
        assertThrows(OperacionInvalidaException.class, () -> ventaService.save(null));
        verify(ventaRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void rechazaVentaSinDetalles() {
        Venta venta = new Venta();
        venta.setUsuario(new Usuario());
        venta.setDetalles(List.of());

        assertThrows(OperacionInvalidaException.class, () -> ventaService.save(venta));
    }

    @Test
    void rechazaCantidadInvalida() {
        Venta venta = venta(detalle(1L, 0));

        assertThrows(OperacionInvalidaException.class, () -> ventaService.save(venta));
    }

    @Test
    void rechazaProductoInexistente() {
        Venta venta = venta(detalle(99L, 1));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> ventaService.save(venta));
    }

    @Test
    void rechazaStockInsuficiente() {
        Producto producto = producto(1L, 1, 1000.0);
        Venta venta = venta(detalle(1L, 2));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(StockInsuficienteException.class, () -> ventaService.save(venta));
    }

    @Test
    void noPersisteVentaInvalida() {
        Producto producto = producto(1L, 1, 1000.0);
        Venta venta = venta(detalle(1L, 2));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(StockInsuficienteException.class, () -> ventaService.save(venta));
        verify(ventaRepository, never()).save(org.mockito.Mockito.any());
        verify(productoRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void generaVentaConVariosDetallesValidos() {
        Producto arroz = producto(1L, 10, 1000.0);
        Producto pan = producto(2L, 5, 500.0);
        Venta venta = venta(detalle(1L, 2), detalle(2L, 3));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(arroz));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(pan));
        when(ventaRepository.save(venta)).thenReturn(venta);

        ventaService.save(venta);

        assertEquals(3500.0, venta.getTotal());
        assertEquals(8, arroz.getStock());
        assertEquals(2, pan.getStock());
    }

    private Venta venta(DetalleVenta... detalles) {
        Venta venta = new Venta();
        venta.setUsuario(new Usuario());
        venta.setDetalles(List.of(detalles));
        return venta;
    }

    private DetalleVenta detalle(Long productoId, int cantidad) {
        Producto producto = new Producto();
        producto.setId(productoId);
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        return detalle;
    }

    private Producto producto(Long id, int stock, double precio) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setStock(stock);
        producto.setPrecio(precio);
        producto.setNombre("Producto " + id);
        return producto;
    }
}
