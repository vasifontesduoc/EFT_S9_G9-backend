package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.service.CarritoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarritoControllerTest {

    @Mock
    private CarritoService carritoService;

    @InjectMocks
    private CarritoController carritoController;

    @Test
    void deberiaListarCarrito() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);

        when(carritoService.findAll()).thenReturn(List.of(carrito));

        CollectionModel<EntityModel<Carrito>> resultado = carritoController.listarCarrito();

        assertEquals(1, resultado.getContent().size());

        verify(carritoService).findAll();
    }

    @Test
    void deberiaObtenerCarritoExistente() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);

        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<EntityModel<Carrito>> response = carritoController.obtenerCarritoPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getContent().getId());

        verify(carritoService).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionSiCarritoNoExiste() {

        when(carritoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Carrito no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            carritoController.obtenerCarritoPorId(1L);
        });

        verify(carritoService).findById(1L);
    }

    @Test
    void deberiaGuardarCarrito() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);

        when(carritoService.save(carrito)).thenReturn(carrito);

        ResponseEntity<EntityModel<Carrito>> response = carritoController.agregarProductoAlCarrito(carrito);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(carrito, response.getBody().getContent());

        verify(carritoService).save(carrito);
    }

    @Test
    void deberiaActualizarCarritoExistente() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);

        when(carritoService.findById(1L)).thenReturn(carrito);
        when(carritoService.save(any(Carrito.class))).thenReturn(carrito);

        ResponseEntity<EntityModel<Carrito>> response = carritoController.actualizarCarrito(1L, carrito);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(carrito, response.getBody().getContent());

        verify(carritoService).save(any(Carrito.class));
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarCarritoInexistente() {

        Carrito carrito = new Carrito();

        when(carritoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Carrito no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            carritoController.actualizarCarrito(1L, carrito);
        });

        verify(carritoService, never()).save(any());
    }

    @Test
    void deberiaEliminarCarritoExistente() {

        Carrito carrito = new Carrito();

        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<Void> response = carritoController.eliminarProductoDelCarrito(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        verify(carritoService).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarCarritoInexistente() {

        when(carritoService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Carrito no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            carritoController.eliminarProductoDelCarrito(1L);
        });

        verify(carritoService, never()).deleteById(anyLong());
    }
}