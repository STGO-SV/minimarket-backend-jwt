package com.minimarket;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.exception.OperacionInvalidaException;
import com.minimarket.exception.RecursoNoEncontradoException;
import com.minimarket.exception.StockInsuficienteException;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.InventarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {
    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    @Test
    void registraEntradaValida() {
        Producto producto = producto(1L, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioRepository.save(org.mockito.Mockito.any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario movimiento = inventarioService.registrarEntrada(1L, 3);

        assertEquals(8, producto.getStock());
        assertEquals("ENTRADA", movimiento.getTipoMovimiento());
        verify(productoRepository).save(producto);
        verify(inventarioRepository).save(org.mockito.Mockito.any(Inventario.class));
    }

    @Test
    void registraSalidaValida() {
        Producto producto = producto(1L, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioRepository.save(org.mockito.Mockito.any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario movimiento = inventarioService.registrarSalida(1L, 2);

        assertEquals(3, producto.getStock());
        assertEquals("SALIDA", movimiento.getTipoMovimiento());
    }

    @Test
    void rechazaCantidadCero() {
        assertThrows(OperacionInvalidaException.class, () -> inventarioService.registrarEntrada(1L, 0));
        verify(inventarioRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void rechazaCantidadNegativa() {
        assertThrows(OperacionInvalidaException.class, () -> inventarioService.registrarSalida(1L, -1));
        verify(inventarioRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void rechazaProductoInexistente() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> inventarioService.registrarEntrada(99L, 1));
    }

    @Test
    void rechazaSalidaConStockInsuficiente() {
        Producto producto = producto(1L, 1);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(StockInsuficienteException.class, () -> inventarioService.registrarSalida(1L, 2));
    }

    @Test
    void salidaInvalidaNoPersisteMovimiento() {
        Producto producto = producto(1L, 1);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(StockInsuficienteException.class, () -> inventarioService.registrarSalida(1L, 2));
        verify(inventarioRepository, never()).save(org.mockito.Mockito.any());
        verify(productoRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void actualizaCorrectamenteElStockEnSalida() {
        Producto producto = producto(1L, 10);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioRepository.save(org.mockito.Mockito.any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);

        inventarioService.registrarSalida(1L, 4);

        verify(productoRepository).save(captor.capture());
        assertEquals(6, captor.getValue().getStock());
    }

    @Test
    void saveRegistraEntradaSegunTipoMovimiento() {
        Producto producto = producto(1L, 5);
        Inventario inventario = movimiento(producto, 2, "ENTRADA");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioRepository.save(org.mockito.Mockito.any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.save(inventario);

        assertEquals("ENTRADA", resultado.getTipoMovimiento());
        assertEquals(7, producto.getStock());
    }

    @Test
    void saveRegistraSalidaSegunTipoMovimiento() {
        Producto producto = producto(1L, 5);
        Inventario inventario = movimiento(producto, 2, "SALIDA");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioRepository.save(org.mockito.Mockito.any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.save(inventario);

        assertEquals("SALIDA", resultado.getTipoMovimiento());
        assertEquals(3, producto.getStock());
    }

    @Test
    void saveRechazaTipoMovimientoInvalido() {
        Producto producto = producto(1L, 5);
        Inventario inventario = movimiento(producto, 2, "AJUSTE");

        assertThrows(OperacionInvalidaException.class, () -> inventarioService.save(inventario));
        verify(inventarioRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void saveRechazaMovimientoNulo() {
        assertThrows(OperacionInvalidaException.class, () -> inventarioService.save(null));
        verify(inventarioRepository, never()).save(org.mockito.Mockito.any());
    }

    @Test
    void saveRechazaMovimientoSinProducto() {
        Inventario inventario = new Inventario();
        inventario.setCantidad(1);
        inventario.setTipoMovimiento("ENTRADA");

        assertThrows(OperacionInvalidaException.class, () -> inventarioService.save(inventario));
    }

    @Test
    void rechazaProductoIdNulo() {
        assertThrows(OperacionInvalidaException.class, () -> inventarioService.registrarEntrada(null, 1));
        verify(productoRepository, never()).findById(org.mockito.Mockito.any());
    }

    @Test
    void buscaMovimientoExistente() {
        Inventario inventario = new Inventario();
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        assertEquals(inventario, inventarioService.findById(1L));
    }

    @Test
    void buscarMovimientoInexistenteLanzaExcepcion() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> inventarioService.findById(99L));
    }

    @Test
    void eliminaMovimientoExistente() {
        when(inventarioRepository.existsById(1L)).thenReturn(true);

        inventarioService.deleteById(1L);

        verify(inventarioRepository, times(1)).deleteById(1L);
    }

    @Test
    void eliminarMovimientoInexistenteLanzaExcepcion() {
        when(inventarioRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> inventarioService.deleteById(99L));
        verify(inventarioRepository, never()).deleteById(99L);
    }

    @Test
    void listaMovimientosYBuscaPorProducto() {
        inventarioService.findAll();
        inventarioService.findByProductoId(1L);

        verify(inventarioRepository).findAll();
        verify(inventarioRepository).findByProductoId(1L);
    }

    private Producto producto(Long id, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Arroz");
        producto.setPrecio(1200.0);
        producto.setStock(stock);
        return producto;
    }

    private Inventario movimiento(Producto producto, int cantidad, String tipo) {
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(cantidad);
        inventario.setTipoMovimiento(tipo);
        return inventario;
    }
}
