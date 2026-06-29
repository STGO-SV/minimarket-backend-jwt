package com.minimarket;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void guardaProductoValido() {
        Producto producto = productoValido();
        when(productoRepository.save(producto)).thenReturn(producto);

        Producto resultado = productoService.save(producto);

        assertSame(producto, resultado);
        verify(productoRepository).save(producto);
    }

    @Test
    void rechazaNombreVacio() {
        Producto producto = productoValido();
        producto.setNombre(" ");

        assertThrows(OperacionInvalidaException.class, () -> productoService.save(producto));
        verify(productoRepository, never()).save(producto);
    }

    @Test
    void rechazaPrecioInvalido() {
        Producto producto = productoValido();
        producto.setPrecio(0.0);

        assertThrows(OperacionInvalidaException.class, () -> productoService.save(producto));
        verify(productoRepository, never()).save(producto);
    }

    @Test
    void buscaProductoExistente() {
        Producto producto = productoValido();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.findById(1L);

        assertSame(producto, resultado);
    }

    @Test
    void buscarProductoInexistenteLanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> productoService.findById(99L));
    }

    @Test
    void actualizarProductoInexistenteLanzaExcepcion() {
        Producto producto = productoValido();
        producto.setId(99L);
        when(productoRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> productoService.save(producto));
        verify(productoRepository, never()).save(producto);
    }

    @Test
    void eliminaProductoExistente() {
        when(productoRepository.existsById(1L)).thenReturn(true);

        productoService.deleteById(1L);

        verify(productoRepository).deleteById(1L);
    }

    @Test
    void eliminarProductoInexistenteLanzaExcepcion() {
        when(productoRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> productoService.deleteById(99L));
        verify(productoRepository, never()).deleteById(99L);
    }

    private Producto productoValido() {
        Producto producto = new Producto();
        producto.setNombre("Arroz");
        producto.setPrecio(1200.0);
        producto.setStock(10);
        producto.setCategoria(new Categoria());
        return producto;
    }
}
