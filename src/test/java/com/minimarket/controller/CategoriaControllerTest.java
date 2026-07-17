package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.exception.ResourceNotFoundException;
import com.minimarket.service.CategoriaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController categoriaController;

    @Test
    void deberiaListarCategorias() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");

        when(categoriaService.findAll()).thenReturn(List.of(categoria));

        CollectionModel<EntityModel<Categoria>> resultado = categoriaController.listarCategorias();

        assertEquals(1, resultado.getContent().size());

        verify(categoriaService).findAll();
    }

    @Test
    void deberiaObtenerCategoriaExistente() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");

        when(categoriaService.findById(1L)).thenReturn(categoria);

        ResponseEntity<EntityModel<Categoria>> response = categoriaController.obtenerCategoriaPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getContent().getId());
        assertEquals("Lácteos", response.getBody().getContent().getNombre());

        verify(categoriaService).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionSiCategoriaNoExiste() {

        when(categoriaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            categoriaController.obtenerCategoriaPorId(1L);
        });

        verify(categoriaService).findById(1L);
    }

    @Test
    void deberiaGuardarCategoria() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);

        when(categoriaService.save(categoria)).thenReturn(categoria);

        ResponseEntity<EntityModel<Categoria>> response = categoriaController.guardarCategoria(categoria);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(categoria, response.getBody().getContent());

        verify(categoriaService).save(categoria);
    }

    @Test
    void deberiaActualizarCategoriaExistente() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);

        when(categoriaService.findById(1L)).thenReturn(categoria);
        when(categoriaService.save(any(Categoria.class))).thenReturn(categoria);

        ResponseEntity<EntityModel<Categoria>> response = categoriaController.actualizarCategoria(1L, categoria);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(categoria, response.getBody().getContent());

        verify(categoriaService).save(any(Categoria.class));
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarCategoriaInexistente() {

        Categoria categoria = new Categoria();

        when(categoriaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            categoriaController.actualizarCategoria(1L, categoria);
        });

        verify(categoriaService).findById(1L);
        verify(categoriaService, never()).save(any());
    }

    @Test
    void deberiaEliminarCategoriaExistente() {

        Categoria categoria = new Categoria();

        when(categoriaService.findById(1L)).thenReturn(categoria);

        ResponseEntity<Void> response = categoriaController.eliminarCategoria(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        verify(categoriaService).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarCategoriaInexistente() {

        when(categoriaService.findById(1L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada"));

        assertThrows(ResourceNotFoundException.class, () -> {
            categoriaController.eliminarCategoria(1L);
        });

        verify(categoriaService).findById(1L);
        verify(categoriaService, never()).deleteById(anyLong());
    }
}