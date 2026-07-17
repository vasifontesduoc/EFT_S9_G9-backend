package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.service.InventarioService;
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
class InventarioControllerTest {

    @Mock
    private InventarioService inventarioService;

    @InjectMocks
    private InventarioController inventarioController;

    @Test
    void deberiaListarMovimientos() {

        Inventario inventario1 = new Inventario();
        inventario1.setId(1L);

        Inventario inventario2 = new Inventario();
        inventario2.setId(2L);

        when(inventarioService.findAll())
                .thenReturn(Arrays.asList(inventario1, inventario2));

        CollectionModel<EntityModel<Inventario>> resultado = inventarioController.listarMovimientosDeInventario();

        assertEquals(2, resultado.getContent().size());

        verify(inventarioService).findAll();
    }

    @Test
    void deberiaObtenerMovimientoPorId() {

        Inventario inventario = new Inventario();
        inventario.setId(1L);

        when(inventarioService.findById(1L))
                .thenReturn(inventario);

        ResponseEntity<EntityModel<Inventario>> respuesta = inventarioController.obtenerMovimientoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1L, respuesta.getBody().getContent().getId());

        verify(inventarioService).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoMovimientoNoExiste() {

        when(inventarioService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Inventario no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            inventarioController.obtenerMovimientoPorId(1L);
        });

        verify(inventarioService).findById(1L);
    }

    @Test
    void deberiaRegistrarMovimiento() {

        Inventario inventario = new Inventario();
        inventario.setId(1L);

        when(inventarioService.save(inventario))
                .thenReturn(inventario);

        ResponseEntity<EntityModel<Inventario>> respuesta = inventarioController.registrarMovimiento(inventario);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(inventario, respuesta.getBody().getContent());

        verify(inventarioService).save(inventario);
    }

    @Test
    void deberiaActualizarMovimiento() {

        Inventario inventario = new Inventario();
        inventario.setId(1L);

        when(inventarioService.findById(1L))
                .thenReturn(inventario);

        when(inventarioService.save(any(Inventario.class)))
                .thenReturn(inventario);

        ResponseEntity<EntityModel<Inventario>> respuesta = inventarioController.actualizarMovimiento(1L, inventario);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(inventario, respuesta.getBody().getContent());

        verify(inventarioService).save(any(Inventario.class));
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarMovimiento() {

        Inventario inventario = new Inventario();

        when(inventarioService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Inventario no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            inventarioController.actualizarMovimiento(1L, inventario);
        });

        verify(inventarioService).findById(1L);
        verify(inventarioService, never()).save(any());
    }

    @Test
    void deberiaEliminarMovimiento() {

        Inventario inventario = new Inventario();

        when(inventarioService.findById(1L))
                .thenReturn(inventario);

        ResponseEntity<Void> respuesta = inventarioController.eliminarMovimiento(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());

        verify(inventarioService).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarMovimiento() {

        when(inventarioService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Inventario no encontrado"));

        assertThrows(ResourceNotFoundException.class, () -> {
            inventarioController.eliminarMovimiento(1L);
        });

        verify(inventarioService).findById(1L);
        verify(inventarioService, never()).deleteById(anyLong());
    }
}