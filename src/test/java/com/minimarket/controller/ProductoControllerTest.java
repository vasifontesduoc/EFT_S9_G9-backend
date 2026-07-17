package com.minimarket.controller;

import com.minimarket.entity.Producto;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    @Test
    void deberiaListarProductos() {

        Producto producto1 = new Producto();
        producto1.setId(1L);

        Producto producto2 = new Producto();
        producto2.setId(2L);

        when(productoService.findAll())
                .thenReturn(Arrays.asList(producto1, producto2));

        CollectionModel<EntityModel<Producto>> resultado = productoController.listarProductos();

        assertEquals(2, resultado.getContent().size());

        verify(productoService).findAll();
    }

    @Test
    void deberiaObtenerProductoPorId() {

        Producto producto = new Producto();
        producto.setId(1L);

        when(productoService.findById(1L))
                .thenReturn(producto);

        ResponseEntity<EntityModel<Producto>> respuesta = productoController.obtenerProductoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1L, respuesta.getBody().getContent().getId());

        verify(productoService).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoProductoNoExiste() {

        when(productoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            productoController.obtenerProductoPorId(1L);
        });

        verify(productoService).findById(1L);
    }

    @Test
    void deberiaGuardarProducto() {

        Producto producto = new Producto();
        producto.setId(1L);

        when(productoService.save(producto))
                .thenReturn(producto);

        ResponseEntity<EntityModel<Producto>> respuesta = productoController.guardarProducto(producto);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(producto, respuesta.getBody().getContent());

        verify(productoService).save(producto);
    }

    @Test
    void deberiaActualizarProducto() {

        Producto producto = new Producto();
        producto.setId(1L);

        when(productoService.findById(1L))
                .thenReturn(producto);

        when(productoService.save(any(Producto.class)))
                .thenReturn(producto);

        ResponseEntity<EntityModel<Producto>> respuesta = productoController.actualizarProducto(1L, producto);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(producto, respuesta.getBody().getContent());

        verify(productoService).save(any(Producto.class));
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarProducto() {

        Producto producto = new Producto();

        when(productoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            productoController.actualizarProducto(1L, producto);
        });

        verify(productoService).findById(1L);
        verify(productoService, never()).save(any());
    }

    @Test
    void deberiaEliminarProducto() {

        Producto producto = new Producto();

        when(productoService.findById(1L))
                .thenReturn(producto);

        ResponseEntity<Void> respuesta = productoController.eliminarProducto(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());

        verify(productoService).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarProducto() {

        when(productoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            productoController.eliminarProducto(1L);
        });

        verify(productoService).findById(1L);
        verify(productoService, never()).deleteById(anyLong());
    }
}