package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.service.VentaService;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaControllerTest {

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaController ventaController;

    @Test
    void deberiaListarVentas() {

        Venta venta1 = new Venta();
        venta1.setId(1L);

        Venta venta2 = new Venta();
        venta2.setId(2L);

        when(ventaService.findAll())
                .thenReturn(Arrays.asList(venta1, venta2));

        CollectionModel<EntityModel<Venta>> resultado = ventaController.listarVentas();

        assertEquals(2, resultado.getContent().size());

        verify(ventaService).findAll();
    }

    @Test
    void deberiaObtenerVentaPorId() {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.findById(1L))
                .thenReturn(venta);

        ResponseEntity<EntityModel<Venta>> respuesta = ventaController.obtenerVentaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertNotNull(respuesta.getBody().getContent());
        assertEquals(1L, respuesta.getBody().getContent().getId());

        verify(ventaService).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoVentaNoExiste() {

        when(ventaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Venta no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            ventaController.obtenerVentaPorId(1L);
        });

        verify(ventaService).findById(1L);
    }

    @Test
    void deberiaGuardarVenta() {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.save(venta))
                .thenReturn(venta);

        ResponseEntity<EntityModel<Venta>> respuesta = ventaController.guardarVenta(venta);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(venta, respuesta.getBody().getContent());

        verify(ventaService).save(venta);
    }

    @Test
    void deberiaActualizarVenta() {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.findById(1L))
                .thenReturn(venta);

        when(ventaService.save(any(Venta.class)))
                .thenReturn(venta);

        ResponseEntity<EntityModel<Venta>> respuesta = ventaController.actualizarVenta(1L, venta);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(venta, respuesta.getBody().getContent());

        verify(ventaService).save(any(Venta.class));
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarVenta() {

        Venta venta = new Venta();

        when(ventaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Venta no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            ventaController.actualizarVenta(1L, venta);
        });

        verify(ventaService).findById(1L);
        verify(ventaService, never()).save(any());
    }

    @Test
    void deberiaEliminarVenta() {

        Venta venta = new Venta();

        when(ventaService.findById(1L))
                .thenReturn(venta);

        ResponseEntity<Void> respuesta = ventaController.eliminarVenta(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());

        verify(ventaService).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarVenta() {

        when(ventaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Venta no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            ventaController.eliminarVenta(1L);
        });

        verify(ventaService).findById(1L);
        verify(ventaService, never()).deleteById(any());
    }
}